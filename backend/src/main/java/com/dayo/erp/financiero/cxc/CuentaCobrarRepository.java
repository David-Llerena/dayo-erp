package com.dayo.erp.financiero.cxc;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface CuentaCobrarRepository extends JpaRepository<CuentaCobrar, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM CuentaCobrar c WHERE c.id = :id")
    Optional<CuentaCobrar> findForUpdate(@Param("id") Long id);

    @Query("""
        SELECT c FROM CuentaCobrar c
        WHERE (:clienteId IS NULL OR c.clienteId = :clienteId)
          AND (:estado IS NULL OR c.estado = :estado)
        ORDER BY c.fechaVencimiento, c.id
        """)
    List<CuentaCobrar> buscar(@Param("clienteId") Long clienteId, @Param("estado") String estado);

    Optional<CuentaCobrar> findByDocumentoTipoAndDocumentoId(String tipo, Long id);
}
