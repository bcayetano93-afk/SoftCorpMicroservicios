package com.softcorp.incidencias.client;

import com.softcorp.incidencias.dto.SoporteHistorialDTO;
import com.softcorp.incidencias.dto.SoporteResumenDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

// Cliente HTTP hacia ms-soporte (API interna). Reemplaza los repositorios de soporte
// (SolicitudRepuestoRepository, InformeTecnicoRepository, DiccionarioFallaRepository)
// que el monolito usaba directamente en reportes, historial y dashboard.
@FeignClient(name = "ms-soporte", path = "/internal/soporte")
public interface SoporteClient {

    // HU10: ids de incidencias que esperan un repuesto (solicitud en estado SOLICITADO)
    @GetMapping("/repuestos-pendientes")
    List<Long> incidenciasConRepuestoPendiente();

    // HU12: informes y repuestos RECIBIDOS de un grupo de incidencias
    @GetMapping("/historial")
    SoporteHistorialDTO historial(@RequestParam("ids") List<Long> idsIncidencias);

    // Dashboard: repuestos pendientes y fallas documentadas
    @GetMapping("/resumen")
    SoporteResumenDTO resumen();
}
