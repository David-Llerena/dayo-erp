package com.dayo.erp.bancos.conciliacion;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ExtractoLineaRepository extends JpaRepository<ExtractoLinea, Long> {
    List<ExtractoLinea> findByConciliacionIdOrderByFecha(Long conciliacionId);
    List<ExtractoLinea> findByConciliacionIdAndEstadoOrderByFecha(Long conciliacionId, String estado);
}
