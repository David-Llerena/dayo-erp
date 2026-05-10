package com.dayo.erp.inventario.movimiento;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MovimientoInventarioDetRepository extends JpaRepository<MovimientoInventarioDet, Long> {
    List<MovimientoInventarioDet> findByMovimientoId(Long movimientoId);
    void deleteByMovimientoId(Long movimientoId);
}
