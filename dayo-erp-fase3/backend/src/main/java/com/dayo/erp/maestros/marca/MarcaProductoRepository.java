package com.dayo.erp.maestros.marca;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface MarcaProductoRepository extends JpaRepository<MarcaProducto, Long> {
    Optional<MarcaProducto> findByNombre(String nombre);
    boolean existsByNombre(String nombre);
}
