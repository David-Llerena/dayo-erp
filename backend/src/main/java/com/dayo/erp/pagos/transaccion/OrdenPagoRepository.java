package com.dayo.erp.pagos.transaccion;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface OrdenPagoRepository extends JpaRepository<OrdenPago, Long> {
    Optional<OrdenPago> findByTokenPublico(String token);
    Optional<OrdenPago> findByCodigo(String codigo);
    Optional<OrdenPago> findByDocumentoTipoAndDocumentoIdAndEstado(String tipo, Long id, String estado);

    @Query("""
        SELECT o FROM OrdenPago o
        WHERE (:estado IS NULL OR o.estado = :estado)
          AND (:clienteId IS NULL OR o.clienteId = :clienteId)
          AND (:documentoTipo IS NULL OR o.documentoTipo = :documentoTipo)
        ORDER BY o.fechaCreacion DESC
        """)
    Page<OrdenPago> buscar(@Param("estado") String estado,
                             @Param("clienteId") Long clienteId,
                             @Param("documentoTipo") String documentoTipo,
                             Pageable pageable);
}
