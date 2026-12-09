package com.softcorp.incidencias.service;

import com.softcorp.incidencias.dto.ChartItemDTO;
import com.softcorp.incidencias.dto.ChartSerieEstadoDTO;
import com.softcorp.incidencias.dto.DashboardResumenDTO;
import com.softcorp.incidencias.dto.RendimientoTecnicoDTO;
import com.softcorp.incidencias.model.Incidencia;
import com.softcorp.incidencias.repository.IncidenciaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.softcorp.incidencias.client.AccesoClient;
import com.softcorp.incidencias.client.SoporteClient;
import com.softcorp.incidencias.dto.SoporteResumenDTO;
import feign.FeignException;
import lombok.extern.slf4j.Slf4j;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.List;

// Datos de los gráficos del dashboard (PC3) que dependen de incidencias.
// Los charts de fallas y repuestos los sirve ms-soporte (el Gateway enruta esas 2 URLs allá).
@Slf4j
@Service
@RequiredArgsConstructor
public class DashboardService {

    private final IncidenciaRepository incidenciaRepository;
    private final AccesoClient accesoClient;       // técnicos con nombre y límite (ms-acceso)
    private final SoporteClient soporteClient;     // KPIs de repuestos y fallas (ms-soporte)

    // readOnly = true evita que Hibernate mantenga snapshots de dirty checking en memoria
    @Transactional(readOnly = true)
    public DashboardResumenDTO resumen() {
        SoporteResumenDTO soporte = resumenSoporte();
        return DashboardResumenDTO.builder()
                .totalIncidencias(incidenciaRepository.count())
                .incidenciasPendientes(incidenciaRepository.countByEstado(Incidencia.PENDIENTE))
                .incidenciasSolucionadas(incidenciaRepository.countByEstado(Incidencia.SOLUCIONADO))
                .equiposEnSoporte(incidenciaRepository.countByUbicacionEquipoAndEstado(
                        Incidencia.UBICACION_SOPORTE, Incidencia.PENDIENTE))
                .repuestosPendientes(soporte.getRepuestosPendientes())     // dato de ms-soporte
                .fallasDocumentadas(soporte.getFallasDocumentadas())       // dato de ms-soporte
                .build();
    }

    // Si ms-soporte no responde, las tarjetas de repuestos y fallas muestran 0 en lugar de romper el dashboard
    private SoporteResumenDTO resumenSoporte() {
        try {
            return soporteClient.resumen();
        } catch (FeignException e) {
            log.warn("ms-soporte no disponible, KPIs de soporte en 0: {}", e.getMessage());
            return new SoporteResumenDTO(0L, 0L);
        }
    }

    // Mapea filas [fecha, registradas, solucionadas]; Number.longValue() evita errores entre BigInteger y Long
    @Transactional(readOnly = true)
    public List<ChartSerieEstadoDTO> evolucionDiaria() {
        return incidenciaRepository.evolucionDiaria().stream()
                .map(row -> ChartSerieEstadoDTO.builder()
                        .categoria(String.valueOf(row[0]))
                        .pendientes(((Number) row[1]).longValue())
                        .solucionadas(((Number) row[2]).longValue())
                        .build())
                .toList();
    }

    // Conteo de pendientes vs solucionadas agrupado por área para el Radar
    @Transactional(readOnly = true)
    public List<ChartSerieEstadoDTO> incidenciasPorArea() {
        return incidenciaRepository.countPorAreaYEstado().stream()
                .map(row -> ChartSerieEstadoDTO.builder()
                        .categoria(String.valueOf(row[0]))
                        .pendientes(((Number) row[1]).longValue())
                        .solucionadas(((Number) row[2]).longValue())
                        .build())
                .toList();
    }

    // Heatmap: conteos por técnico (esta BD) + técnicos con nombre y límite (ms-acceso)
    @Transactional(readOnly = true)
    public List<RendimientoTecnicoDTO> rendimientoTecnicos() {
        Map<Long, Object[]> conteos = incidenciaRepository.contarPorTecnico().stream()
                .collect(Collectors.toMap(row -> ((Number) row[0]).longValue(), row -> row));

        // Se recorre la lista de ms-acceso: así aparecen también los técnicos con 0 incidencias
        return accesoClient.tecnicos().stream()
                .map(t -> {
                    Object[] row = conteos.get(t.getId());
                    long pendientes = row != null ? ((Number) row[1]).longValue() : 0;
                    long solucionadas = row != null ? ((Number) row[2]).longValue() : 0;
                    return RendimientoTecnicoDTO.builder()
                            .tecnico(t.getNombre())
                            .pendientes(pendientes)
                            .solucionadas(solucionadas)
                            .limiteAtencion((long) t.getLimiteAtencion())
                            .totalAsignadas(pendientes + solucionadas)
                            .build();
                })
                .toList();
    }


}
