package com.dayo.erp.inventario.kardex;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.OffsetDateTime;

@Repository
public interface KardexRepository extends JpaRepository<Kardex, Long> {

    @Query("""
        SELECT k FROM Kardex k
        WHERE k.productoId = :productoId
          AND (:bodegaId IS NULL OR k.bodegaId = :bodegaId)
          AND (:desde IS NULL OR k.fecha >= :desde)
          AND (:hasta IS NULL OR k.fecha <= :hasta)
        ORDER BY k.fecha DESC, k.id DESC
        """)
    Page<Kardex> consultar(@Param("productoId") Long productoId,
                            @Param("bodegaId") Long bodegaId,
                            @Param("desde") OffsetDateTime desde,
                            @Param("hasta") OffsetDateTime hasta,
                            Pageable pageable);
}
