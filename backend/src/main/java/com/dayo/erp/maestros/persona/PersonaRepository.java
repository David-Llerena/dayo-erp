package com.dayo.erp.maestros.persona;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface PersonaRepository extends JpaRepository<Persona, Long> {
    Optional<Persona> findByTipoIdentificacionAndIdentificacion(String tipo, String identificacion);
    boolean existsByTipoIdentificacionAndIdentificacion(String tipo, String identificacion);
    Optional<Persona> findByIdentificacion(String identificacion);
}
