package com.dayo.erp.contabilidad.integracion;

import com.dayo.erp.configuracion.parametro.ParametroRepository;
import com.dayo.erp.contabilidad.asiento.AsientoCab;
import com.dayo.erp.contabilidad.asiento.AsientoCabRepository;
import com.dayo.erp.contabilidad.asiento.AsientoService;
import com.dayo.erp.contabilidad.asiento.AsientoService.LineaInterna;
import com.dayo.erp.contabilidad.cuenta.PlanCuenta;
import com.dayo.erp.contabilidad.cuenta.PlanCuentaService;
import com.dayo.erp.security.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Genera asientos contables automaticos para los eventos del ERP.
 *
 * Cada metodo recibe los datos del documento de origen y construye un asiento balanceado
 * usando las cuentas configuradas en CuentaDefault.
 *
 * Si contabilidad.generar_automatica = false, los metodos no hacen nada (modo offline).
 * Si contabilidad.fail_si_falta_cuenta = true, falla cuando no encuentra cuenta para un concepto.
 *
 * Patron de uso desde otros modulos (ejemplo en VentaService.emitir):
 *   contabilizacionService.contabilizarVenta(venta, esCredito);
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ContabilizacionService {

    private final AsientoService asientoService;
    private final AsientoCabRepository asientoRepo;
    private final PlanCuentaService planService;
    private final ParametroRepository paramRepo;

    public boolean automaticaActiva() {
        return paramRepo.findByClave("contabilidad.generar_automatica")
            .map(p -> "true".equalsIgnoreCase(p.getValor())).orElse(true);
    }

    public boolean failSiFaltaCuenta() {
        return paramRepo.findByClave("contabilidad.fail_si_falta_cuenta")
            .map(p -> "true".equalsIgnoreCase(p.getValor())).orElse(false);
    }

    private Optional<PlanCuenta> cuenta(String concepto) {
        return planService.obtenerCuentaDefault(concepto);
    }

    private Long requiereCuenta(String concepto) {
        return cuenta(concepto)
            .map(PlanCuenta::getId)
            .orElseThrow(() -> new BusinessException(
                "No hay cuenta default configurada para concepto: " + concepto));
    }

    private Long opcionalCuenta(String concepto) {
        return cuenta(concepto).map(PlanCuenta::getId).orElse(null);
    }

    /**
     * Asiento de venta (forma de pago CONTADO o CREDITO).
     *
     * Contado:
     *    Caja/Bancos        XX
     *      Ventas (subtotal sin IVA)        SUB
     *      IVA Ventas                       IVA
     *
     * Credito:
     *    Clientes           XX
     *      Ventas (subtotal sin IVA)        SUB
     *      IVA Ventas                       IVA
     *
     * Adicionalmente, si hay control de inventario:
     *    Costo de ventas    COSTO
     *      Inventario                       COSTO
     */
    @Transactional
    public AsientoCab contabilizarVenta(Long ventaId, String numeroVenta, LocalDate fecha,
                                          BigDecimal subtotal, BigDecimal iva, BigDecimal total,
                                          BigDecimal costoTotal, String formaPago, Long clienteId) {
        if (!automaticaActiva()) return null;
        // Si ya existe asiento para esta venta, retornar
        var existente = asientoRepo.findByDocumentoTipoAndDocumentoIdAndEstado("VENTA", ventaId, "CONTABILIZADO");
        if (existente.isPresent()) return existente.get();

        try {
            List<LineaInterna> lineas = new ArrayList<>();

            // Debe: caja o cliente segun forma de pago
            Long cuentaCargo = "CREDITO".equals(formaPago)
                ? requiereCuenta("CLIENTES")
                : requiereCuenta("CAJA");
            String entidadTipo = "CREDITO".equals(formaPago) ? "CLIENTE" : null;
            Long entidadId = "CREDITO".equals(formaPago) ? clienteId : null;
            lineas.add(new LineaInterna(cuentaCargo, total, BigDecimal.ZERO,
                "Venta " + numeroVenta, entidadTipo, entidadId));

            // Haber: ventas + IVA
            lineas.add(new LineaInterna(requiereCuenta("VENTAS"), BigDecimal.ZERO, subtotal,
                "Ventas " + numeroVenta, null, null));
            if (iva != null && iva.signum() > 0) {
                lineas.add(new LineaInterna(requiereCuenta("IVA_VENTAS"), BigDecimal.ZERO, iva,
                    "IVA ventas " + numeroVenta, null, null));
            }

            // Costo de ventas e inventario (si hay)
            if (costoTotal != null && costoTotal.signum() > 0) {
                Long costoCuenta = opcionalCuenta("COSTO_VENTAS");
                Long inventarioCuenta = opcionalCuenta("INVENTARIO");
                if (costoCuenta != null && inventarioCuenta != null) {
                    lineas.add(new LineaInterna(costoCuenta, costoTotal, BigDecimal.ZERO,
                        "Costo ventas " + numeroVenta, null, null));
                    lineas.add(new LineaInterna(inventarioCuenta, BigDecimal.ZERO, costoTotal,
                        "Salida inventario " + numeroVenta, null, null));
                }
            }

            return asientoService.registrar("VENTA", fecha,
                "Venta " + numeroVenta + " (" + formaPago + ")", numeroVenta,
                "VENTA", ventaId, numeroVenta, lineas);
        } catch (BusinessException e) {
            return manejarError(e, "venta " + numeroVenta);
        }
    }

    /**
     * Asiento de compra:
     *    Inventario              SUB
     *    IVA Compras             IVA
     *      Caja/Bancos/Proveedor          TOTAL
     */
    @Transactional
    public AsientoCab contabilizarCompra(Long compraId, String numeroCompra, LocalDate fecha,
                                            BigDecimal subtotal, BigDecimal iva, BigDecimal total,
                                            String formaPago, Long proveedorId) {
        if (!automaticaActiva()) return null;
        var existente = asientoRepo.findByDocumentoTipoAndDocumentoIdAndEstado("COMPRA", compraId, "CONTABILIZADO");
        if (existente.isPresent()) return existente.get();

        try {
            List<LineaInterna> lineas = new ArrayList<>();
            Long inventarioId = opcionalCuenta("INVENTARIO");
            // Si no hay cuenta inventario, usar gastos generales (fallback)
            if (inventarioId == null) inventarioId = requiereCuenta("INVENTARIO");

            lineas.add(new LineaInterna(inventarioId, subtotal, BigDecimal.ZERO,
                "Compra " + numeroCompra, null, null));
            if (iva != null && iva.signum() > 0) {
                lineas.add(new LineaInterna(requiereCuenta("IVA_COMPRAS"), iva, BigDecimal.ZERO,
                    "IVA compras " + numeroCompra, null, null));
            }

            Long cuentaCredito = "CREDITO".equals(formaPago)
                ? requiereCuenta("PROVEEDORES") : requiereCuenta("CAJA");
            String entidadTipo = "CREDITO".equals(formaPago) ? "PROVEEDOR" : null;
            Long entidadId = "CREDITO".equals(formaPago) ? proveedorId : null;
            lineas.add(new LineaInterna(cuentaCredito, BigDecimal.ZERO, total,
                "Pago compra " + numeroCompra, entidadTipo, entidadId));

            return asientoService.registrar("COMPRA", fecha,
                "Compra " + numeroCompra + " (" + formaPago + ")", numeroCompra,
                "COMPRA", compraId, numeroCompra, lineas);
        } catch (BusinessException e) {
            return manejarError(e, "compra " + numeroCompra);
        }
    }

    /**
     * Asiento de cobro a CxC:
     *    Caja/Bancos        MONTO
     *      Clientes (CxC)              MONTO
     */
    @Transactional
    public AsientoCab contabilizarCobro(Long cobroId, String numeroCobro, LocalDate fecha,
                                          BigDecimal monto, String formaPago, Long clienteId,
                                          String docNumeroOrigen) {
        if (!automaticaActiva()) return null;
        var existente = asientoRepo.findByDocumentoTipoAndDocumentoIdAndEstado("COBRO", cobroId, "CONTABILIZADO");
        if (existente.isPresent()) return existente.get();

        try {
            Long cuentaIngreso = "TRANSFERENCIA".equals(formaPago) || "CHEQUE".equals(formaPago)
                ? requiereCuenta("BANCOS") : requiereCuenta("CAJA");
            List<LineaInterna> lineas = List.of(
                new LineaInterna(cuentaIngreso, monto, BigDecimal.ZERO,
                    "Cobro " + numeroCobro + " - " + formaPago, null, null),
                new LineaInterna(requiereCuenta("CLIENTES"), BigDecimal.ZERO, monto,
                    "Cobro CxC " + (docNumeroOrigen != null ? docNumeroOrigen : ""),
                    "CLIENTE", clienteId)
            );
            return asientoService.registrar("COBRO", fecha,
                "Cobro " + numeroCobro + " (" + formaPago + ")",
                docNumeroOrigen, "COBRO", cobroId, numeroCobro, lineas);
        } catch (BusinessException e) {
            return manejarError(e, "cobro " + numeroCobro);
        }
    }

    /**
     * Asiento de pago a CxP:
     *    Proveedores        MONTO
     *      Caja/Bancos                MONTO
     */
    @Transactional
    public AsientoCab contabilizarPago(Long pagoId, String numeroPago, LocalDate fecha,
                                         BigDecimal monto, String formaPago, Long proveedorId,
                                         String docNumeroOrigen) {
        if (!automaticaActiva()) return null;
        var existente = asientoRepo.findByDocumentoTipoAndDocumentoIdAndEstado("PAGO", pagoId, "CONTABILIZADO");
        if (existente.isPresent()) return existente.get();

        try {
            Long cuentaSalida = "TRANSFERENCIA".equals(formaPago) || "CHEQUE".equals(formaPago)
                ? requiereCuenta("BANCOS") : requiereCuenta("CAJA");
            List<LineaInterna> lineas = List.of(
                new LineaInterna(requiereCuenta("PROVEEDORES"), monto, BigDecimal.ZERO,
                    "Pago CxP " + (docNumeroOrigen != null ? docNumeroOrigen : ""),
                    "PROVEEDOR", proveedorId),
                new LineaInterna(cuentaSalida, BigDecimal.ZERO, monto,
                    "Pago " + numeroPago + " - " + formaPago, null, null)
            );
            return asientoService.registrar("PAGO", fecha,
                "Pago " + numeroPago + " (" + formaPago + ")",
                docNumeroOrigen, "PAGO", pagoId, numeroPago, lineas);
        } catch (BusinessException e) {
            return manejarError(e, "pago " + numeroPago);
        }
    }

    /**
     * Asiento de transferencia bancaria:
     *    Banco destino      MONTO
     *      Banco origen               MONTO
     * Como ambos van a la misma cuenta (BANCOS), el efecto neto en saldo es cero,
     * pero queda el rastro contable.
     */
    @Transactional
    public AsientoCab contabilizarTransferencia(Long transfId, String codigo, LocalDate fecha,
                                                   BigDecimal monto, String descripcion) {
        if (!automaticaActiva()) return null;
        var existente = asientoRepo.findByDocumentoTipoAndDocumentoIdAndEstado(
            "TRANSFERENCIA", transfId, "CONTABILIZADO");
        if (existente.isPresent()) return existente.get();

        try {
            Long bancos = requiereCuenta("BANCOS");
            // Mismo cuenta debe y haber - no afecta saldo, pero deja rastro
            List<LineaInterna> lineas = List.of(
                new LineaInterna(bancos, monto, BigDecimal.ZERO,
                    "Transferencia recibida " + codigo, null, null),
                new LineaInterna(bancos, BigDecimal.ZERO, monto,
                    "Transferencia enviada " + codigo, null, null)
            );
            return asientoService.registrar("TRANSFERENCIA", fecha,
                "Transferencia " + codigo + ": " + descripcion, codigo,
                "TRANSFERENCIA", transfId, codigo, lineas);
        } catch (BusinessException e) {
            return manejarError(e, "transferencia " + codigo);
        }
    }

    /**
     * Asiento de nota de credito (devolucion en venta):
     *    Devoluciones en ventas    SUB
     *    IVA Ventas                IVA
     *      Clientes/Caja                  TOTAL
     *
     * Si devuelve a inventario:
     *    Inventario        COSTO
     *      Costo de ventas         COSTO
     */
    @Transactional
    public AsientoCab contabilizarNotaCredito(Long ncId, String numero, LocalDate fecha,
                                                 BigDecimal subtotal, BigDecimal iva, BigDecimal total,
                                                 BigDecimal costoTotal, Long clienteId,
                                                 boolean compensaCxC, boolean devuelveInventario) {
        if (!automaticaActiva()) return null;
        var existente = asientoRepo.findByDocumentoTipoAndDocumentoIdAndEstado(
            "NOTA_CREDITO", ncId, "CONTABILIZADO");
        if (existente.isPresent()) return existente.get();

        try {
            List<LineaInterna> lineas = new ArrayList<>();
            // Devoluciones (cuenta deudora dentro de ingresos)
            lineas.add(new LineaInterna(requiereCuenta("DEVOLUCIONES_VENTAS"), subtotal, BigDecimal.ZERO,
                "Devolucion NC " + numero, null, null));
            if (iva != null && iva.signum() > 0) {
                lineas.add(new LineaInterna(requiereCuenta("IVA_VENTAS"), iva, BigDecimal.ZERO,
                    "Reverso IVA NC " + numero, null, null));
            }
            // Contra: si compensa CxC, va a clientes; sino, a caja
            Long cuentaSalida = compensaCxC ? requiereCuenta("CLIENTES") : requiereCuenta("CAJA");
            String entidadTipo = compensaCxC ? "CLIENTE" : null;
            Long entidadId = compensaCxC ? clienteId : null;
            lineas.add(new LineaInterna(cuentaSalida, BigDecimal.ZERO, total,
                "Compensacion NC " + numero, entidadTipo, entidadId));

            // Reingreso a inventario (revertir costo)
            if (devuelveInventario && costoTotal != null && costoTotal.signum() > 0) {
                Long costoCuenta = opcionalCuenta("COSTO_VENTAS");
                Long inventarioCuenta = opcionalCuenta("INVENTARIO");
                if (costoCuenta != null && inventarioCuenta != null) {
                    lineas.add(new LineaInterna(inventarioCuenta, costoTotal, BigDecimal.ZERO,
                        "Reingreso inventario NC " + numero, null, null));
                    lineas.add(new LineaInterna(costoCuenta, BigDecimal.ZERO, costoTotal,
                        "Reverso costo NC " + numero, null, null));
                }
            }

            return asientoService.registrar("NOTA_CREDITO", fecha,
                "Nota credito " + numero, numero,
                "NOTA_CREDITO", ncId, numero, lineas);
        } catch (BusinessException e) {
            return manejarError(e, "nota credito " + numero);
        }
    }

    /**
     * Anula el asiento contable asociado a un documento (si existe).
     * Genera asiento de reversa con el motivo dado.
     */
    @Transactional
    public AsientoCab anularAsientoDocumento(String docTipo, Long docId, String motivo) {
        if (!automaticaActiva()) return null;
        var asiento = asientoRepo.findByDocumentoTipoAndDocumentoIdAndEstado(
            docTipo, docId, "CONTABILIZADO");
        if (asiento.isEmpty()) return null;
        try {
            var req = new com.dayo.erp.contabilidad.asiento.dto.AsientoDtos.AnularRequest(
                motivo != null && motivo.length() >= 5 ? motivo : "Anulacion documento " + docTipo);
            var detalle = asientoService.anular(asiento.get().getId(), req);
            return asientoRepo.findById(detalle.id()).orElse(null);
        } catch (BusinessException e) {
            return manejarError(e, "anular asiento " + docTipo + " " + docId);
        }
    }

    /**
     * Maneja errores de contabilizacion segun el parametro de configuracion.
     * Si fail_si_falta_cuenta=true: relanza la excepcion (rompe la transaccion).
     * Si false: registra warning pero continua.
     */
    private AsientoCab manejarError(BusinessException e, String contexto) {
        if (failSiFaltaCuenta()) {
            throw e;
        }
        log.warn("No se pudo generar asiento contable para {}: {}", contexto, e.getMessage());
        return null;
    }
}
