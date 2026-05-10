package com.dayo.erp.contabilidad.cuenta;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface CuentaDefaultRepository extends JpaRepository<CuentaDefault, Long> {
    Optional<CuentaDefault> findByConcepto(String concepto);
}
