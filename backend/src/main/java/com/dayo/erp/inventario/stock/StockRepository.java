package com.dayo.erp.inventario.stock;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface StockRepository extends JpaRepository<Stock, StockId> {

    /** Lock pesimista para movimientos concurrentes */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM Stock s WHERE s.productoId = :productoId AND s.bodegaId = :bodegaId")
    Optional<Stock> findForUpdate(@Param("productoId") Long productoId, @Param("bodegaId") Long bodegaId);

    @Query("SELECT s FROM Stock s WHERE s.productoId = :productoId")
    List<Stock> findByProductoId(@Param("productoId") Long productoId);

    @Query("SELECT s FROM Stock s WHERE s.bodegaId = :bodegaId")
    List<Stock> findByBodegaId(@Param("bodegaId") Long bodegaId);

    @Query("""
        SELECT s FROM Stock s
        WHERE s.bodegaId = :bodegaId
          AND s.cantidad <= COALESCE((SELECT p.stockMinimo FROM com.dayo.erp.maestros.producto.Producto p WHERE p.id = s.productoId), 0)
          AND COALESCE((SELECT p.stockMinimo FROM com.dayo.erp.maestros.producto.Producto p WHERE p.id = s.productoId), 0) > 0
        """)
    List<Stock> stockBajoEnBodega(@Param("bodegaId") Long bodegaId);
}
