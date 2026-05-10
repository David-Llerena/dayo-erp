package com.dayo.erp.maestros.vendedor;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface VendedorRepository extends JpaRepository<Vendedor, Long> {
    Optional<Vendedor> findByCodigo(String codigo);
    boolean existsByCodigo(String codigo);
    Optional<Vendedor> findByPersonaId(Long personaId);
}
