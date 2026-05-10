package com.dayo.erp.configuracion.establecimiento;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface EstablecimientoRepository extends JpaRepository<Establecimiento, Long> {
    List<Establecimiento> findByEmpresaId(Long empresaId);
    boolean existsByEmpresaIdAndCodigo(Long empresaId, String codigo);
}
