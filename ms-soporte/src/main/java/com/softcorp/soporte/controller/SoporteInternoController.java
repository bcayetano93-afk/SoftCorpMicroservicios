package com.softcorp.soporte.controller;

import com.softcorp.soporte.dto.SoporteHistorialDTO;
import com.softcorp.soporte.dto.SoporteResumenDTO;
import com.softcorp.soporte.service.SoporteInternoService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// API INTERNA de ms-soporte: la consume ms-incidencias con Feign (SoporteClient).
// No está publicada en el Gateway; exige token válido y el header X-Gateway-Request.
@RestController
@RequestMapping("/internal/soporte")
@RequiredArgsConstructor
public class SoporteInternoController {

    private final SoporteInternoService soporteService;

    // HU10: ids de incidencias con un repuesto SOLICITADO
    @GetMapping("/repuestos-pendientes")
    public List<Long> repuestosPendientes() {
        return soporteService.incidenciasConRepuestoPendiente();
    }

    // HU12: informes y repuestos RECIBIDOS de un grupo de incidencias. Ej.: ?ids=8,12,13
    @GetMapping("/historial")
    public SoporteHistorialDTO historial(@RequestParam List<Long> ids) {
        return soporteService.historial(ids);
    }

    // KPIs del dashboard: repuestos pendientes y fallas documentadas
    @GetMapping("/resumen")
    public SoporteResumenDTO resumen() {
        return soporteService.resumen();
    }
}
