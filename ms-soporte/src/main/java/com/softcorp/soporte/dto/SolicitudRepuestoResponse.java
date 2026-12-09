package com.softcorp.soporte.dto;

import com.softcorp.soporte.model.SolicitudRepuesto;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

// Respuesta de una solicitud de repuesto (HU07). El JSON es IGUAL al del monolito, así Angular no cambia.
// MICROSERVICIOS: el código de equipo y la ubicación vienen de ms-incidencias, y el nombre del
// técnico de ms-acceso (antes se leían de las relaciones s.getIncidencia() / s.getTecnico()).
@Data
@Builder
public class SolicitudRepuestoResponse {
    private Long idSolicitud;
    private String codigoSolicitud;
    private Long idIncidencia;
    private String codigoIncidencia;
    private String codigoEquipo;
    private String ubicacionEquipo;
    private String tecnico;
    private String codigoRepuesto;
    private String nombreRepuesto;
    private Integer cantidad;
    private String justificacion;
    private Boolean trasladarEquipo;
    private LocalDateTime fechaTraslado;
    private String estado;
    private LocalDateTime fechaSolicitud;
    private LocalDateTime fechaRespuesta;

    // incidencias: id → resumen (ms-incidencias) · nombres: idUsuario → nombre (ms-acceso)
    public static SolicitudRepuestoResponse fromEntity(SolicitudRepuesto s,
                                                       Map<Long, IncidenciaResumenDTO> incidencias,
                                                       Map<Long, String> nombres) {
        IncidenciaResumenDTO inc = incidencias.get(s.getIdIncidencia());
        return SolicitudRepuestoResponse.builder()
                .idSolicitud(s.getIdSolicitud())
                .codigoSolicitud(String.format("SOL-%04d", s.getIdSolicitud()))
                .idIncidencia(s.getIdIncidencia())
                .codigoIncidencia(String.format("INC-%04d", s.getIdIncidencia()))
                .codigoEquipo(inc != null ? inc.getCodigoEquipo() : null)
                .ubicacionEquipo(inc != null ? inc.getUbicacionEquipo() : null)
                .tecnico(nombres.get(s.getIdTecnico()))
                .codigoRepuesto(s.getCodigoRepuesto())
                .nombreRepuesto(s.getNombreRepuesto())
                .cantidad(s.getCantidad())
                .justificacion(s.getJustificacion())
                .trasladarEquipo(s.getTrasladarEquipo())
                .fechaTraslado(s.getFechaTraslado())
                .estado(s.getEstado())
                .fechaSolicitud(s.getFechaSolicitud())
                .fechaRespuesta(s.getFechaRespuesta())
                .build();
    }

    public static List<SolicitudRepuestoResponse> fromEntities(List<SolicitudRepuesto> lista,
                                                               Map<Long, IncidenciaResumenDTO> incidencias,
                                                               Map<Long, String> nombres) {
        return lista.stream().map(s -> fromEntity(s, incidencias, nombres)).toList();
    }
}
