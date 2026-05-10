package com.dayo.erp.contabilidad.asiento;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AsientoCabRepository extends JpaRepository<AsientoCab, Long> {

    @Query("""
        SELECT a FROM AsientoCab a
        WHERE (:tipo IS NULL OR a.tipo = :tipo)
          AND (:estado IS NULL OR a.estado = :estado)
          AND (:desde IS NULL OR a.fecha >= :desde)
          AND (:hasta IS NULL OR a.fecha <= :hasta)
          AND (:periodoId IS NULL OR a.periodoId = :periodoId)
        ORDER BY a.fecha DESC, a.id DESC
        """)
    Page<AsientoCab> buscar(@Param("tipo") String tipo,
                              @Param("estado") String estado,
                              @Param("desde") LocalDate desde,
                              @Param("hasta") LocalDate hasta,
                              @Param("periodoId") Long periodoId,
                              Pageable pageable);

    Optional<AsientoCab> findByDocumentoTipoAndDocumentoIdAndEstado(String tipo, Long id, String estado);
    List<AsientoCab> findByDocumentoTipoAndDocumentoId(String tipo, Long id);
}
