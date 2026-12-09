package com.softcorp.soporte.service;

import com.softcorp.soporte.dto.ChartItemDTO;
import com.softcorp.soporte.dto.SoporteHistorialDTO;
import com.softcorp.soporte.dto.SoporteResumenDTO;
import com.softcorp.soporte.model.SolicitudRepuesto;
import com.softcorp.soporte.repository.DiccionarioFallaRepository;
import com.softcorp.soporte.repository.InformeTecnicoRepository;
import com.softcorp.soporte.repository.SolicitudRepuestoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// Datos de soporte que se consultan desde fuera de las pantallas de soporte:
// - API interna para ms-incidencias (HU10, HU12, KPIs del resumen)
// - los 2 charts de soporte del dashboard (el Gateway enruta esas URLs a este ms)
@Service
@RequiredArgsConstructor
public class SoporteInternoService {

    private final SolicitudRepuestoRepository solicitudRepository;
    private final InformeTecnicoRepository informeRepository;
    private final DiccionarioFallaRepository fallaRepository;

    // HU10: ids de incidencias que esperan un repuesto (antes: EXISTS dentro de la consulta de incidencias)
    @Transactional(readOnly = true)
    public List<Long> incidenciasConRepuestoPendiente() {
        return solicitudRepository.findIdsIncidenciaByEstado(SolicitudRepuesto.SOLICITADO);
    }

    // HU12: informes y repuestos RECIBIDOS de las incidencias de un equipo
    @Transactional(readOnly = true)
    public SoporteHistorialDTO historial(List<Long> idsIncidencias) {
        List<SoporteHistorialDTO.Informe> informes = informeRepository.findByIdIncidenciaIn(idsIncidencias).stream()
                .map(i -> SoporteHistorialDTO.Informe.builder()
                        .idIncidencia(i.getIdIncidencia())
                        .diagnostico(i.getDiagnostico())
                        .solucionAplicada(i.getSolucionAplicada())
                        .piezasCambiadas(i.getPiezasCambiadas())
                        .build())
                .toList();

        List<SoporteHistorialDTO.Repuesto> repuestos = solicitudRepository
                .findByIdIncidenciaInAndEstadoOrderByFechaSolicitudDesc(idsIncidencias, SolicitudRepuesto.RECIBIDO)
                .stream()
                .map(s -> SoporteHistorialDTO.Repuesto.builder()
                        .idIncidencia(s.getIdIncidencia())
                        .codigoRepuesto(s.getCodigoRepuesto())
                        .nombreRepuesto(s.getNombreRepuesto())
                        .cantidad(s.getCantidad())
                        .fechaSolicitud(s.getFechaSolicitud())
                        .fechaRespuesta(s.getFechaRespuesta())
                        .build())
                .toList();

        return new SoporteHistorialDTO(informes, repuestos);
    }

    // KPIs del dashboard que salen de las tablas de soporte
    @Transactional(readOnly = true)
    public SoporteResumenDTO resumen() {
        return new SoporteResumenDTO(
                solicitudRepository.countByEstado(SolicitudRepuesto.SOLICITADO),
                fallaRepository.count());
    }

    // Chart: fallas documentadas por categoría
    @Transactional(readOnly = true)
    public List<ChartItemDTO> fallasPorCategoria() {
        return fallaRepository.countPorCategoria().stream()
                .map(row -> ChartItemDTO.builder()
                        .etiqueta(String.valueOf(row[0]))
                        .cantidad(((Number) row[1]).longValue())
                        .build())
                .toList();
    }

    // Chart: solicitudes de repuesto por estado
    @Transactional(readOnly = true)
    public List<ChartItemDTO> repuestosPorEstado() {
        return solicitudRepository.countPorEstado().stream()
                .map(row -> ChartItemDTO.builder()
                        .etiqueta(String.valueOf(row[0]))
                        .cantidad(((Number) row[1]).longValue())
                        .build())
                .toList();
    }
}
