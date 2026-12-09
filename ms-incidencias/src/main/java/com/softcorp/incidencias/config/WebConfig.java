package com.softcorp.incidencias.config;

import com.softcorp.incidencias.auditoria.AuditoriaInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final AuditoriaInterceptor auditoriaInterceptor;

    public WebConfig(AuditoriaInterceptor auditoriaInterceptor) {
        this.auditoriaInterceptor = auditoriaInterceptor;
    }

    // Intercepta /api/** (peticiones del frontend vía Gateway) y /internal/** (llamadas Feign entre
    // microservicios, que traen el JWT reenviado: así la auditoría registra al usuario real).
    // Se excluyen monitoreo (Actuator) y documentación (Swagger).
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(auditoriaInterceptor)
                .addPathPatterns("/api/**", "/internal/**")
                .excludePathPatterns("/actuator/**", "/docs/**",
                        "/swagger-ui/**", "/v3/api-docs/**");
    }
}
