package com.dayo.erp.configuracion.bodega;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface BodegaRepository extends JpaRepository<Bodega, Long> {
    List<Bodega> findBySucursalId(Long sucursalId);
    boolean existsBySucursalIdAndCodigo(Long sucursalId, String codigo);
    List<Bodega> findBySucursalIdAndEsPrincipalTrue(Long sucursalId);
}
