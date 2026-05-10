package com.dayo.erp.ventas.venta;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface VentaPagoRepository extends JpaRepository<VentaPago, Long> {
    List<VentaPago> findByVentaId(Long ventaId);
    void deleteByVentaId(Long ventaId);
}
