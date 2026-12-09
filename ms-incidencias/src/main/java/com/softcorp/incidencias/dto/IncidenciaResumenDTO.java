package com.softcorp.incidencias.dto;

import com.softcorp.incidencias.model.Incidencia;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// API INTERNA: datos mínimos de una incidencia que necesita ms-soporte.
// ms-soporte no tiene la tabla incidencia: para validar (estado, técnico asignado) y para mostrar
// el código de equipo en sus listados, le pide este resumen a ms-incidencias por Feign.
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IncidenciaResumenDTO {
    private Long idIncidencia;
    private String codigoEquipo;
    private String estado;            // PENDIENTE / SOLUCIONADO
    private String ubicacionEquipo;   // OFICINA_USUARIO / AREA_SOPORTE
    private Long idTecnico;           // null si aún no tiene técnico

    public static IncidenciaResumenDTO fromEntity(Incidencia i) {
        return IncidenciaResumenDTO.builder()
                .idIncidencia(i.getIdIncidencia())
                .codigoEquipo(i.getCodigoEquipo())
                .estado(i.getEstado())
                .ubicacionEquipo(i.getUbicacionEquipo())
                .idTecnico(i.getIdTecnico())
                .build();
    }
}
