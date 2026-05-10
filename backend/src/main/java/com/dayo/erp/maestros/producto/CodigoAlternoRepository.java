package com.dayo.erp.maestros.producto;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CodigoAlternoRepository extends JpaRepository<CodigoAlterno, Long> {
    List<CodigoAlterno> findByProductoId(Long productoId);
    boolean existsByProductoIdAndTipoAndCodigo(Long productoId, String tipo, String codigo);
}
