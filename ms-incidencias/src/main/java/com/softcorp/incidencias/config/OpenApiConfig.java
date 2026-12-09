package com.softcorp.incidencias.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

// Agrega el botón "Authorize" en Swagger para enviar el token JWT
// Swagger: http://localhost:8080/docs
@Configuration
@OpenAPIDefinition(
        info = @Info(title = "SoftCorp · ms-incidencias", version = "1.0",
                description = "Microservicio de incidencias: registro, asignación, reportes, historial y dashboard"),
        security = @SecurityRequirement(name = "bearerAuth")
)
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT"
)
public class OpenApiConfig {
}
