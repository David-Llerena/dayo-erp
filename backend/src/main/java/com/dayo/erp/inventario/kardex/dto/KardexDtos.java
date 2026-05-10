package com.dayo.erp.inventario.kardex.dto;

import com.dayo.erp.inventario.kardex.Kardex;
import lombok.Builder;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

public class KardexDtos {

    @Builder
    public record KardexLinea(
        Long id, OffsetDateTime fecha, String tipoMovimiento,
        Long productoId, String productoCodigo, String productoNombre,
        Long bodegaId, String bodegaNombre,
        BigDecimal cantidad, BigDecimal saldoAnterior, BigDecimal saldoNuevo,
        BigDecimal costoUnitario, BigDecimal costoTotal,
        String documentoTipo, String documentoNumero,
        String observacion, String usuario
    ) {
        public static KardexLinea from(Kardex k, String pCodigo, String pNombre, String bNombre) {
            return KardexLinea.builder()
                .id(k.getId()).fecha(k.getFecha()).tipoMovimiento(k.getTipoMovimiento())
                .productoId(k.getProductoId()).productoCodigo(pCodigo).productoNombre(pNombre)
                .bodegaId(k.getBodegaId()).bodegaNombre(bNombre)
                .cantidad(k.getCantidad()).saldoAnterior(k.getSaldoAnterior()).saldoNuevo(k.getSaldoNuevo())
                .costoUnitario(k.getCostoUnitario()).costoTotal(k.getCostoTotal())
                .documentoTipo(k.getDocumentoTipo()).documentoNumero(k.getDocumentoNumero())
                .observacion(k.getObservacion()).usuario(k.getUsuario())
                .build();
        }
    }

    private KardexDtos() {}
}
