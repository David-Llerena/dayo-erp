package com.dayo.erp.ventas.cotizacion;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CotizacionDetRepository extends JpaRepository<CotizacionDet, Long> {
    List<CotizacionDet> findByCotizacionId(Long cotizacionId);
    void deleteByCotizacionId(Long cotizacionId);
}
