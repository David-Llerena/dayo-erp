package com.dayo.erp.contabilidad.periodo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface PeriodoRepository extends JpaRepository<PeriodoContable, Long> {
    List<PeriodoContable> findByAnioOrderByMesAscNullsFirst(Integer anio);
    List<PeriodoContable> findAllByOrderByAnioDescMesDescNullsFirst();

    @Query("""
        SELECT p FROM PeriodoContable p
        WHERE :fecha BETWEEN p.fechaInicio AND p.fechaFin
          AND p.mes IS NOT NULL
        ORDER BY p.mes
        """)
    Optional<PeriodoContable> findMensualParaFecha(@Param("fecha") LocalDate fecha);
}
