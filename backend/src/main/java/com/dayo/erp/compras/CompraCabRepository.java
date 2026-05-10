package com.dayo.erp.compras;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface CompraCabRepository extends JpaRepository<CompraCab, Long> {

    @Query("""
        SELECT c FROM CompraCab c
        WHERE (:proveedorId IS NULL OR c.proveedorId = :proveedorId)
          AND (:estado IS NULL OR c.estado = :estado)
          AND (:bodegaId IS NULL OR c.bodegaId = :bodegaId)
        ORDER BY c.fechaEmision DESC, c.id DESC
        """)
    Page<CompraCab> buscar(@Param("proveedorId") Long proveedorId,
                            @Param("estado") String estado,
                            @Param("bodegaId") Long bodegaId,
                            Pageable pageable);

    long count();
}
