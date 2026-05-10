package com.dayo.erp.financiero.cxp;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface CuentaPagarRepository extends JpaRepository<CuentaPagar, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM CuentaPagar c WHERE c.id = :id")
    Optional<CuentaPagar> findForUpdate(@Param("id") Long id);

    @Query("""
        SELECT c FROM CuentaPagar c
        WHERE (:proveedorId IS NULL OR c.proveedorId = :proveedorId)
          AND (:estado IS NULL OR c.estado = :estado)
        ORDER BY c.fechaVencimiento, c.id
        """)
    List<CuentaPagar> buscar(@Param("proveedorId") Long proveedorId,
                              @Param("estado") String estado);

    Optional<CuentaPagar> findByDocumentoTipoAndDocumentoId(String tipo, Long id);
}
