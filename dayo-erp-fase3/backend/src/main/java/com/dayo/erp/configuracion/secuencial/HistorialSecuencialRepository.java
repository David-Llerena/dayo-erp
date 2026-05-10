package com.dayo.erp.configuracion.secuencial;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface HistorialSecuencialRepository extends JpaRepository<HistorialSecuencial, Long> {
    List<HistorialSecuencial> findBySecuencialIdOrderByFechaDesc(Long secuencialId);
}
