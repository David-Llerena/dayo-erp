package com.dayo.erp.pagos.webhook;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface WebhookRepository extends JpaRepository<WebhookPago, Long> {
    @Query("""
        SELECT w FROM WebhookPago w
        WHERE (:estado IS NULL OR w.estadoProcesamiento = :estado)
          AND (:proveedor IS NULL OR w.proveedor = :proveedor)
        ORDER BY w.fechaRecepcion DESC
        """)
    Page<WebhookPago> buscar(@Param("estado") String estado,
                               @Param("proveedor") String proveedor,
                               Pageable pageable);
}
