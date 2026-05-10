package com.dayo.erp.contabilidad.cuenta;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface PlanCuentaRepository extends JpaRepository<PlanCuenta, Long> {
    List<PlanCuenta> findByActivoOrderByCodigo(Boolean activo);
    List<PlanCuenta> findByPadreIdOrderByCodigo(Long padreId);
    Optional<PlanCuenta> findByCodigo(String codigo);

    @Query("SELECT p FROM PlanCuenta p WHERE p.movimiento = true AND p.activo = true ORDER BY p.codigo")
    List<PlanCuenta> findCuentasMovimiento();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM PlanCuenta p WHERE p.id = :id")
    Optional<PlanCuenta> findForUpdate(@Param("id") Long id);
}
