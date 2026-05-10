package com.dayo.erp.configuracion.secuencial;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;

@Repository
public interface SecuencialRepository extends JpaRepository<Secuencial, Long> {
    List<Secuencial> findByEmpresaId(Long empresaId);

    Optional<Secuencial> findByEmpresaIdAndEstablecimientoAndPuntoEmisionAndTipoComprobanteAndAmbiente(
        Long empresaId, String establecimiento, String puntoEmision,
        String tipoComprobante, String ambiente
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Secuencial> findById(Long id);
}
