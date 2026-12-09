package com.softcorp.soporte.repository;

import com.softcorp.soporte.model.SolicitudRepuesto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

// Consultas sobre solicitud_repuesto (MariaDB).
// MICROSERVICIOS: los métodos derivados usan los campos idTecnico / idIncidencia (antes navegaban
// las relaciones tecnico.id / incidencia.idIncidencia, que ya no existen).
@Repository
public interface SolicitudRepuestoRepository extends JpaRepository<SolicitudRepuesto, Long> {

    // Bandeja del técnico autenticado (su id viene del token)
    List<SolicitudRepuesto> findByIdTecnicoOrderByIdSolicitudDesc(Long idTecnico);

    // HU08: no se puede cerrar una incidencia con un repuesto aún SOLICITADO
    boolean existsByIdIncidenciaAndEstado(Long idIncidencia, String estado);

    long countByEstado(String estado);

    // Listado con filtros opcionales: si el parámetro es null no se filtra por él
    @Query("""
            SELECT s FROM SolicitudRepuesto s
            WHERE (:estado IS NULL OR s.estado = :estado)
              AND (:idIncidencia IS NULL OR s.idIncidencia = :idIncidencia)
            ORDER BY s.idSolicitud DESC
            """)
    List<SolicitudRepuesto> findByFilter(@Param("estado") String estado,
                                         @Param("idIncidencia") Long idIncidencia);

    // Conteo por estado (SOLICITADO, RECIBIDO, RECHAZADO) para el gráfico del dashboard
    @Query(value = """
            SELECT estado, COUNT(*) AS cantidad
            FROM solicitud_repuesto
            GROUP BY estado
            ORDER BY estado
            """, nativeQuery = true)
    List<Object[]> countPorEstado();

    // API INTERNA (HU10 en ms-incidencias): ids de incidencias que tienen un repuesto en cierto estado
    @Query("SELECT DISTINCT s.idIncidencia FROM SolicitudRepuesto s WHERE s.estado = :estado")
    List<Long> findIdsIncidenciaByEstado(@Param("estado") String estado);

    // API INTERNA (HU12 en ms-incidencias): repuestos de un grupo de incidencias en cierto estado
    List<SolicitudRepuesto> findByIdIncidenciaInAndEstadoOrderByFechaSolicitudDesc(List<Long> idsIncidencia,
                                                                                    String estado);
}
