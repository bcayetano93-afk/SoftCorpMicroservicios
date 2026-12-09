package com.softcorp.soporte.repository;

import com.softcorp.soporte.model.InformeTecnico;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

// Consultas sobre informe_tecnico (MariaDB). existsByIdIncidencia evita duplicar informes en HU08.
@Repository
public interface InformeTecnicoRepository extends JpaRepository<InformeTecnico, Long> {

    List<InformeTecnico> findAllByOrderByIdInformeDesc();

    Optional<InformeTecnico> findByIdIncidencia(Long idIncidencia);

    boolean existsByIdIncidencia(Long idIncidencia);

    // API INTERNA (HU12 en ms-incidencias): informes de un grupo de incidencias
    List<InformeTecnico> findByIdIncidenciaIn(List<Long> idsIncidencia);
}
