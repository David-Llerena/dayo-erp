package com.dayo.erp.compras;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CompraDetRepository extends JpaRepository<CompraDet, Long> {
    List<CompraDet> findByCompraId(Long compraId);
    void deleteByCompraId(Long compraId);
}
