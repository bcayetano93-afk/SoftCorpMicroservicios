package com.softcorp.soporte.controller;

import com.softcorp.soporte.dto.ChartItemDTO;
import com.softcorp.soporte.service.SoporteInternoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// Los 2 charts del dashboard que usan datos de soporte. Tienen la MISMA URL que en el monolito
// (/api/v1/dashboard/...): el Gateway, con la ruta "soporte-dashboard" (order -1), las envía a este
// microservicio, y el resto de /api/v1/dashboard/** a ms-incidencias. Angular no nota la diferencia.
@RestController
@RequestMapping("/api/v1/dashboard")
@RequiredArgsConstructor
public class DashboardSoporteController {

    private final SoporteInternoService soporteService;

    // Chart Donut: fallas del diccionario por categoría
    @GetMapping("/fallas-por-categoria")
    public ResponseEntity<List<ChartItemDTO>> fallasPorCategoria() {
        return ResponseEntity.ok(soporteService.fallasPorCategoria());
    }

    // Chart: solicitudes de repuesto por estado
    @GetMapping("/repuestos-por-estado")
    public ResponseEntity<List<ChartItemDTO>> repuestosPorEstado() {
        return ResponseEntity.ok(soporteService.repuestosPorEstado());
    }
}
