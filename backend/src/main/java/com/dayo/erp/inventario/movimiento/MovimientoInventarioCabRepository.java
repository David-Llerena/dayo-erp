package com.dayo.erp.inventario.movimiento;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface MovimientoInventarioCabRepository extends JpaRepository<MovimientoInventarioCab, Long> {

    @Query("""
        SELECT m FROM MovimientoInventarioCab m
        WHERE (:tipo IS NULL OR m.tipo = :tipo)
          AND (:estado IS NULL OR m.estado = :estado)
          AND (:bodegaId IS NULL OR m.bodegaOrigenId = :bodegaId OR m.bodegaDestinoId = :bodegaId)
        ORDER BY m.fecha DESC, m.id DESC
        """)
    Page<MovimientoInventarioCab> buscar(@Param("tipo") String tipo,
                                          @Param("estado") String estado,
                                          @Param("bodegaId") Long bodegaId,
                                          Pageable pageable);

    @Query("SELECT COUNT(m) FROM MovimientoInventarioCab m WHERE m.tipo = :tipo")
    long contarPorTipo(@Param("tipo") String tipo);
}
