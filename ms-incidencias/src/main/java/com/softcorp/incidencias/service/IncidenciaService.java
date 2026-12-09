package com.softcorp.incidencias.service;

import com.softcorp.incidencias.auditoria.AuditoriaService;
import com.softcorp.incidencias.client.AccesoClient;
import com.softcorp.incidencias.dto.IncidenciaRequest;
import com.softcorp.incidencias.dto.IncidenciaResponse;
import com.softcorp.incidencias.dto.IncidenciaResumenDTO;
import com.softcorp.incidencias.dto.TecnicoDisponibilidadResponse;
import com.softcorp.incidencias.dto.UsuarioResumenDTO;
import com.softcorp.incidencias.model.Incidencia;
import com.softcorp.incidencias.repository.IncidenciaRepository;
import com.softcorp.incidencias.security.UsuarioToken;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Map;
import java.util.stream.Collectors;

// Lógica de incidencias (HU04, HU05, HU06) + API interna para ms-soporte.
// Diferencia con el monolito: los datos de usuarios (técnicos, cupo, nombres) ya no se leen de la BD,
// se piden a ms-acceso por Feign (AccesoClient), y quien hace la petición sale del token (UsuarioToken).
@Service
@RequiredArgsConstructor
public class IncidenciaService {
    private final IncidenciaRepository incidenciaRepository;
    private final AccesoClient accesoClient;          // antes: UsuarioRepository
    private final AuditoriaService auditoriaService;

    @Transactional(readOnly = true)
    public List<IncidenciaResponse> listar() {
        return IncidenciaResponse.fromEntities(
                incidenciaRepository.findAllByOrderByIdIncidenciaDesc(), nombresUsuarios());
    }

    // HU06: bandeja "Mis tareas" del técnico autenticado (su id viene del token)
    @Transactional(readOnly = true)
    public List<IncidenciaResponse> misTareas(UsuarioToken tecnico, String estado) {
        String estadoFiltro = null;
        if (estado != null && !estado.isBlank()) {
            estadoFiltro = estado.trim().toUpperCase();
            if (!Incidencia.PENDIENTE.equals(estadoFiltro) && !Incidencia.SOLUCIONADO.equals(estadoFiltro)) {
                throw new IllegalArgumentException("El estado debe ser PENDIENTE o SOLUCIONADO");
            }
        }
        return IncidenciaResponse.fromEntities(
                incidenciaRepository.findMisTareas(tecnico.id(), estadoFiltro), nombresUsuarios());
    }

    // HU06: detalle de incidencia
    @Transactional(readOnly = true)
    public IncidenciaResponse obtenerPorId(Long idIncidencia) {
        Incidencia incidencia = incidenciaRepository.findById(idIncidencia)
                .orElseThrow(() -> new IllegalArgumentException("La incidencia no existe"));
        return IncidenciaResponse.fromEntity(incidencia, nombresUsuarios());
    }

    // HU04: registrar incidencia (quien registra sale del token)
    @Transactional
    public IncidenciaResponse registrar(IncidenciaRequest request, UsuarioToken registradoPor) {
        Incidencia incidencia = Incidencia.builder()
                .codigoEquipo(request.getCodigoEquipo().trim().toUpperCase())
                .problema(request.getProblema().trim())
                .usuarioResponsable(request.getUsuarioResponsable().trim())
                .area(request.getArea() != null && !request.getArea().isBlank()
                        ? request.getArea().trim() : null)
                .medioReporte(request.getMedioReporte())
                .fechaRegistro(LocalDateTime.now())
                .idRegistradoPor(registradoPor.id())
                .estado(Incidencia.PENDIENTE)
                .ubicacionEquipo(Incidencia.UBICACION_OFICINA)
                .build();
        incidencia = incidenciaRepository.save(incidencia);

        auditoriaService.registrarCreacion(
                "public", "incidencia", incidencia.getIdIncidencia().toString(), "Incidencias");

        return IncidenciaResponse.fromEntity(incidencia, nombresUsuarios());
    }

    // HU05: asignar técnico respetando su cupo (datos del técnico vía Feign)
    @Transactional
    public IncidenciaResponse asignar(Long idIncidencia, Long idTecnico) {
        Incidencia incidencia = incidenciaRepository.findById(idIncidencia)
                .orElseThrow(() -> new IllegalArgumentException("La incidencia no existe"));

        if (!Incidencia.PENDIENTE.equals(incidencia.getEstado()))
            throw new IllegalArgumentException("Solo se pueden asignar incidencias pendientes");
        if (incidencia.getIdTecnico() != null)
            throw new IllegalArgumentException("La incidencia ya tiene un técnico asignado");

        UsuarioResumenDTO tecnico = buscarUsuario(idTecnico);              // Feign → ms-acceso
        if (!"TECNICO".equals(tecnico.getRol()))
            throw new IllegalArgumentException("El técnico no existe");

        long carga = incidenciaRepository.countByIdTecnicoAndEstado(tecnico.getId(), Incidencia.PENDIENTE);
        if (carga >= tecnico.getLimiteAtencion())
            throw new IllegalArgumentException("El técnico ya alcanzó su límite de atención ("
                    + carga + " de " + tecnico.getLimiteAtencion() + ")");

        Incidencia estadoAnterior = new Incidencia(incidencia);
        incidencia.setIdTecnico(tecnico.getId());
        incidencia.setFechaAsignacion(LocalDateTime.now());
        incidencia = incidenciaRepository.save(incidencia);

        auditoriaService.registrarActualizacion(
                "public", "incidencia", incidencia.getIdIncidencia().toString(), "Asignación",
                estadoAnterior, incidencia);

        return IncidenciaResponse.fromEntity(incidencia, nombresUsuarios());
    }

    // HU05: técnicos (Feign) + su carga de pendientes (esta BD)
    @Transactional(readOnly = true)
    public List<TecnicoDisponibilidadResponse> disponibilidadTecnicos() {
        return accesoClient.tecnicos().stream()
                .map(tecnico -> {
                    long carga = incidenciaRepository.countByIdTecnicoAndEstado(tecnico.getId(), Incidencia.PENDIENTE);
                    return TecnicoDisponibilidadResponse.builder()
                            .idTecnico(tecnico.getId())
                            .nombre(tecnico.getNombre())
                            .carga(carga)
                            .limite(tecnico.getLimiteAtencion())
                            .disponible(carga < tecnico.getLimiteAtencion())
                            .build();
                })
                .toList();
    }

    // ===================== API INTERNA (la usa ms-soporte por Feign) =====================

    // HU07/HU08: resumen de una incidencia para que ms-soporte valide estado y técnico asignado
    @Transactional(readOnly = true)
    public IncidenciaResumenDTO resumen(Long idIncidencia) {
        return IncidenciaResumenDTO.fromEntity(buscarIncidencia(idIncidencia));
    }

    // Listados de ms-soporte: resúmenes de varias incidencias en una sola consulta
    @Transactional(readOnly = true)
    public List<IncidenciaResumenDTO> resumenes(List<Long> ids) {
        return incidenciaRepository.findAllById(ids).stream().map(IncidenciaResumenDTO::fromEntity).toList();
    }

    // HU07: el técnico pidió un repuesto con traslado → el equipo pasa al área de soporte.
    // Si ya estaba en soporte no se cambia nada (la operación se puede repetir sin efectos: idempotente).
    @Transactional
    public IncidenciaResumenDTO trasladarASoporte(Long idIncidencia) {
        Incidencia incidencia = buscarIncidencia(idIncidencia);
        if (!Incidencia.UBICACION_SOPORTE.equals(incidencia.getUbicacionEquipo())) {
            Incidencia estadoAnterior = new Incidencia(incidencia);
            incidencia.setUbicacionEquipo(Incidencia.UBICACION_SOPORTE);
            incidencia.setFechaTraslado(LocalDateTime.now());
            incidencia = incidenciaRepository.save(incidencia);
            auditoriaService.registrarActualizacion(
                    "public", "incidencia", incidencia.getIdIncidencia().toString(),
                    "SolicitudRepuesto", estadoAnterior, incidencia);
        }
        return IncidenciaResumenDTO.fromEntity(incidencia);
    }

    // HU08: ms-soporte registró el informe técnico → la incidencia queda SOLUCIONADA
    @Transactional
    public IncidenciaResumenDTO solucionar(Long idIncidencia, String lugarSolucion) {
        Incidencia incidencia = buscarIncidencia(idIncidencia);
        if (!Incidencia.PENDIENTE.equals(incidencia.getEstado())) {
            throw new IllegalArgumentException("La incidencia ya se encuentra solucionada");
        }
        Incidencia estadoAnterior = new Incidencia(incidencia);
        incidencia.setEstado(Incidencia.SOLUCIONADO);
        incidencia.setFechaSolucion(LocalDateTime.now());
        incidencia.setUbicacionEquipo(lugarSolucion);
        incidencia = incidenciaRepository.save(incidencia);
        auditoriaService.registrarActualizacion(
                "public", "incidencia", incidencia.getIdIncidencia().toString(),
                "InformeTecnico", estadoAnterior, incidencia);
        return IncidenciaResumenDTO.fromEntity(incidencia);
    }

    // 404 si no existe (NoSuchElementException → GlobalExceptionHandler); ms-soporte lo recibe como FeignException.NotFound
    private Incidencia buscarIncidencia(Long idIncidencia) {
        return incidenciaRepository.findById(idIncidencia)
                .orElseThrow(() -> new NoSuchElementException("La incidencia no existe"));
    }

    // ===================== Apoyo: datos de ms-acceso =====================

    // Mapa id → nombre con UNA sola llamada a ms-acceso (lo reutilizan reportes e historial)
    public Map<Long, String> nombresUsuarios() {
        return accesoClient.listar().stream()
                .collect(Collectors.toMap(UsuarioResumenDTO::getId, UsuarioResumenDTO::getNombre));
    }

    // Si ms-acceso responde 404, Feign lanza FeignException.NotFound: lo traducimos a un 400 claro
    private UsuarioResumenDTO buscarUsuario(Long idUsuario) {
        try {
            return accesoClient.buscar(idUsuario);
        } catch (FeignException.NotFound e) {
            throw new IllegalArgumentException("El técnico no existe");
        }
    }
}