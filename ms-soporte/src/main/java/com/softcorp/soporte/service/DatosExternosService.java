package com.softcorp.soporte.service;

import com.softcorp.soporte.client.AccesoClient;
import com.softcorp.soporte.client.IncidenciaClient;
import com.softcorp.soporte.dto.IncidenciaResumenDTO;
import com.softcorp.soporte.dto.UsuarioResumenDTO;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

// Punto único donde ms-soporte obtiene datos de OTROS microservicios (patrón Aggregator):
// - de ms-incidencias: estado, técnico asignado y código de equipo de las incidencias
// - de ms-acceso: nombres de los técnicos
// Los services de negocio lo usan en vez de los repositorios de incidencia/usuario del monolito.
@Service
@RequiredArgsConstructor
public class DatosExternosService {

    private final IncidenciaClient incidenciaClient;
    private final AccesoClient accesoClient;

    // Una incidencia; si ms-incidencias responde 404 se traduce al mismo mensaje del monolito
    public IncidenciaResumenDTO incidencia(Long idIncidencia) {
        try {
            return incidenciaClient.buscar(idIncidencia);
        } catch (FeignException.NotFound e) {
            throw new IllegalArgumentException("La incidencia no existe");
        }
    }

    // Varias incidencias en UNA llamada → mapa id → resumen (para armar listados)
    public Map<Long, IncidenciaResumenDTO> incidencias(Collection<Long> ids) {
        if (ids.isEmpty()) {
            return Map.of();
        }
        List<Long> distintos = ids.stream().distinct().toList();
        return incidenciaClient.buscarVarias(distintos).stream()
                .collect(Collectors.toMap(IncidenciaResumenDTO::getIdIncidencia, Function.identity()));
    }

    // Mapa id → "Nombre Apellido" de todos los usuarios con UNA llamada a ms-acceso
    public Map<Long, String> nombresUsuarios() {
        return accesoClient.listar().stream()
                .collect(Collectors.toMap(UsuarioResumenDTO::getId, UsuarioResumenDTO::getNombre));
    }
}
