package com.softcorp.acceso.controller;

import com.softcorp.acceso.dto.UsuarioResumenDTO;
import com.softcorp.acceso.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.NoSuchElementException;

// API INTERNA: la consumen otros microservicios con Feign. El Gateway NO la publica.
@RestController
@RequestMapping("/internal/usuarios")
@RequiredArgsConstructor
public class UsuarioInternoController {

    private final UsuarioRepository usuarioRepository;

    // Todos los usuarios: ms-incidencias arma un mapa id -> nombre para reportes y tablas
    @GetMapping
    public List<UsuarioResumenDTO> listar() {
        return usuarioRepository.findAll().stream().map(UsuarioResumenDTO::fromEntity).toList();
    }

    // Técnicos con su cupo: HU05 disponibilidad
    @GetMapping("/tecnicos")
    public List<UsuarioResumenDTO> tecnicos() {
        return usuarioRepository.findByRolCodigoOrderByIdAsc("TECNICO").stream()
                .map(UsuarioResumenDTO::fromEntity).toList();
    }

    // Un usuario: HU05 valida que el elegido sea TECNICO y lee su límite
    @GetMapping("/{id}")
    public UsuarioResumenDTO buscar(@PathVariable Long id) {
        return usuarioRepository.findById(id).map(UsuarioResumenDTO::fromEntity)
                .orElseThrow(() -> new NoSuchElementException("El usuario no existe"));   // → 404
    }
}