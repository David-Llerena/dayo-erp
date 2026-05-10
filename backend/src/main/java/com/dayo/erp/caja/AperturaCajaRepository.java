package com.dayo.erp.caja;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface AperturaCajaRepository extends JpaRepository<AperturaCaja, Long> {
    Optional<AperturaCaja> findByUsuarioIdAndEstado(Long usuarioId, String estado);

    @Query("""
        SELECT a FROM AperturaCaja a
        WHERE (:cajaId IS NULL OR a.cajaId = :cajaId)
          AND (:estado IS NULL OR a.estado = :estado)
        ORDER BY a.fechaApertura DESC
        """)
    Page<AperturaCaja> buscar(@Param("cajaId") Long cajaId, @Param("estado") String estado, Pageable pageable);
}
