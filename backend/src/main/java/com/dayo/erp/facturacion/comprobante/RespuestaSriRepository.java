package com.dayo.erp.facturacion.comprobante;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface RespuestaSriRepository extends JpaRepository<RespuestaSri, Long> {
    List<RespuestaSri> findByComprobanteIdOrderByFechaDesc(Long comprobanteId);
}
