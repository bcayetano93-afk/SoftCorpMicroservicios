package com.softcorp.soporte.controller;

import com.softcorp.soporte.dto.InformeTecnicoRequest;
import com.softcorp.soporte.dto.InformeTecnicoResponse;
import com.softcorp.soporte.security.UsuarioToken;
import com.softcorp.soporte.service.InformeTecnicoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/informes-tecnicos")
@RequiredArgsConstructor
public class InformeTecnicoController {

    private final InformeTecnicoService informeService;

    // Lista informes técnicos registrados
    @GetMapping
    public ResponseEntity<List<InformeTecnicoResponse>> listar() {
        return ResponseEntity.ok(informeService.listar());
    }

    // Consulta el informe técnico de una incidencia específica
    @GetMapping("/incidencia/{idIncidencia}")
    public ResponseEntity<InformeTecnicoResponse> obtenerPorIncidencia(@PathVariable Long idIncidencia) {
        return ResponseEntity.ok(informeService.obtenerPorIncidencia(idIncidencia));
    }

    // HU08: registra informe técnico (solo TECNICO) y cierra la incidencia asociada
    @PostMapping
    public ResponseEntity<InformeTecnicoResponse> registrar(
            @Valid @RequestBody InformeTecnicoRequest request,
            @AuthenticationPrincipal UsuarioToken tecnico) {
        return ResponseEntity.ok(informeService.registrar(request, tecnico));
    }
}
