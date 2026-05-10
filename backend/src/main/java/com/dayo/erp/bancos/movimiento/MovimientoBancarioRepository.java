package com.dayo.erp.bancos.movimiento;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface MovimientoBancarioRepository extends JpaRepository<MovimientoBancario, Long> {

    @Query("""
        SELECT m FROM MovimientoBancario m
        WHERE m.cuentaBancariaId = :cuentaId
          AND (:tipo IS NULL OR m.tipo = :tipo)
          AND (:desde IS NULL OR m.fecha >= :desde)
          AND (:hasta IS NULL OR m.fecha <= :hasta)
          AND (:soloNoConciliados = false OR m.conciliado = false)
        ORDER BY m.fecha DESC, m.id DESC
        """)
    Page<MovimientoBancario> buscar(@Param("cuentaId") Long cuentaId,
                                       @Param("tipo") String tipo,
                                       @Param("desde") LocalDate desde,
                                       @Param("hasta") LocalDate hasta,
                                       @Param("soloNoConciliados") boolean soloNoConciliados,
                                       Pageable pageable);

    @Query("""
        SELECT m FROM MovimientoBancario m
        WHERE m.cuentaBancariaId = :cuentaId
          AND m.fecha BETWEEN :desde AND :hasta
          AND m.conciliado = false
        ORDER BY m.fecha
        """)
    List<MovimientoBancario> noConciliadosEnPeriodo(@Param("cuentaId") Long cuentaId,
                                                       @Param("desde") LocalDate desde,
                                                       @Param("hasta") LocalDate hasta);

    @Query("""
        SELECT COALESCE(SUM(m.monto), 0) FROM MovimientoBancario m
        WHERE m.cuentaBancariaId = :cuentaId AND m.fecha < :fecha
        """)
    BigDecimal sumaMovimientosAntesDe(@Param("cuentaId") Long cuentaId, @Param("fecha") LocalDate fecha);
}
