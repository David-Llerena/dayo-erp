package com.dayo.erp.pagos.pasarela;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface PasarelaRepository extends JpaRepository<PasarelaPago, Long> {
    List<PasarelaPago> findByActivoOrderByNombre(Boolean activo);
    Optional<PasarelaPago> findByCodigo(String codigo);
}
