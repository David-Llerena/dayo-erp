package com.dayo.erp.security.auditoria;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AuditoriaRepository extends JpaRepository<Auditoria, Long> {
    Page<Auditoria> findByUsuarioOrderByFechaDesc(String usuario, Pageable pageable);
    Page<Auditoria> findByEntidadOrderByFechaDesc(String entidad, Pageable pageable);
}
