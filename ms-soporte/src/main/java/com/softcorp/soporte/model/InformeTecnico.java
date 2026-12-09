package com.softcorp.soporte.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "informe_tecnico")
public class InformeTecnico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_informe")
    private Long idInforme;

    // MICROSERVICIOS: id de la incidencia (ms-incidencias) y del técnico (ms-acceso), sin relación JPA.
    // unique = true mantiene la regla "un solo informe por incidencia" (HU08).
    @Column(name = "id_incidencia", nullable = false, unique = true)
    private Long idIncidencia;

    @Column(name = "id_tecnico", nullable = false)
    private Long idTecnico;

    @Column(nullable = false, length = 500)
    private String diagnostico;

    @Column(name = "solucion_aplicada", nullable = false, length = 500)
    private String solucionAplicada;

    @Column(name = "piezas_cambiadas", length = 300)
    private String piezasCambiadas;

    @Column(name = "lugar_solucion", nullable = false, length = 30)
    private String lugarSolucion;

    @Column(name = "fecha_informe", nullable = false, updatable = false)
    private LocalDateTime fechaInforme;
}
