package com.dayo.erp.inventario.tomafisica;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface TomaFisicaDetRepository extends JpaRepository<TomaFisicaDet, Long> {
    List<TomaFisicaDet> findByTomaId(Long tomaId);
    Optional<TomaFisicaDet> findByTomaIdAndProductoId(Long tomaId, Long productoId);
    void deleteByTomaId(Long tomaId);
}
