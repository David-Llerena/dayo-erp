package com.dayo.erp.pagos.transaccion;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface TransaccionRepository extends JpaRepository<TransaccionPago, Long> {
    List<TransaccionPago> findByOrdenPagoIdOrderByFechaCreacionDesc(Long ordenPagoId);
    Optional<TransaccionPago> findByPaymentId(String paymentId);
    Optional<TransaccionPago> findByCodigo(String codigo);

    @Query("""
        SELECT t FROM TransaccionPago t
        WHERE t.estado = 'APROBADA' AND t.conciliada = false
        ORDER BY t.fechaAprobacion
        """)
    List<TransaccionPago> aprobadasNoConciliadas();
}
