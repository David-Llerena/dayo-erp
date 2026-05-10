package com.dayo.erp.ventas.cotizacion;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface CotizacionCabRepository extends JpaRepository<CotizacionCab, Long> {
    @Query("""
        SELECT c FROM CotizacionCab c
        WHERE (:clienteId IS NULL OR c.clienteId = :clienteId)
          AND (:estado IS NULL OR c.estado = :estado)
        ORDER BY c.fecha DESC, c.id DESC
        """)
    Page<CotizacionCab> buscar(@Param("clienteId") Long clienteId,
                                 @Param("estado") String estado, Pageable pageable);
    long count();
}
