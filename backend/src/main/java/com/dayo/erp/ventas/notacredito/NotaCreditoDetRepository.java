package com.dayo.erp.ventas.notacredito;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface NotaCreditoDetRepository extends JpaRepository<NotaCreditoDet, Long> {
    List<NotaCreditoDet> findByNotaCreditoId(Long notaCreditoId);
}
