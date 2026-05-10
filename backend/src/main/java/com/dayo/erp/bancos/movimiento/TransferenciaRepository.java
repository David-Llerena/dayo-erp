package com.dayo.erp.bancos.movimiento;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TransferenciaRepository extends JpaRepository<TransferenciaBancaria, Long> {
    List<TransferenciaBancaria> findTop50ByOrderByFechaDescIdDesc();
}
