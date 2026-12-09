package com.softcorp.soporte.dto;

import com.softcorp.soporte.model.InformeTecnico;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

// Respuesta de un informe técnico (HU08). Mismo JSON que el monolito.
// MICROSERVICIOS: código de equipo y estado de la incidencia vienen de ms-incidencias;
// el nombre del técnico, de ms-acceso.
@Data
@Builder
public class InformeTecnicoResponse {
    private Long idInforme;
    private Long idIncidencia;
    private String codigoIncidencia;
    private String codigoEquipo;
    private String tecnico;
    private String diagnostico;
    private String solucionAplicada;
    private String piezasCambiadas;
    private String lugarSolucion;
    private LocalDateTime fechaInforme;
    private String estadoIncidencia;

    public static InformeTecnicoResponse fromEntity(InformeTecnico informe,
                                                    Map<Long, IncidenciaResumenDTO> incidencias,
                                                    Map<Long, String> nombres) {
        IncidenciaResumenDTO inc = incidencias.get(informe.getIdIncidencia());
        return InformeTecnicoResponse.builder()
                .idInforme(informe.getIdInforme())
                .idIncidencia(informe.getIdIncidencia())
                .codigoIncidencia(String.format("INC-%04d", informe.getIdIncidencia()))
                .codigoEquipo(inc != null ? inc.getCodigoEquipo() : null)
                .tecnico(nombres.get(informe.getIdTecnico()))
                .diagnostico(informe.getDiagnostico())
                .solucionAplicada(informe.getSolucionAplicada())
                .piezasCambiadas(informe.getPiezasCambiadas())
                .lugarSolucion(informe.getLugarSolucion())
                .fechaInforme(informe.getFechaInforme())
                .estadoIncidencia(inc != null ? inc.getEstado() : null)
                .build();
    }

    public static List<InformeTecnicoResponse> fromEntities(List<InformeTecnico> lista,
                                                            Map<Long, IncidenciaResumenDTO> incidencias,
                                                            Map<Long, String> nombres) {
        return lista.stream().map(i -> fromEntity(i, incidencias, nombres)).toList();
    }
}
