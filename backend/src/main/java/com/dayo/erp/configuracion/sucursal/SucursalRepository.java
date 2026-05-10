package com.dayo.erp.configuracion.sucursal;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface SucursalRepository extends JpaRepository<Sucursal, Long> {
    List<Sucursal> findByEmpresaId(Long empresaId);
    Optional<Sucursal> findByEmpresaIdAndCodigo(Long empresaId, String codigo);
    boolean existsByEmpresaIdAndCodigo(Long empresaId, String codigo);
    List<Sucursal> findByEmpresaIdAndEsMatrizTrue(Long empresaId);
}
