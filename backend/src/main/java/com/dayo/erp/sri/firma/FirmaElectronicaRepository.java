package com.dayo.erp.sri.firma;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface FirmaElectronicaRepository extends JpaRepository<FirmaElectronica, Long> {
    List<FirmaElectronica> findByEmpresaIdAndActivoTrue(Long empresaId);
    Optional<FirmaElectronica> findFirstByEmpresaIdAndActivoTrueOrderByFechaCreacionDesc(Long empresaId);
}
