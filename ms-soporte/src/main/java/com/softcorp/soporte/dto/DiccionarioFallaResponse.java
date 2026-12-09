package com.softcorp.soporte.dto;

import com.softcorp.soporte.model.DiccionarioFalla;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

// Respuesta de una falla del diccionario (HU09). Mismo JSON que el monolito.
// MICROSERVICIOS: el nombre del autor viene de ms-acceso (mapa nombres), antes de f.getAutor().getPersona().
@Data
@Builder
public class DiccionarioFallaResponse {
    private Long idFalla;
    private String codigoFalla;
    private String titulo;
    private String categoria;
    private String sintomas;
    private String causaProbable;
    private String solucion;
    private String autor;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static DiccionarioFallaResponse fromEntity(DiccionarioFalla f, Map<Long, String> nombres) {
        return DiccionarioFallaResponse.builder()
                .idFalla(f.getIdFalla())
                .codigoFalla(f.getCodigoFalla())
                .titulo(f.getTitulo())
                .categoria(f.getCategoria())
                .sintomas(f.getSintomas())
                .causaProbable(f.getCausaProbable())
                .solucion(f.getSolucion())
                .autor(nombres.get(f.getIdAutor()))
                .createdAt(f.getCreatedAt())
                .updatedAt(f.getUpdatedAt())
                .build();
    }

    public static List<DiccionarioFallaResponse> fromEntities(List<DiccionarioFalla> lista, Map<Long, String> nombres) {
        return lista.stream().map(f -> fromEntity(f, nombres)).toList();
    }
}
