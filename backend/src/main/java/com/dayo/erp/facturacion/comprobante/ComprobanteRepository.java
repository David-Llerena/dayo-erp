package com.dayo.erp.facturacion.comprobante;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface ComprobanteRepository extends JpaRepository<ComprobanteElectronico, Long> {
    Optional<ComprobanteElectronico> findByDocumentoTipoAndDocumentoId(String tipo, Long id);
    Optional<ComprobanteElectronico> findByClaveAcceso(String claveAcceso);

    @Query("""
        SELECT c FROM ComprobanteElectronico c
        WHERE (:estado IS NULL OR c.estado = :estado)
          AND (:tipo IS NULL OR c.tipoComprobante = :tipo)
          AND (:ambiente IS NULL OR c.ambiente = :ambiente)
        ORDER BY c.fechaCreacion DESC
        """)
    Page<ComprobanteElectronico> buscar(@Param("estado") String estado,
                                          @Param("tipo") String tipo,
                                          @Param("ambiente") String ambiente,
                                          Pageable pageable);
}
