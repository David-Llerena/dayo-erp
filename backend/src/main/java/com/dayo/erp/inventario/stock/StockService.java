package com.dayo.erp.inventario.stock;

import com.dayo.erp.configuracion.bodega.BodegaRepository;
import com.dayo.erp.inventario.stock.dto.StockDtos;
import com.dayo.erp.maestros.producto.Producto;
import com.dayo.erp.maestros.producto.ProductoRepository;
import com.dayo.erp.security.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StockService {

    private final StockRepository stockRepo;
    private final ProductoRepository productoRepo;
    private final BodegaRepository bodegaRepo;

    @Transactional(readOnly = true)
    public List<StockDtos.StockDetalle> stockPorProducto(Long productoId) {
        Producto p = productoRepo.findById(productoId)
            .orElseThrow(() -> BusinessException.notFound("Producto no encontrado"));
        return stockRepo.findByProductoId(productoId).stream()
            .map(s -> {
                String bNombre = bodegaRepo.findById(s.getBodegaId()).map(b -> b.getNombre()).orElse("?");
                return StockDtos.StockDetalle.from(s, p.getCodigo(), p.getNombre(), bNombre,
                    p.getStockMinimo(), p.getStockMaximo());
            }).toList();
    }

    @Transactional(readOnly = true)
    public List<StockDtos.StockDetalle> stockPorBodega(Long bodegaId, boolean soloConStock) {
        var bodega = bodegaRepo.findById(bodegaId)
            .orElseThrow(() -> BusinessException.notFound("Bodega no encontrada"));
        return stockRepo.findByBodegaId(bodegaId).stream()
            .filter(s -> !soloConStock || s.getCantidad().signum() > 0)
            .map(s -> {
                Producto p = productoRepo.findById(s.getProductoId()).orElse(null);
                if (p == null) return null;
                return StockDtos.StockDetalle.from(s, p.getCodigo(), p.getNombre(), bodega.getNombre(),
                    p.getStockMinimo(), p.getStockMaximo());
            }).filter(s -> s != null).toList();
    }

    @Transactional(readOnly = true)
    public List<StockDtos.StockDetalle> stockBajoEnBodega(Long bodegaId) {
        var bodega = bodegaRepo.findById(bodegaId)
            .orElseThrow(() -> BusinessException.notFound("Bodega no encontrada"));
        return stockRepo.stockBajoEnBodega(bodegaId).stream()
            .map(s -> {
                Producto p = productoRepo.findById(s.getProductoId()).orElse(null);
                if (p == null) return null;
                return StockDtos.StockDetalle.from(s, p.getCodigo(), p.getNombre(), bodega.getNombre(),
                    p.getStockMinimo(), p.getStockMaximo());
            }).filter(s -> s != null).toList();
    }

    @Transactional(readOnly = true)
    public BigDecimal stockTotalProducto(Long productoId) {
        return stockRepo.findByProductoId(productoId).stream()
            .map(Stock::getCantidad)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
