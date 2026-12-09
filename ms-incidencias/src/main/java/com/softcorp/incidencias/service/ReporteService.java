package com.softcorp.incidencias.service;

import com.softcorp.incidencias.client.SoporteClient;
import com.softcorp.incidencias.dto.EquipoComplicadoResponse;
import com.softcorp.incidencias.dto.SolucionadasPorDiaResponse;
import com.softcorp.incidencias.model.Incidencia;
import com.softcorp.incidencias.repository.IncidenciaRepository;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

// Reportes del jefe del área (sprint 4).
// Patrón Aggregator: combina datos de esta BD con los de ms-acceso (nombres) y ms-soporte (repuestos).
@Slf4j
@Service
@RequiredArgsConstructor
public class ReporteService {

    public static final String TRASLADADO = "TRASLADADO";
    public static final String ESPERA_REPUESTO = "ESPERA_REPUESTO";

    private final IncidenciaRepository incidenciaRepository;
    private final IncidenciaService incidenciaService;      // mapa de nombres (Feign a ms-acceso)
    private final SoporteClient soporteClient;              // repuestos pendientes (Feign a ms-soporte)

    // HU10: equipos trasladados al área o en espera de repuesto
    @Transactional(readOnly = true)
    public List<EquipoComplicadoResponse> equiposComplicados(String situacion, Long idTecnico) {
        String filtro = normalizarSituacion(situacion);
        LocalDate hoy = LocalDate.now();
        List<Long> conRepuesto = idsConRepuestoSolicitado();
        Map<Long, String> nombres = incidenciaService.nombresUsuarios();

        // Un "IN" con lista vacía puede fallar en algunos motores: -1 nunca coincide con un id real
        List<Long> idsParaConsulta = conRepuesto.isEmpty() ? List.of(-1L) : conRepuesto;

        return incidenciaRepository.findEquiposComplicados(idTecnico, idsParaConsulta).stream()
                .map(i -> aRespuesta(i, hoy, conRepuesto, nombres))
                .filter(e -> filtro == null
                        || (TRASLADADO.equals(filtro) && e.isTrasladado())
                        || (ESPERA_REPUESTO.equals(filtro) && e.isEsperaRepuesto()))
                .toList();
    }

    // HU11: solucionadas por día y técnico (los nombres vienen de ms-acceso)
    @Transactional(readOnly = true)
    public List<SolucionadasPorDiaResponse> solucionadasPorDia(LocalDate desde, LocalDate hasta) {
        if (hasta == null) hasta = LocalDate.now();
        if (desde == null) desde = hasta.minusDays(6);
        if (desde.isAfter(hasta)) {
            throw new IllegalArgumentException("La fecha 'desde' no puede ser posterior a 'hasta'");
        }
        Map<Long, String> nombres = incidenciaService.nombresUsuarios();

        return incidenciaRepository.countSolucionadasPorDiaYTecnico(desde, hasta).stream()
                .map(row -> {
                    Long idTecnico = ((Number) row[1]).longValue();
                    return SolucionadasPorDiaResponse.builder()
                            .fecha(aLocalDate(row[0]))
                            .tecnico(nombres.getOrDefault(idTecnico, "Técnico " + idTecnico))
                            .cantidad(((Number) row[2]).longValue())
                            .build();
                })
                .toList();
    }

    // Ids de incidencias con un repuesto SOLICITADO (antes: EXISTS sobre solicitud_repuesto).
    // Degradación elegante: si ms-soporte no responde, el reporte igual se muestra (solo con los trasladados).
    private List<Long> idsConRepuestoSolicitado() {
        try {
            return soporteClient.incidenciasConRepuestoPendiente();
        } catch (FeignException e) {
            log.warn("ms-soporte no disponible, HU10 sin 'espera de repuesto': {}", e.getMessage());
            return List.of();
        }
    }

    private LocalDate aLocalDate(Object valor) {
        return switch (valor) {
            case LocalDate ld -> ld;
            case java.sql.Date sqlDate -> sqlDate.toLocalDate();
            case java.sql.Timestamp ts -> ts.toLocalDateTime().toLocalDate();
            default -> LocalDate.parse(String.valueOf(valor));
        };
    }

    // Convierte la incidencia en una fila del reporte y calcula lo que no está en la tabla
    private EquipoComplicadoResponse aRespuesta(Incidencia i, LocalDate hoy,
                                                List<Long> conRepuesto, Map<Long, String> nombres) {
        boolean trasladado = Incidencia.UBICACION_SOPORTE.equals(i.getUbicacionEquipo());
        boolean esperaRepuesto = conRepuesto.contains(i.getIdIncidencia());

        return EquipoComplicadoResponse.builder()
                .idIncidencia(i.getIdIncidencia())
                .codigo(String.format("INC-%04d", i.getIdIncidencia()))
                .codigoEquipo(i.getCodigoEquipo())
                .problema(i.getProblema())
                .usuarioResponsable(i.getUsuarioResponsable())
                .area(i.getArea())
                .tecnico(i.getIdTecnico() != null ? nombres.get(i.getIdTecnico()) : null)
                .fechaRegistro(i.getFechaRegistro())
                .fechaTraslado(i.getFechaTraslado())
                .diasTranscurridos(ChronoUnit.DAYS.between(i.getFechaRegistro().toLocalDate(), hoy))
                .trasladado(trasladado)
                .esperaRepuesto(esperaRepuesto)
                .build();
    }

    // null o "TODOS" = sin filtro; si no, solo TRASLADADO o ESPERA_REPUESTO
    private String normalizarSituacion(String situacion) {
        if (situacion == null || situacion.isBlank() || "TODOS".equalsIgnoreCase(situacion.trim())) {
            return null;
        }
        String s = situacion.trim().toUpperCase();
        if (!TRASLADADO.equals(s) && !ESPERA_REPUESTO.equals(s)) {
            throw new IllegalArgumentException("La situación debe ser TRASLADADO o ESPERA_REPUESTO");
        }
        return s;
    }
}