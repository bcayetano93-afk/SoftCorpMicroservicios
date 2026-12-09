package com.softcorp.incidencias.service;

import com.softcorp.incidencias.security.UsuarioToken;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;

// Solo VALIDA tokens: los genera ms-acceso con la misma jwt.secret (del Config Server)
@Service
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secretKey;

    // Verifica firma y expiración; si falla lanza JwtException (o ExpiredJwtException) → 401
    public UsuarioToken obtenerUsuario(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();

        Object userId = claims.get("userId");
        if (userId == null) {
            throw new JwtException("El token no contiene userId; vuelva a iniciar sesión");
        }
        return new UsuarioToken(
                ((Number) userId).longValue(),            // el JSON trae el número como Integer o Long
                claims.getSubject(),                       // correo
                claims.get("role", String.class),          // JEFE / TECNICO / SISTEMAS
                claims.get("names", String.class) + " " + claims.get("lastNames", String.class));
    }

    private SecretKey getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}