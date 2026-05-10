package com.dayo.erp.bancos.cuenta;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface BancoRepository extends JpaRepository<Banco, Long> {
    List<Banco> findByActivoOrderByNombre(Boolean activo);
    Optional<Banco> findByCodigo(String codigo);
}
