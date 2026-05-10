package com.dayo.erp.facturacion.firma;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface CertificadoRepository extends JpaRepository<CertificadoDigital, Long> {
    Optional<CertificadoDigital> findByEmpresaIdAndActivo(Long empresaId, Boolean activo);
    Optional<CertificadoDigital> findByEmpresaId(Long empresaId);
}
