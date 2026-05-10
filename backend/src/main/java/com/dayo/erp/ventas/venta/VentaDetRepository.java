package com.dayo.erp.ventas.venta;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface VentaDetRepository extends JpaRepository<VentaDet, Long> {
    List<VentaDet> findByVentaId(Long ventaId);
    void deleteByVentaId(Long ventaId);
}
