package com.dayo.erp.maestros.vehiculo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MarcaVehiculoRepository extends JpaRepository<MarcaVehiculo, Long> {
    boolean existsByNombre(String nombre);
}
