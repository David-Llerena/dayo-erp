package com.dayo.erp.configuracion.puntoemision;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PuntoEmisionRepository extends JpaRepository<PuntoEmision, Long> {
    List<PuntoEmision> findByEstablecimientoId(Long establecimientoId);
    boolean existsByEstablecimientoIdAndCodigo(Long establecimientoId, String codigo);
}
