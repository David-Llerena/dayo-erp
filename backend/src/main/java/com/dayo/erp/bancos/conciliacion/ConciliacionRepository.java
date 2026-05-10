package com.dayo.erp.bancos.conciliacion;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ConciliacionRepository extends JpaRepository<ConciliacionBancaria, Long> {
    @Query("""
        SELECT c FROM ConciliacionBancaria c
        WHERE (:cuentaId IS NULL OR c.cuentaBancariaId = :cuentaId)
          AND (:estado IS NULL OR c.estado = :estado)
        ORDER BY c.fechaCreacion DESC
        """)
    Page<ConciliacionBancaria> buscar(@Param("cuentaId") Long cuentaId,
                                         @Param("estado") String estado,
                                         Pageable pageable);

    List<ConciliacionBancaria> findByCuentaBancariaIdAndEstadoOrderByFechaInicioDesc(Long cuentaId, String estado);
}
