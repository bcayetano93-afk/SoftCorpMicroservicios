package com.softcorp.soporte.service;

import com.softcorp.soporte.auditoria.AuditoriaService;
import com.softcorp.soporte.client.IncidenciaClient;
import com.softcorp.soporte.dto.IncidenciaResumenDTO;
import com.softcorp.soporte.dto.InformeTecnicoRequest;
import com.softcorp.soporte.dto.InformeTecnicoResponse;
import com.softcorp.soporte.model.InformeTecnico;
import com.softcorp.soporte.model.SolicitudRepuesto;
import com.softcorp.soporte.repository.InformeTecnicoRepository;
import com.softcorp.soporte.repository.SolicitudRepuestoRepository;
import com.softcorp.soporte.security.UsuarioToken;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

// HU08: informe técnico que cierra la incidencia.
// MICROSERVICIOS: en el monolito, guardar el informe y marcar la incidencia SOLUCIONADA ocurría en UNA
// transacción de la misma BD. Ahora son 2 bases distintas: se guarda el informe aquí y se pide a
// ms-incidencias que solucione la incidencia. Si esa llamada falla, @Transactional deshace el informe.
@Service
@RequiredArgsConstructor
public class InformeTecnicoService {

    private final InformeTecnicoRepository informeRepository;
    private final SolicitudRepuestoRepository solicitudRepository;
    private final IncidenciaClient incidenciaClient;
    private final DatosExternosService datosExternos;
    private final AuditoriaService auditoriaService;

    // Lista todos los informes del más reciente al más antiguo
    @Transactional(readOnly = true)
    public List<InformeTecnicoResponse> listar() {
        List<InformeTecnico> informes = informeRepository.findAllByOrderByIdInformeDesc();
        var incidencias = datosExternos.incidencias(informes.stream().map(InformeTecnico::getIdIncidencia).toList());
        return InformeTecnicoResponse.fromEntities(informes, incidencias, datosExternos.nombresUsuarios());
    }

    // Obtiene el informe único asociado a una incidencia
    @Transactional(readOnly = true)
    public InformeTecnicoResponse obtenerPorIncidencia(Long idIncidencia) {
        InformeTecnico informe = informeRepository.findByIdIncidencia(idIncidencia)
                .orElseThrow(() -> new IllegalArgumentException("No existe informe técnico para esa incidencia"));
        IncidenciaResumenDTO incidencia = datosExternos.incidencia(idIncidencia);
        return InformeTecnicoResponse.fromEntity(informe, Map.of(idIncidencia, incidencia),
                datosExternos.nombresUsuarios());
    }

    @Transactional
    public InformeTecnicoResponse registrar(InformeTecnicoRequest request, UsuarioToken tecnico) {
        // 1. Validaciones (las mismas del monolito); los datos de la incidencia vienen de ms-incidencias
        IncidenciaResumenDTO incidencia = datosExternos.incidencia(request.getIdIncidencia());
        if (!"PENDIENTE".equals(incidencia.getEstado())) {
            throw new IllegalArgumentException("La incidencia ya se encuentra solucionada");
        }
        if (incidencia.getIdTecnico() == null || !incidencia.getIdTecnico().equals(tecnico.id())) {
            throw new IllegalArgumentException("Solo el técnico asignado puede registrar el informe técnico");
        }
        if (informeRepository.existsByIdIncidencia(incidencia.getIdIncidencia())) {
            throw new IllegalArgumentException("La incidencia ya cuenta con un informe técnico");
        }
        // Criterio HU07: "La incidencia se mantiene Pendiente hasta recibir el repuesto"
        if (solicitudRepository.existsByIdIncidenciaAndEstado(
                incidencia.getIdIncidencia(), SolicitudRepuesto.SOLICITADO)) {
            throw new IllegalArgumentException(
                    "No se puede cerrar la incidencia mientras exista una solicitud de repuesto pendiente (SOLICITADO)");
        }

        // 2. Guardar el informe en ESTA base de datos
        InformeTecnico informe = InformeTecnico.builder()
                .idIncidencia(incidencia.getIdIncidencia())
                .idTecnico(tecnico.id())
                .diagnostico(request.getDiagnostico().trim())
                .solucionAplicada(request.getSolucionAplicada().trim())
                .piezasCambiadas(request.getPiezasCambiadas() != null && !request.getPiezasCambiadas().isBlank()
                        ? request.getPiezasCambiadas().trim() : null)
                .lugarSolucion(request.getLugarSolucion())
                .fechaInforme(LocalDateTime.now())
                .build();
        informe = informeRepository.save(informe);
        auditoriaService.registrarCreacion(
                "public", "informe_tecnico", informe.getIdInforme().toString(), "InformeTecnico");

        // 3. ms-incidencias marca la incidencia SOLUCIONADA (y la audita en su propia BD)
        incidencia = incidenciaClient.solucionar(incidencia.getIdIncidencia(),
                Map.of("lugarSolucion", request.getLugarSolucion()));

        return InformeTecnicoResponse.fromEntity(informe, Map.of(incidencia.getIdIncidencia(), incidencia),
                datosExternos.nombresUsuarios());
    }
}
