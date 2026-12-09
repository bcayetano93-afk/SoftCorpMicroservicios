package com.softcorp.acceso.dto;

import com.softcorp.acceso.model.Usuario;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// Datos de un usuario que otros microservicios pueden pedir (sin contraseña)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioResumenDTO {
    private Long id;
    private String username;
    private String nombre;            // "Luis Mendoza"
    private String rol;               // "TECNICO"
    private Integer limiteAtencion;   // cupo del técnico (HU05)

    public static UsuarioResumenDTO fromEntity(Usuario u) {
        return UsuarioResumenDTO.builder()
                .id(u.getId())
                .username(u.getUsername())
                .nombre(u.getPersona().getNombres() + " " + u.getPersona().getApellidoPaterno())
                .rol(u.getRol().getCodigo())
                .limiteAtencion(u.getLimiteAtencion())
                .build();
    }
}