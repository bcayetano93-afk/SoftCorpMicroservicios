package com.softcorp.soporte.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// API INTERNA: respuesta de GET /internal/soporte/resumen.
// Los 2 KPIs del dashboard que salen de las tablas de soporte (los muestra ms-incidencias en /dashboard/resumen).
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SoporteResumenDTO {
    private Long repuestosPendientes;   // solicitudes en estado SOLICITADO
    private Long fallasDocumentadas;    // filas del diccionario de fallas
}
