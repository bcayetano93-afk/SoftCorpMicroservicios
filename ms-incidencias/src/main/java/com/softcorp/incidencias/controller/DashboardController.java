package com.softcorp.incidencias.controller;

import com.softcorp.incidencias.dto.ChartItemDTO;
import com.softcorp.incidencias.dto.ChartSerieEstadoDTO;
import com.softcorp.incidencias.dto.DashboardResumenDTO;
import com.softcorp.incidencias.dto.RendimientoTecnicoDTO;
import com.softcorp.incidencias.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// Endpoints analíticos para el dashboard (accesible a cualquier usuario autenticado)
@RestController
@RequestMapping("/api/v1/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    // Tarjetas KPI principales del panel de bienvenida
    @GetMapping("/resumen")
    public ResponseEntity<DashboardResumenDTO> resumen() {
        return ResponseEntity.ok(dashboardService.resumen());
    }

    // Chart 1: Line / Area Chart
    @GetMapping("/evolucion-diaria")
    public ResponseEntity<List<ChartSerieEstadoDTO>> evolucionDiaria() {
        return ResponseEntity.ok(dashboardService.evolucionDiaria());
    }

    // Chart 2: Radar Chart
    @GetMapping("/incidencias-por-area")
    public ResponseEntity<List<ChartSerieEstadoDTO>> incidenciasPorArea() {
        return ResponseEntity.ok(dashboardService.incidenciasPorArea());
    }

    // Chart 3: Heatmap Chart
    @GetMapping("/rendimiento-tecnicos")
    public ResponseEntity<List<RendimientoTecnicoDTO>> rendimientoTecnicos() {
        return ResponseEntity.ok(dashboardService.rendimientoTecnicos());
    }


}
