package com.softcorp.incidencias.repository;

import com.softcorp.incidencias.model.Incidencia;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface IncidenciaRepository extends JpaRepository<Incidencia, Long> {

    List<Incidencia> findAllByOrderByIdIncidenciaDesc();

    long countByIdTecnicoAndEstado(Long idTecnico, String estado);   // cupo del técnico (HU05)

    long countByEstado(String estado);

    long countByUbicacionEquipoAndEstado(String ubicacionEquipo, String estado);

    // HU06: bandeja "Mis tareas" del técnico con filtro opcional por estado
    @Query("""
            SELECT i FROM Incidencia i
            WHERE i.idTecnico = :idTecnico
              AND (:estado IS NULL OR i.estado = :estado)
            ORDER BY i.idIncidencia DESC
            """)
    List<Incidencia> findMisTareas(@Param("idTecnico") Long idTecnico,
                                   @Param("estado") String estado);

    // PC3 Chart (Radar): NULLIF + COALESCE agrupan áreas vacías como 'Sin área'.
    // MySQL no tiene COUNT(*) FILTER (de PostgreSQL): SUM(CASE ...) cuenta 1 por cada fila que cumple.
    @Query(value = """
            SELECT COALESCE(NULLIF(TRIM(area), ''), 'Sin área') AS area,
                   SUM(CASE WHEN estado = 'PENDIENTE' THEN 1 ELSE 0 END) AS pendientes,
                   SUM(CASE WHEN estado = 'SOLUCIONADO' THEN 1 ELSE 0 END) AS solucionadas
            FROM incidencia
            GROUP BY COALESCE(NULLIF(TRIM(area), ''), 'Sin área')
            ORDER BY area
            """, nativeQuery = true)
    List<Object[]> countPorAreaYEstado();

    // PC3 Chart (Line/Area): UNION + doble LEFT JOIN para no perder días que solo tuvieron registros o solo cierres
    @Query(value = """
                        SELECT DATE_FORMAT(d.fecha, '%Y-%m-%d') AS fecha,
                   COALESCE(r.registradas, 0) AS registradas,
                   COALESCE(s.solucionadas, 0) AS solucionadas
            FROM (
                SELECT DISTINCT DATE(fecha_registro) AS fecha FROM incidencia
                UNION
                SELECT DISTINCT DATE(fecha_solucion) AS fecha FROM incidencia WHERE fecha_solucion IS NOT NULL
            ) d
            LEFT JOIN (
                SELECT DATE(fecha_registro) AS fecha, COUNT(*) AS registradas
                FROM incidencia GROUP BY DATE(fecha_registro)
            ) r ON d.fecha = r.fecha
            LEFT JOIN (
                SELECT DATE(fecha_solucion) AS fecha, COUNT(*) AS solucionadas
                FROM incidencia WHERE fecha_solucion IS NOT NULL GROUP BY DATE(fecha_solucion)
            ) s ON d.fecha = s.fecha
            ORDER BY d.fecha ASC
            """, nativeQuery = true)
    List<Object[]> evolucionDiaria();

    // PC3 Chart (Heatmap): conteos por técnico en ESTA BD. Los nombres y límites los da ms-acceso (Feign).
    // Cada fila: [id_tecnico, pendientes, solucionadas]
    @Query(value = """
            SELECT id_tecnico,
                   SUM(CASE WHEN estado = 'PENDIENTE' THEN 1 ELSE 0 END) AS pendientes,
                   SUM(CASE WHEN estado = 'SOLUCIONADO' THEN 1 ELSE 0 END) AS solucionadas
            FROM incidencia
            WHERE id_tecnico IS NOT NULL
            GROUP BY id_tecnico
            """, nativeQuery = true)
    List<Object[]> contarPorTecnico();


    // HU10: incidencias PENDIENTES trasladadas al área de soporte o cuyo id está en la lista de
    // "esperan repuesto" (esa lista la da ms-soporte). :idTecnico IS NULL → sin filtro de técnico.
    @Query("""
            SELECT i FROM Incidencia i
            WHERE i.estado = 'PENDIENTE'
              AND (:idTecnico IS NULL OR i.idTecnico = :idTecnico)
              AND (i.ubicacionEquipo = 'AREA_SOPORTE' OR i.idIncidencia IN :idsConRepuesto)
            ORDER BY i.fechaRegistro ASC
            """)
    List<Incidencia> findEquiposComplicados(@Param("idTecnico") Long idTecnico,
                                            @Param("idsConRepuesto") List<Long> idsConRepuesto);


    // HU11: solucionadas por día y por técnico (id). El nombre lo pone el service con datos de ms-acceso.
    // Cada fila: [día, id_tecnico, cantidad]
    @Query(value = """
            SELECT DATE(fecha_solucion) AS dia,
                   id_tecnico,
                   COUNT(*) AS cantidad
            FROM incidencia
            WHERE estado = 'SOLUCIONADO'
              AND DATE(fecha_solucion) BETWEEN :desde AND :hasta
            GROUP BY DATE(fecha_solucion), id_tecnico
            ORDER BY dia, id_tecnico
            """, nativeQuery = true)
    List<Object[]> countSolucionadasPorDiaYTecnico(@Param("desde") LocalDate desde,
                                                   @Param("hasta") LocalDate hasta);


    // HU12: todas las incidencias de un equipo, la más reciente primero
    // (método derivado: Spring arma el SQL por el nombre; IgnoreCase = sin distinguir mayúsculas)
    List<Incidencia> findByCodigoEquipoIgnoreCaseOrderByFechaRegistroDesc(String codigoEquipo);


}
