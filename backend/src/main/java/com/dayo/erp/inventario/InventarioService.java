package com.dayo.erp.inventario;

import com.dayo.erp.common.SecurityUtils;
import com.dayo.erp.inventario.kardex.Kardex;
import com.dayo.erp.inventario.kardex.KardexRepository;
import com.dayo.erp.inventario.stock.Stock;
import com.dayo.erp.inventario.stock.StockRepository;
import com.dayo.erp.maestros.producto.Producto;
import com.dayo.erp.maestros.producto.ProductoRepository;
import com.dayo.erp.security.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;

/**
 * Servicio nucleo de inventario. Toda modificacion de stock pasa por aqui:
 * - Lock pesimista sobre la fila de stock
 * - Calculo de costo promedio ponderado en ingresos
 * - Generacion automatica de kardex inmutable
 * - Validacion de stock disponible
 */
@Service
@RequiredArgsConstructor
public class InventarioService {

    private final StockRepository stockRepo;
    private final KardexRepository kardexRepo;
    private final ProductoRepository productoRepo;

    public enum TipoMovimiento {
        INGRESO, EGRESO, TRANSFERENCIA_OUT, TRANSFERENCIA_IN,
        AJUSTE_POS, AJUSTE_NEG, TOMA_FISICA
    }

    /**
     * Aplica un movimiento de inventario y genera kardex.
     * @param permitirNegativo solo true si el usuario tiene permiso STOCK_NEGATIVO_PERMITIR
     */
    @Transactional
    public Kardex aplicarMovimiento(
        Long productoId, Long bodegaId, TipoMovimiento tipo,
        BigDecimal cantidad, BigDecimal costoUnitario,
        String documentoTipo, Long documentoId, String documentoNumero,
        String observacion, boolean permitirNegativo
    ) {
        if (cantidad == null || cantidad.signum() <= 0) {
            throw new BusinessException("La cantidad debe ser positiva");
        }
        if (costoUnitario == null) costoUnitario = BigDecimal.ZERO;

        Producto producto = productoRepo.findById(productoId)
            .orElseThrow(() -> BusinessException.notFound("Producto no encontrado"));

        if (!Boolean.TRUE.equals(producto.getControlaStock())) {
            // Producto que no controla stock (servicio): no genera kardex
            return null;
        }

        // Lock pesimista: si hay otra transaccion modificando esta fila, esperamos.
        // Si no existe la fila, la creamos.
        Stock stock = stockRepo.findForUpdate(productoId, bodegaId)
            .orElseGet(() -> Stock.builder()
                .productoId(productoId).bodegaId(bodegaId)
                .cantidad(BigDecimal.ZERO).costoPromedio(producto.getCostoPromedio() == null ? BigDecimal.ZERO : producto.getCostoPromedio())
                .build());

        BigDecimal saldoAnterior = stock.getCantidad();
        BigDecimal saldoNuevo;
        BigDecimal nuevoCostoPromedio = stock.getCostoPromedio();
        BigDecimal costoMovimiento;

        boolean esIngreso = tipo == TipoMovimiento.INGRESO
                         || tipo == TipoMovimiento.TRANSFERENCIA_IN
                         || tipo == TipoMovimiento.AJUSTE_POS;

        if (esIngreso) {
            saldoNuevo = saldoAnterior.add(cantidad);
            costoMovimiento = costoUnitario;

            // Costo promedio ponderado (solo si el costo unitario es > 0)
            if (costoUnitario.signum() > 0 && saldoNuevo.signum() > 0) {
                BigDecimal valorAnterior = saldoAnterior.multiply(stock.getCostoPromedio());
                BigDecimal valorIngreso = cantidad.multiply(costoUnitario);
                nuevoCostoPromedio = valorAnterior.add(valorIngreso)
                    .divide(saldoNuevo, 4, RoundingMode.HALF_UP);
            }
        } else {
            saldoNuevo = saldoAnterior.subtract(cantidad);
            // En egresos el costo del movimiento es el costo promedio actual
            costoMovimiento = stock.getCostoPromedio();

            if (saldoNuevo.signum() < 0 && !permitirNegativo) {
                throw new BusinessException(String.format(
                    "Stock insuficiente para %s. Disponible: %s, requerido: %s",
                    producto.getCodigo(), saldoAnterior, cantidad));
            }
            // En egresos no cambia el costo promedio
        }

        OffsetDateTime ahora = OffsetDateTime.now();
        stock.setCantidad(saldoNuevo);
        stock.setCostoPromedio(nuevoCostoPromedio);
        stock.setFechaUltimoMovimiento(ahora);
        stockRepo.save(stock);

        // Sincronizar costo en producto si fue ingreso con costo
        if (esIngreso && costoUnitario.signum() > 0) {
            producto.setCostoPromedio(nuevoCostoPromedio);
            producto.setCostoUltimaCompra(costoUnitario);
            productoRepo.save(producto);
        }

        // Kardex inmutable
        Kardex k = Kardex.builder()
            .productoId(productoId).bodegaId(bodegaId)
            .tipoMovimiento(tipo.name())
            .cantidad(esIngreso ? cantidad : cantidad.negate())
            .saldoAnterior(saldoAnterior).saldoNuevo(saldoNuevo)
            .costoUnitario(costoMovimiento)
            .documentoTipo(documentoTipo).documentoId(documentoId)
            .documentoNumero(documentoNumero)
            .observacion(observacion)
            .fecha(ahora)
            .usuario(SecurityUtils.getUsernameActual())
            .build();
        return kardexRepo.save(k);
    }
}
