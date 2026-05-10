package com.dayo.erp.maestros.producto;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CompatibilidadVehicularRepository extends JpaRepository<CompatibilidadVehicular, Long> {
    List<CompatibilidadVehicular> findByProductoId(Long productoId);
    List<CompatibilidadVehicular> findByModeloId(Long modeloId);
}
