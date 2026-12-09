package com.softcorp.soporte.service;

import com.softcorp.soporte.auditoria.AuditoriaService;
import com.softcorp.soporte.client.IncidenciaClient;
import com.softcorp.soporte.dto.IncidenciaResumenDTO;
import com.softcorp.soporte.dto.SolicitudRepuestoRequest;
import com.softcorp.soporte.dto.SolicitudRepuestoResponse;
import com.softcorp.soporte.model.SolicitudRepuesto;
import com.softcorp.soporte.repository.SolicitudRepuestoRepository;
import com.softcorp.soporte.security.UsuarioToken;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

// HU07: solicitudes de repuesto.
// MICROSERVICIOS: la incidencia ya no se lee con incidenciaRepository; se consulta y se actualiza
// en ms-incidencias por Feign (IncidenciaClient). El técnico sale del token (UsuarioToken).
@Service
@RequiredArgsConstructor
public class SolicitudRepuestoService {

    private final SolicitudRepuestoRepository solicitudRepository;
    private final IncidenciaClient incidenciaClient;
    private final DatosExternosService datosExternos;
    private final AuditoriaService auditoriaService;

    // Lista solicitudes filtrando opcionalmente por estado y/o incidencia
    @Transactional(readOnly = true)
    public List<SolicitudRepuestoResponse> listar(String estado, Long idIncidencia) {
        String estadoNorm = (estado == null || estado.isBlank()) ? null : estado.trim().toUpperCase();
        return armarRespuestas(solicitudRepository.findByFilter(estadoNorm, idIncidencia));
    }

    // Bandeja personal del técnico autenticado
    @Transactional(readOnly = true)
    public List<SolicitudRepuestoResponse> misSolicitudes(UsuarioToken tecnico) {
        return armarRespuestas(solicitudRepository.findByIdTecnicoOrderByIdSolicitudDesc(tecnico.id()));
    }

    // Consulta una solicitud puntual por su ID
    @Transactional(readOnly = true)
    public SolicitudRepuestoResponse obtenerPorId(Long idSolicitud) {
        SolicitudRepuesto solicitud = solicitudRepository.findById(idSolicitud)
                .orElseThrow(() -> new IllegalArgumentException("La solicitud de repuesto no existe"));
        return armarRespuestas(List.of(solicitud)).getFirst();
    }

    // HU07: registra la solicitud solo si la incidencia está PENDIENTE y es del técnico;
    // si trasladarEquipo es true, ms-incidencias mueve el equipo a AREA_SOPORTE (sigue PENDIENTE).
    @Transactional
    public SolicitudRepuestoResponse solicitar(SolicitudRepuestoRequest request, UsuarioToken tecnico) {
        // 1. Validar contra ms-incidencias (antes: incidenciaRepository.findById)
        IncidenciaResumenDTO incidencia = datosExternos.incidencia(request.getIdIncidencia());
        if (!"PENDIENTE".equals(incidencia.getEstado())) {
            throw new IllegalArgumentException("Solo se pueden solicitar repuestos para incidencias pendientes");
        }
        if (incidencia.getIdTecnico() == null || !incidencia.getIdTecnico().equals(tecnico.id())) {
            throw new IllegalArgumentException("Solo el técnico asignado puede solicitar repuestos para esta incidencia");
        }

        // 2. Guardar la solicitud en ESTA base de datos
        LocalDateTime ahora = LocalDateTime.now();
        boolean trasladar = request.getTrasladarEquipo() == null || request.getTrasladarEquipo();
        SolicitudRepuesto solicitud = SolicitudRepuesto.builder()
                .idIncidencia(incidencia.getIdIncidencia())
                .idTecnico(tecnico.id())
                .codigoRepuesto(request.getCodigoRepuesto().trim().toUpperCase())
                .nombreRepuesto(request.getNombreRepuesto().trim())
                .cantidad(request.getCantidad())
                .justificacion(request.getJustificacion().trim())
                .trasladarEquipo(trasladar)
                .fechaTraslado(trasladar ? ahora : null)
                .estado(SolicitudRepuesto.SOLICITADO)
                .fechaSolicitud(ahora)
                .build();
        solicitud = solicitudRepository.save(solicitud);
        auditoriaService.registrarCreacion(
                "public", "solicitud_repuesto", solicitud.getIdSolicitud().toString(), "SolicitudRepuesto");

        // 3. Pedir el traslado a ms-incidencias. Si esta llamada falla, se lanza la excepción y
        //    @Transactional deshace el INSERT del paso 2: no queda una solicitud "a medias".
        if (trasladar) {
            incidencia = incidenciaClient.trasladar(incidencia.getIdIncidencia());
        }

        return SolicitudRepuestoResponse.fromEntity(solicitud,
                Map.of(incidencia.getIdIncidencia(), incidencia), datosExternos.nombresUsuarios());
    }

    // Solo permite pasar de SOLICITADO a RECIBIDO o RECHAZADO y guarda la fecha de respuesta
    @Transactional
    public SolicitudRepuestoResponse cambiarEstado(Long idSolicitud, String nuevoEstado) {
        SolicitudRepuesto solicitud = solicitudRepository.findById(idSolicitud)
                .orElseThrow(() -> new IllegalArgumentException("La solicitud de repuesto no existe"));
        if (!SolicitudRepuesto.SOLICITADO.equals(solicitud.getEstado())) {
            throw new IllegalArgumentException("La solicitud ya fue atendida previamente");
        }
        SolicitudRepuesto estadoAnterior = new SolicitudRepuesto(solicitud);
        solicitud.setEstado(nuevoEstado.trim().toUpperCase());
        solicitud.setFechaRespuesta(LocalDateTime.now());
        solicitud = solicitudRepository.save(solicitud);
        auditoriaService.registrarActualizacion(
                "public", "solicitud_repuesto", solicitud.getIdSolicitud().toString(),
                "SolicitudRepuesto", estadoAnterior, solicitud);
        return armarRespuestas(List.of(solicitud)).getFirst();
    }

    // Completa las respuestas con datos de otros ms usando solo 2 llamadas (no una por fila)
    private List<SolicitudRepuestoResponse> armarRespuestas(List<SolicitudRepuesto> solicitudes) {
        var incidencias = datosExternos.incidencias(
                solicitudes.stream().map(SolicitudRepuesto::getIdIncidencia).toList());
        return SolicitudRepuestoResponse.fromEntities(solicitudes, incidencias, datosExternos.nombresUsuarios());
    }
}
