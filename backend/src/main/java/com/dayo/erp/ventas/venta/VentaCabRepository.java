package com.dayo.erp.ventas.venta;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface VentaCabRepository extends JpaRepository<VentaCab, Long> {
    @Query("""
        SELECT v FROM VentaCab v
        WHERE (:clienteId IS NULL OR v.clienteId = :clienteId)
          AND (:estado IS NULL OR v.estado = :estado)
          AND (:aperturaCajaId IS NULL OR v.aperturaCajaId = :aperturaCajaId)
        ORDER BY v.fechaEmision DESC, v.id DESC
        """)
    Page<VentaCab> buscar(@Param("clienteId") Long clienteId,
                            @Param("estado") String estado,
                            @Param("aperturaCajaId") Long aperturaCajaId,
                            Pageable pageable);
    long count();
}
