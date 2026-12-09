package com.softcorp.incidencias.controller;

import com.softcorp.incidencias.dto.IncidenciaResumenDTO;
import com.softcorp.incidencias.dto.SolucionRequest;
import com.softcorp.incidencias.service.IncidenciaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// API INTERNA de ms-incidencias: la consume ms-soporte con Feign (IncidenciaClient).
// El Gateway NO publica /internal/**; además exige token válido y el header X-Gateway-Request.
//
// Reemplaza lo que en el monolito hacía InformeTecnicoService / SolicitudRepuestoService
// directamente con incidenciaRepository (findById, save).
@RestController
@RequestMapping("/internal/incidencias")
@RequiredArgsConstructor
public class IncidenciaInternaController {

    private final IncidenciaService incidenciaService;

    // HU07/HU08: ms-soporte valida que la incidencia exista, esté PENDIENTE y sea del técnico
    @GetMapping("/{id}")
    public IncidenciaResumenDTO buscar(@PathVariable Long id) {
        return incidenciaService.resumen(id);
    }

    // Listados de ms-soporte: código de equipo y ubicación de varias incidencias en UNA llamada
    // Ej.: GET /internal/incidencias?ids=7,8,10
    @GetMapping
    public List<IncidenciaResumenDTO> buscarVarias(@RequestParam List<Long> ids) {
        return incidenciaService.resumenes(ids);
    }

    // HU07: al solicitar un repuesto con traslado, el equipo pasa al AREA_SOPORTE
    @PutMapping("/{id}/traslado")
    public IncidenciaResumenDTO trasladar(@PathVariable Long id) {
        return incidenciaService.trasladarASoporte(id);
    }

    // HU08: al registrar el informe técnico, la incidencia queda SOLUCIONADA
    @PutMapping("/{id}/solucion")
    public IncidenciaResumenDTO solucionar(@PathVariable Long id, @Valid @RequestBody SolucionRequest request) {
        return incidenciaService.solucionar(id, request.getLugarSolucion());
    }
}
