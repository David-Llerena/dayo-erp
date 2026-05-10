package com.dayo.erp.caja;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.util.List;

@Repository
public interface MovimientoCajaRepository extends JpaRepository<MovimientoCaja, Long> {

    List<MovimientoCaja> findByAperturaCajaIdOrderByFecha(Long aperturaId);

    @Query("""
        SELECT COALESCE(SUM(CASE WHEN m.tipo IN ('INGRESO','VENTA','COBRO') THEN m.monto ELSE -m.monto END), 0)
        FROM MovimientoCaja m
        WHERE m.aperturaCajaId = :aperturaId AND m.formaPago = 'EFECTIVO'
        """)
    BigDecimal saldoEfectivo(@Param("aperturaId") Long aperturaId);

    @Query("""
        SELECT COALESCE(SUM(m.monto), 0) FROM MovimientoCaja m
        WHERE m.aperturaCajaId = :aperturaId
          AND m.tipo IN ('INGRESO','VENTA','COBRO')
          AND m.formaPago = :formaPago
        """)
    BigDecimal totalPorForma(@Param("aperturaId") Long aperturaId, @Param("formaPago") String formaPago);
}
