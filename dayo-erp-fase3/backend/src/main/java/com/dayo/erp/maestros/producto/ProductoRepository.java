package com.dayo.erp.maestros.producto;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {
    Optional<Producto> findByCodigo(String codigo);
    Optional<Producto> findByCodigoBarras(String codigoBarras);
    boolean existsByCodigo(String codigo);

    @Query("""
        SELECT p FROM Producto p
        WHERE (:q IS NULL OR LOWER(p.nombre) LIKE LOWER(CONCAT('%', :q, '%'))
                          OR p.codigo LIKE CONCAT('%', :q, '%')
                          OR p.codigoBarras LIKE CONCAT('%', :q, '%')
                          OR p.codigoFabricante LIKE CONCAT('%', :q, '%'))
          AND (:marcaId IS NULL OR p.marcaId = :marcaId)
          AND (:categoriaId IS NULL OR p.categoriaId = :categoriaId)
          AND (:soloActivos = false OR p.activo = true)
        ORDER BY p.nombre
        """)
    Page<Producto> buscar(@Param("q") String q,
                          @Param("marcaId") Long marcaId,
                          @Param("categoriaId") Long categoriaId,
                          @Param("soloActivos") boolean soloActivos,
                          Pageable pageable);
}
