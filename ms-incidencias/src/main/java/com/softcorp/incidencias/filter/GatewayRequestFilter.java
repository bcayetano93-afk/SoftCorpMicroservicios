package com.softcorp.incidencias.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;

import java.io.IOException;

// Rechaza las peticiones que NO pasaron por el Gateway (o por un ms vía Feign)
@Component
public class GatewayRequestFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;
        String path = req.getRequestURI();

        // Solo se protegen la API y los endpoints internos (Actuator y Swagger quedan libres)
        if (path.startsWith("/api/") || path.startsWith("/internal/")) {
            if (!"true".equals(req.getHeader("X-Gateway-Request"))) {
                res.sendError(HttpServletResponse.SC_FORBIDDEN,
                        "Acceso directo no permitido: use el API Gateway");
                return;
            }
        }
        chain.doFilter(request, response);
    }
}