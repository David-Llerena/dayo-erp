package com.dayo.erp.contabilidad.asiento;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface AsientoDetRepository extends JpaRepository<AsientoDet, Long> {
    List<AsientoDet> findByAsientoIdOrderByOrden(Long asientoId);

    /**
     * Devuelve los movimientos contables de una cuenta en un periodo, para construir libro mayor.
     * Solo asientos CONTABILIZADOS.
     */
    @Query("""
        SELECT d FROM AsientoDet d
        JOIN AsientoCab c ON c.id = d.asientoId
        WHERE d.cuentaId = :cuentaId
          AND c.estado = 'CONTABILIZADO'
          AND (:desde IS NULL OR c.fecha >= :desde)
          AND (:hasta IS NULL OR c.fecha <= :hasta)
        ORDER BY c.fecha, c.id, d.orden
        """)
    List<AsientoDet> mayorPorCuenta(@Param("cuentaId") Long cuentaId,
                                       @Param("desde") LocalDate desde,
                                       @Param("hasta") LocalDate hasta);

    /**
     * Suma de saldos por cuenta para balance/comprobacion.
     */
    @Query("""
        SELECT d.cuentaId,
               COALESCE(SUM(d.debe), 0),
               COALESCE(SUM(d.haber), 0)
        FROM AsientoDet d
        JOIN AsientoCab c ON c.id = d.asientoId
        WHERE c.estado = 'CONTABILIZADO'
          AND (:desde IS NULL OR c.fecha >= :desde)
          AND (:hasta IS NULL OR c.fecha <= :hasta)
        GROUP BY d.cuentaId
        """)
    List<Object[]> sumasPorCuenta(@Param("desde") LocalDate desde, @Param("hasta") LocalDate hasta);

    /**
     * Saldo previo a una fecha (para arrastres).
     */
    @Query("""
        SELECT COALESCE(SUM(d.debe), 0), COALESCE(SUM(d.haber), 0)
        FROM AsientoDet d
        JOIN AsientoCab c ON c.id = d.asientoId
        WHERE c.estado = 'CONTABILIZADO'
          AND d.cuentaId = :cuentaId
          AND c.fecha < :fecha
        """)
    Object[] saldoPrevio(@Param("cuentaId") Long cuentaId, @Param("fecha") LocalDate fecha);
}
