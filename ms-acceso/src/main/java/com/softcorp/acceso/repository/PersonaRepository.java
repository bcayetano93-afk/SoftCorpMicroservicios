package com.softcorp.acceso.repository;

import com.softcorp.acceso.model.Persona;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PersonaRepository extends JpaRepository<Persona, Long> {
    boolean existsByNumDocumento(String numDocumento);
}
