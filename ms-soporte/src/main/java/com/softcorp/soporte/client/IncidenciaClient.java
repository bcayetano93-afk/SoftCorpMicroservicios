package com.softcorp.soporte.client;

import com.softcorp.soporte.dto.IncidenciaResumenDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

// Cliente HTTP hacia la API interna de ms-incidencias.
// Reemplaza el IncidenciaRepository que el monolito usaba directamente en los services de soporte.
@FeignClient(name = "ms-incidencias", path = "/internal/incidencias")
public interface IncidenciaClient {

    // HU07/HU08: validar que exista, esté PENDIENTE y sea del técnico
    @GetMapping("/{id}")
    IncidenciaResumenDTO buscar(@PathVariable("id") Long id);

    // Listados: código de equipo y ubicación de varias incidencias en una sola llamada
    @GetMapping
    List<IncidenciaResumenDTO> buscarVarias(@RequestParam("ids") List<Long> ids);

    // HU07: trasladar el equipo al área de soporte
    @PutMapping("/{id}/traslado")
    IncidenciaResumenDTO trasladar(@PathVariable("id") Long id);

    // HU08: marcar la incidencia como SOLUCIONADA; body = {"lugarSolucion": "AREA_SOPORTE"}
    @PutMapping("/{id}/solucion")
    IncidenciaResumenDTO solucionar(@PathVariable("id") Long id, @RequestBody Map<String, String> body);
}
