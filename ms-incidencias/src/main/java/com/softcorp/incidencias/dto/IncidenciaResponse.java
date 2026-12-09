package com.softcorp.incidencias.dto;

import com.softcorp.incidencias.model.Incidencia;
import java.util.Map;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class IncidenciaResponse {
    private Long idIncidencia;
    private String codigo;
    private String codigoEquipo;
    private String problema;
    private String usuarioResponsable;
    private String area;
    private String medioReporte;
    private LocalDateTime fechaRegistro;
    private String registradoPor;
    private Long idTecnico;
    private String tecnico;
    private LocalDateTime fechaAsignacion;
    private String estado;
    private String ubicacionEquipo;
    private LocalDateTime fechaTraslado;
    private LocalDateTime fechaSolucion;

    // "nombres" = mapa idUsuario → "Nombre Apellido", armado con datos de ms-acceso (Feign)
    public static IncidenciaResponse fromEntity(Incidencia incidencia, Map<Long, String> nombres) {
        Long idTecnico = incidencia.getIdTecnico();
        return IncidenciaResponse.builder()
                .idIncidencia(incidencia.getIdIncidencia())
                .codigo(String.format("INC-%04d", incidencia.getIdIncidencia()))
                .codigoEquipo(incidencia.getCodigoEquipo())
                .problema(incidencia.getProblema())
                .usuarioResponsable(incidencia.getUsuarioResponsable())
                .area(incidencia.getArea())
                .medioReporte(incidencia.getMedioReporte())
                .fechaRegistro(incidencia.getFechaRegistro())
                .registradoPor(nombres.get(incidencia.getIdRegistradoPor()))
                .idTecnico(idTecnico)
                .tecnico(idTecnico != null ? nombres.get(idTecnico) : null)
                .fechaAsignacion(incidencia.getFechaAsignacion())
                .estado(incidencia.getEstado())
                .ubicacionEquipo(incidencia.getUbicacionEquipo())
                .fechaTraslado(incidencia.getFechaTraslado())
                .fechaSolucion(incidencia.getFechaSolucion())
                .build();
    }

    public static List<IncidenciaResponse> fromEntities(List<Incidencia> incidencias, Map<Long, String> nombres) {
        return incidencias.stream().map(i -> fromEntity(i, nombres)).toList();
    }
}

