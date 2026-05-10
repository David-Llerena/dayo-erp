package com.dayo.erp.inventario.movimiento.dto;

import com.dayo.erp.inventario.movimiento.MovimientoInventarioCab;
import com.dayo.erp.inventario.movimiento.MovimientoInventarioDet;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Builder;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public class MovimientoDtos {

    @Builder
    public record DetalleLinea(
        Long id, Long productoId, String productoCodigo, String productoNombre,
        BigDecimal cantidad, BigDecimal costoUnitario
    ) {
        public static DetalleLinea from(MovimientoInventarioDet d, String pCodigo, String pNombre) {
            return DetalleLinea.builder().id(d.getId()).productoId(d.getProductoId())
                .productoCodigo(pCodigo).productoNombre(pNombre)
                .cantidad(d.getCantidad()).costoUnitario(d.getCostoUnitario())
                .build();
        }
    }

    @Builder
    public record MovimientoDetalle(
        Long id, String numero, String tipo,
        Long bodegaOrigenId, String bodegaOrigenNombre,
        Long bodegaDestinoId, String bodegaDestinoNombre,
        String motivo, String observacion, String estado,
        OffsetDateTime fecha, OffsetDateTime fechaAplicado, String usuario,
        List<DetalleLinea> detalles
    ) {
        public static MovimientoDetalle from(MovimientoInventarioCab c,
                                               String origen, String destino, String usuario,
                                               List<DetalleLinea> detalles) {
            return MovimientoDetalle.builder()
                .id(c.getId()).numero(c.getNumero()).tipo(c.getTipo())
                .bodegaOrigenId(c.getBodegaOrigenId()).bodegaOrigenNombre(origen)
                .bodegaDestinoId(c.getBodegaDestinoId()).bodegaDestinoNombre(destino)
                .motivo(c.getMotivo()).observacion(c.getObservacion()).estado(c.getEstado())
                .fecha(c.getFecha()).fechaAplicado(c.getFechaAplicado()).usuario(usuario)
                .detalles(detalles)
                .build();
        }
    }

    public record CrearLineaRequest(
        @NotNull Long productoId,
        @NotNull @DecimalMin("0.0001") BigDecimal cantidad,
        @PositiveOrZero BigDecimal costoUnitario
    ) {}

    public record CrearAjusteRequest(
        @NotNull Long bodegaId,
        @NotBlank String tipo, // AJUSTE_POS o AJUSTE_NEG
        @NotBlank @Size(max = 50) String motivo,
        @Size(max = 500) String observacion,
        @Valid @NotEmpty List<CrearLineaRequest> detalles
    ) {}

    public record CrearTransferenciaRequest(
        @NotNull Long bodegaOrigenId,
        @NotNull Long bodegaDestinoId,
        @NotBlank @Size(max = 50) String motivo,
        @Size(max = 500) String observacion,
        @Valid @NotEmpty List<CrearLineaRequest> detalles
    ) {}

    private MovimientoDtos() {}
}
