package com.dayo.erp.inventario.kardex;

import com.dayo.erp.configuracion.bodega.BodegaRepository;
import com.dayo.erp.inventario.kardex.dto.KardexDtos;
import com.dayo.erp.maestros.producto.Producto;
import com.dayo.erp.maestros.producto.ProductoRepository;
import com.dayo.erp.security.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.OffsetDateTime;

@Service
@RequiredArgsConstructor
public class KardexService {

    private final KardexRepository repo;
    private final ProductoRepository productoRepo;
    private final BodegaRepository bodegaRepo;

    @Transactional(readOnly = true)
    public Page<KardexDtos.KardexLinea> consultar(Long productoId, Long bodegaId,
                                                    OffsetDateTime desde, OffsetDateTime hasta,
                                                    int page, int size) {
        Producto p = productoRepo.findById(productoId)
            .orElseThrow(() -> BusinessException.notFound("Producto no encontrado"));
        return repo.consultar(productoId, bodegaId, desde, hasta,
                                PageRequest.of(page, Math.min(size, 200)))
            .map(k -> {
                String bNombre = bodegaRepo.findById(k.getBodegaId()).map(b -> b.getNombre()).orElse("?");
                return KardexDtos.KardexLinea.from(k, p.getCodigo(), p.getNombre(), bNombre);
            });
    }
}
