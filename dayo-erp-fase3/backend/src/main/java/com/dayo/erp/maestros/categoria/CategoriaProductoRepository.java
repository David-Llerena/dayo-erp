package com.dayo.erp.maestros.categoria;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CategoriaProductoRepository extends JpaRepository<CategoriaProducto, Long> {
    List<CategoriaProducto> findByPadreIdIsNull();
    List<CategoriaProducto> findByPadreId(Long padreId);
    boolean existsByNombreAndPadreId(String nombre, Long padreId);
}
