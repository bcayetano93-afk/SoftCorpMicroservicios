package com.softcorp.incidencias.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// Copia de la forma del JSON que devuelve ms-acceso en /internal/usuarios (Feign lo llena)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioResumenDTO {
    private Long id;
    private String username;
    private String nombre;
    private String rol;
    private Integer limiteAtencion;
}