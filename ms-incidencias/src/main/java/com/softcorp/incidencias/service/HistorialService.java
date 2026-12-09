package com.softcorp.incidencias.service;

import com.softcorp.incidencias.client.SoporteClient;
import com.softcorp.incidencias.dto.HistorialEquipoResponse;
import com.softcorp.incidencias.dto.HistorialIncidenciaDTO;
import com.softcorp.incidencias.dto.HistorialRepuestoDTO;
import com.softcorp.incidencias.dto.SoporteHistorialDTO;
import com.softcorp.incidencias.model.Incidencia;
import com.softcorp.incidencias.repository.IncidenciaRepository;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.NoSuchElementException;

// HU12: historial de un equipo para decidir si conviene reemplazarlo.
// Patrón Aggregator: incidencias (esta BD) + nombres (ms-acceso) + informes y repuestos (ms-soporte).
@Slf4j
@Service
@RequiredArgsConstructor
public class HistorialService {

    // A partir de cuántas fallas se sugiere comprar un equipo nuevo
    private static final int FALLAS_PARA_REEMPLAZO = 3;

    private final IncidenciaRepository incidenciaRepository;
    private final IncidenciaService incidenciaService;      // mapa de nombres (Feign a ms-acceso)
    private final SoporteClient soporteClient;              // informes y repuestos (Feign a ms-soporte)

    @Transactional(readOnly = true)
    public HistorialEquipoResponse historial(String codigoEquipo) {
        if (codigoEquipo == null || codigoEquipo.isBlank()) {
            throw new IllegalArgumentException("Debe indicar el código del equipo");
        }
        String codigo = codigoEquipo.trim().toUpperCase();

        // 1. Incidencias del equipo (esta BD)
        List<Incidencia> incidencias =
                incidenciaRepository.findByCodigoEquipoIgnoreCaseOrderByFechaRegistroDesc(codigo);
        if (incidencias.isEmpty()) {
            throw new NoSuchElementException("No hay incidencias registradas para el equipo " + codigo);
        }

        // 2. Informes y repuestos RECIBIDOS de esas incidencias (ms-soporte, una sola llamada)
        List<Long> ids = incidencias.stream().map(Incidencia::getIdIncidencia).toList();
        SoporteHistorialDTO soporte = datosDeSoporte(ids);
        Map<Long, SoporteHistorialDTO.Informe> informePorIncidencia = soporte.getInformes().stream()
                .collect(Collectors.toMap(SoporteHistorialDTO.Informe::getIdIncidencia, Function.identity(), (a, b) -> a));

        // 3. Detalle de cada incidencia con el nombre del técnico (ms-acceso) y su informe (ms-soporte)
        Map<Long, String> nombres = incidenciaService.nombresUsuarios();
        List<HistorialIncidenciaDTO> detalle = incidencias.stream()
                .map(i -> aDetalle(i, nombres, informePorIncidencia.get(i.getIdIncidencia())))
                .toList();
        List<HistorialRepuestoDTO> repuestos = soporte.getRepuestos().stream().map(this::aRepuesto).toList();

        // 4. Indicadores
        long solucionadas = incidencias.stream()
                .filter(i -> Incidencia.SOLUCIONADO.equals(i.getEstado())).count();

        return HistorialEquipoResponse.builder()
                .codigoEquipo(codigo)
                .totalFallas(incidencias.size())
                .pendientes(incidencias.size() - solucionadas)
                .solucionadas(solucionadas)
                .reemplazoSugerido(incidencias.size() >= FALLAS_PARA_REEMPLAZO)
                .incidencias(detalle)
                .repuestos(repuestos)
                .build();
    }

    // Si ms-soporte no responde, el historial se muestra igual pero sin soluciones ni repuestos
    private SoporteHistorialDTO datosDeSoporte(List<Long> idsIncidencias) {
        try {
            return soporteClient.historial(idsIncidencias);
        } catch (FeignException e) {
            log.warn("ms-soporte no disponible, historial sin informes ni repuestos: {}", e.getMessage());
            return new SoporteHistorialDTO();
        }
    }

    private HistorialIncidenciaDTO aDetalle(Incidencia i, Map<Long, String> nombres, SoporteHistorialDTO.Informe informe) {
        return HistorialIncidenciaDTO.builder()
                .codigo(String.format("INC-%04d", i.getIdIncidencia()))
                .fechaRegistro(i.getFechaRegistro())
                .problema(i.getProblema())
                .usuarioResponsable(i.getUsuarioResponsable())
                .area(i.getArea())
                .tecnico(i.getIdTecnico() != null ? nombres.get(i.getIdTecnico()) : null)
                .estado(i.getEstado())
                .fechaSolucion(i.getFechaSolucion())
                // Datos del informe técnico (null si la incidencia aún no se soluciona)
                .diagnostico(informe != null ? informe.getDiagnostico() : null)
                .solucionAplicada(informe != null ? informe.getSolucionAplicada() : null)
                .piezasCambiadas(informe != null ? informe.getPiezasCambiadas() : null)
                .build();
    }

    private HistorialRepuestoDTO aRepuesto(SoporteHistorialDTO.Repuesto r) {
        return HistorialRepuestoDTO.builder()
                .codigoIncidencia(String.format("INC-%04d", r.getIdIncidencia()))
                .codigoRepuesto(r.getCodigoRepuesto())
                .nombreRepuesto(r.getNombreRepuesto())
                .cantidad(r.getCantidad())
                .fechaSolicitud(r.getFechaSolicitud())
                .fechaRespuesta(r.getFechaRespuesta())
                .build();
    }
}
