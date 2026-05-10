package com.dayo.erp.inventario.tomafisica;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TomaFisicaRepository extends JpaRepository<TomaFisica, Long> {
    List<TomaFisica> findByEstadoOrderByFechaInicioDesc(String estado);
    List<TomaFisica> findByBodegaIdAndEstado(Long bodegaId, String estado);
    long countByEstado(String estado);
}
