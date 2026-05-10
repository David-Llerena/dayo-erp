package com.dayo.erp.maestros.vehiculo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ModeloVehiculoRepository extends JpaRepository<ModeloVehiculo, Long> {
    List<ModeloVehiculo> findByMarcaIdOrderByNombre(Long marcaId);
    boolean existsByMarcaIdAndNombre(Long marcaId, String nombre);
}
