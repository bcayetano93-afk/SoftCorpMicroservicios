package com.softcorp.soporte.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// Copia de la forma del JSON que devuelve ms-incidencias en /internal/incidencias (Feign lo llena).
// Cada microservicio tiene su propia copia del DTO: comparten el formato JSON, no las clases.
@Data
@NoArgsConstructor
@AllArgsConstructor
public class IncidenciaResumenDTO {
    private Long idIncidencia;
    private String codigoEquipo;
    private String estado;            // PENDIENTE / SOLUCIONADO
    private String ubicacionEquipo;   // OFICINA_USUARIO / AREA_SOPORTE
    private Long idTecnico;           // técnico asignado (null si no tiene)
}
