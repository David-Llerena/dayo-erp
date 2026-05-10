package com.dayo.erp.maestros.cliente;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long> {
    Optional<Cliente> findByPersonaId(Long personaId);

    @Query("""
        SELECT c FROM Cliente c, com.dayo.erp.maestros.persona.Persona p
        WHERE c.personaId = p.id
          AND (:q IS NULL OR LOWER(p.razonSocial) LIKE LOWER(CONCAT('%', :q, '%'))
                            OR p.identificacion LIKE CONCAT('%', :q, '%'))
        ORDER BY p.razonSocial
        """)
    Page<Cliente> buscar(@Param("q") String q, Pageable pageable);
}
