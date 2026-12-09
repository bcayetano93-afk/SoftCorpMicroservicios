package com.softcorp.incidencias.exception;

import com.softcorp.incidencias.util.ErrorResponse;
import feign.FeignException;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
// Centraliza excepciones de controllers y filtros (vía HandlerExceptionResolver) en JSON uniforme
@RestControllerAdvice
public class GlobalExceptionHandler {

    // Credenciales inválidas en login → 401
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> handleAuthentication(AuthenticationException ex) {
        return build(HttpStatus.UNAUTHORIZED, ex.getMessage(), null, null);
    }

    // Token JWT vencido → 401
    @ExceptionHandler(ExpiredJwtException.class)
    public ResponseEntity<ErrorResponse> handleExpiredJwt(ExpiredJwtException ex) {
        return build(HttpStatus.UNAUTHORIZED, "El token JWT ha expirado", null, null);
    }

    // Token alterado, malformado o firma inválida → 401
    @ExceptionHandler(JwtException.class)
    public ResponseEntity<ErrorResponse> handleJwt(JwtException ex) {
        return build(HttpStatus.UNAUTHORIZED, "Token JWT inválido: " + ex.getMessage(), null, null);
    }

    // Traduce errores FK / UNIQUE de PostgreSQL usando la causa raíz JDBC → 400
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrity(DataIntegrityViolationException ex) {
        String detail = ex.getMostSpecificCause() != null ? ex.getMostSpecificCause().getMessage() : ex.getMessage();
        String message = "No se puede completar la operación por una restricción de integridad en la base de datos.";
        if (detail != null && detail.contains("violates foreign key constraint")) {
            message = "No se puede eliminar ni modificar el registro porque está siendo referenciado en otras tablas.";
        } else if (detail != null && detail.contains("violates unique constraint")) {
            message = "Ya existe un registro con el mismo valor único en el sistema.";
        }
        return build(HttpStatus.BAD_REQUEST, message, detail, null);
    }

    // Recurso no encontrado (ej. historial de equipo inexistente en HU12) → 404
    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<ErrorResponse> handleNoSuchElement(NoSuchElementException ex) {
        String msg = ex.getMessage() != null && !ex.getMessage().isBlank()
                ? ex.getMessage() : "El recurso solicitado no fue encontrado.";
        return build(HttpStatus.NOT_FOUND, msg, null, null);
    }

    // Errores de reglas de negocio lanzados desde los servicios → 400
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(IllegalArgumentException ex) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage(), null, null);
    }

    // Errores de @Valid en DTOs: conserva el orden de campos con LinkedHashMap → 400
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(e -> fieldErrors.putIfAbsent(e.getField(), e.getDefaultMessage()));

        String mensaje = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getDefaultMessage())
                .findFirst()
                .orElse("Datos inválidos");
        return build(HttpStatus.BAD_REQUEST, mensaje, null, fieldErrors);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleBadJson(HttpMessageNotReadableException ex) {
        return build(HttpStatus.BAD_REQUEST, "El cuerpo de la petición no es un JSON válido", null, null);
    }

    // MICROSERVICIOS: error al llamar a otro ms con Feign.
    // - Si el otro ms respondió 4xx (ej. 400 "La incidencia ya se encuentra solucionada"), se reenvía
    //   el mismo código y su mensaje, para que el usuario vea la causa real.
    // - Si no respondió (caído, status -1) o falló con 5xx → 503 Service Unavailable.
    @ExceptionHandler(FeignException.class)
    public ResponseEntity<ErrorResponse> handleFeign(FeignException ex) {
        HttpStatus status = HttpStatus.resolve(ex.status());
        if (status != null && status.is4xxClientError()) {
            return build(status, mensajeRemoto(ex, "Error en la petición a otro microservicio"), null, null);
        }
        return build(HttpStatus.SERVICE_UNAVAILABLE,
                "Un servicio requerido no está disponible en este momento. Intente nuevamente.", ex.getMessage(), null);
    }

    // Extrae el campo "message" del JSON de error del otro microservicio (mismo formato ErrorResponse)
    private String mensajeRemoto(FeignException ex, String porDefecto) {
        Matcher m = Pattern.compile("\"message\"\\s*:\\s*\"([^\"]*)\"").matcher(ex.contentUTF8());
        return m.find() ? m.group(1) : porDefecto;
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneral(Exception ex) {
        String msg = ex.getMessage() != null ? ex.getMessage() : "Error interno del servidor";
        String detail = ex.getCause() != null ? ex.getCause().getMessage() : null;
        return build(HttpStatus.INTERNAL_SERVER_ERROR, msg, detail, null);
    }

    private ResponseEntity<ErrorResponse> build(HttpStatus status, String message,
                                                String detail, Map<String, String> errors) {
        return ResponseEntity.status(status).body(
                ErrorResponse.builder()
                        .status(status.value())
                        .error(status.getReasonPhrase())
                        .message(message)
                        .detail(detail)
                        .errors(errors)
                        .build()
        );
    }
    // Un parámetro de la URL con formato inválido (ej. fecha "30-11-2026" o un id con letras) → 400
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        return build(HttpStatus.BAD_REQUEST,
                "El parámetro '" + ex.getName() + "' tiene un formato inválido", null, null);
    }

}
