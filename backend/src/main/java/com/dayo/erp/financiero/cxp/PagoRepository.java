package com.dayo.erp.financiero.cxp;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PagoRepository extends JpaRepository<Pago, Long> {
    List<Pago> findByCuentaPagarIdOrderByFecha(Long cxpId);
}
