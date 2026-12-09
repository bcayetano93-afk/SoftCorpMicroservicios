package com.softcorp.incidencias.security;

// El usuario autenticado, construido desde los datos del JWT (no desde una tabla).
// "record" = clase inmutable de Java: crea constructor, getters (id(), rol()...), equals y toString.
public record UsuarioToken(Long id, String username, String rol, String nombre) {
}