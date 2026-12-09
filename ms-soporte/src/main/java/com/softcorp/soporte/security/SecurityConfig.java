package com.softcorp.soporte.security;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthFilter;


    // Cadena de filtros STATELESS: valida JWT antes del filtro estándar y aplica permisos por rol
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)

            .authorizeHttpRequests(auth -> auth
                // Rutas públicas (ms-soporte no hace login: solo monitoreo, documentación y errores)
                .requestMatchers("/", "/actuator/**").permitAll()
                .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**", "/docs/**").permitAll()
                .requestMatchers("/error").permitAll()

                // HU07: solo el TÉCNICO solicita repuestos y ve su bandeja; JEFE o TÉCNICO cambian el estado
                .requestMatchers(HttpMethod.POST, "/api/v1/repuestos").hasRole("TECNICO")
                .requestMatchers(HttpMethod.GET, "/api/v1/repuestos/mis-solicitudes").hasRole("TECNICO")
                .requestMatchers(HttpMethod.PUT, "/api/v1/repuestos/*/estado").hasAnyRole("JEFE", "TECNICO")

                // HU08: solo el TÉCNICO registra el informe técnico
                .requestMatchers(HttpMethod.POST, "/api/v1/informes-tecnicos").hasRole("TECNICO")

                // HU09: el TÉCNICO crea y edita fallas; JEFE o TÉCNICO eliminan; cualquiera con token consulta
                .requestMatchers(HttpMethod.POST, "/api/v1/diccionario-fallas").hasRole("TECNICO")
                .requestMatchers(HttpMethod.PUT, "/api/v1/diccionario-fallas/**").hasRole("TECNICO")
                .requestMatchers(HttpMethod.DELETE, "/api/v1/diccionario-fallas/**").hasAnyRole("JEFE", "TECNICO")

                // /internal/** (lo llama ms-incidencias), los 2 charts y el resto: basta con un token válido
                .anyRequest().authenticated()
            )
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint((request, response, authException) -> {
                    response.setStatus(HttpStatus.UNAUTHORIZED.value());
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().write(
                            "{\"status\":401,\"error\":\"Unauthorized\",\"message\":\"Acceso no autorizado. Debe proporcionar un token válido.\"}");
                })
                .accessDeniedHandler((request, response, e) -> {
                    response.setStatus(HttpStatus.FORBIDDEN.value());
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().write(
                            "{\"status\":403,\"error\":\"Forbidden\",\"message\":\"No tienes permiso para realizar esta acción\"}");
                }))
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }}


