package com.softcorp.incidencias.client;

import com.softcorp.incidencias.dto.UsuarioResumenDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

// Cliente HTTP hacia ms-acceso. Solo se declara la interfaz: Spring genera la implementación.
@FeignClient(name = "ms-acceso", path = "/internal/usuarios")
public interface AccesoClient {

    @GetMapping
    List<UsuarioResumenDTO> listar();                         // todos (para el mapa de nombres)

    @GetMapping("/tecnicos")
    List<UsuarioResumenDTO> tecnicos();                       // HU05 disponibilidad

    @GetMapping("/{id}")
    UsuarioResumenDTO buscar(@PathVariable("id") Long id);    // HU05 asignar
}