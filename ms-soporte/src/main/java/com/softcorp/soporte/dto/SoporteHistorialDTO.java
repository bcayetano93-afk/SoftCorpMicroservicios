package com.softcorp.soporte.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

// API INTERNA: respuesta de GET /internal/soporte/historial?ids=...
// ms-incidencias la usa en HU12 para agregar al historial las soluciones y los repuestos cambiados.
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SoporteHistorialDTO {

    private List<Informe> informes;
    private List<Repuesto> repuestos;

    // Solución registrada en el informe técnico de una incidencia
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Informe {
        private Long idIncidencia;
        private String diagnostico;
        private String solucionAplicada;
        private String piezasCambiadas;
    }

    // Repuesto que sí se cambió (solicitud RECIBIDA)
    @Data
    @Builder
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
