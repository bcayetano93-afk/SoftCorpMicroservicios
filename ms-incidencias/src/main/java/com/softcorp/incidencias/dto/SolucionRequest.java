package com.softcorp.incidencias.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// API INTERNA: cuerpo que envía ms-soporte al registrar un informe técnico (HU08),
// para que ms-incidencias marque la incidencia como SOLUCIONADA en el lugar indicado.
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SolucionRequest {

    @NotBlank(message = "El lugar de solución es obligatorio")
    @Pattern(regexp = "^(OFICINA_USUARIO|AREA_SOPORTE)$",
             message = "El lugar de solución debe ser OFICINA_USUARIO o AREA_SOPORTE")
    private String lugarSolucion;
}
