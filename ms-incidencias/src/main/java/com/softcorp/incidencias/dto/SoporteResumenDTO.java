package com.softcorp.incidencias.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// Forma del JSON de GET /internal/soporte/resumen (ms-soporte):
// los 2 KPIs del dashboard que salen de las tablas de soporte.
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SoporteResumenDTO {
    private Long repuestosPendientes;   // solicitudes en estado SOLICITADO
    private Long fallasDocumentadas;    // filas del diccionario de fallas
}
