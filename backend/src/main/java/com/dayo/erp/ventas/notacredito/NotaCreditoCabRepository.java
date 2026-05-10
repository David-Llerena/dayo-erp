package com.dayo.erp.ventas.notacredito;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface NotaCreditoCabRepository extends JpaRepository<NotaCreditoCab, Long> {
    List<NotaCreditoCab> findByVentaIdOrderByFechaDesc(Long ventaId);
    long count();
}
