package com.softcorp.incidencias.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Forma del JSON que responde ms-soporte en GET /internal/soporte/historial?ids=...
// HU12: informes técnicos y repuestos RECIBIDOS de las incidencias de un equipo.
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SoporteHistorialDTO {

    private List<Informe> informes = new ArrayList<>();
    private List<Repuesto> repuestos = new ArrayList<>();

    // Solución registrada en el informe técnico de una incidencia
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Informe {
        private Long idIncidencia;
        private String diagnostico;
        private String solucionAplicada;
        private String piezasCambiadas;
    }

    // Repuesto que sí se cambió (solicitud en estado RECIBIDO)
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Repuesto {
        private Long idIncidencia;
        private String codigoRepuesto;
        private String nombreRepuesto;
        private Integer cantidad;
        private LocalDateTime fechaSolicitud;
        private LocalDateTime fechaRespuesta;
    }
}
