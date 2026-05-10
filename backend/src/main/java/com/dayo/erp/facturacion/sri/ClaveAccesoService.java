package com.dayo.erp.facturacion.sri;

import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Genera la clave de acceso de 49 digitos segun el algoritmo del SRI Ecuador.
 *
 * Estructura de la clave de acceso (49 digitos):
 *   - 8: fecha de emision (ddMMyyyy)
 *   - 2: tipo de comprobante (01=factura, 04=NC, 05=ND, 06=GR, 07=retencion, 03=liquidacion)
 *   - 13: RUC del emisor
 *   - 1: ambiente (1=pruebas, 2=produccion)
 *   - 3: serie del establecimiento
 *   - 3: punto de emision
 *   - 9: secuencial (relleno con ceros)
 *   - 8: codigo numerico (aleatorio 12345678)
 *   - 1: tipo de emision (1=normal, 2=contingencia)
 *   - 1: digito verificador (modulo 11)
 *
 * Total: 8+2+13+1+3+3+9+8+1+1 = 49 digitos
 */
@Service
public class ClaveAccesoService {

    public static final String TIPO_FACTURA       = "01";
    public static final String TIPO_NOTA_CREDITO  = "04";
    public static final String TIPO_NOTA_DEBITO   = "05";
    public static final String TIPO_GUIA_REMISION = "06";
    public static final String TIPO_RETENCION     = "07";
    public static final String TIPO_LIQUIDACION   = "03";

    public String tipoCodigo(String tipoComprobante) {
        return switch (tipoComprobante) {
            case "FACTURA"        -> TIPO_FACTURA;
            case "NOTA_CREDITO"   -> TIPO_NOTA_CREDITO;
            case "NOTA_DEBITO"    -> TIPO_NOTA_DEBITO;
            case "GUIA_REMISION"  -> TIPO_GUIA_REMISION;
            case "RETENCION"      -> TIPO_RETENCION;
            case "LIQUIDACION"    -> TIPO_LIQUIDACION;
            default -> throw new IllegalArgumentException("Tipo de comprobante invalido: " + tipoComprobante);
        };
    }

    /**
     * Genera la clave de acceso completa de 49 digitos.
     * @param fecha fecha de emision
     * @param tipoComprobante uno de los tipos definidos
     * @param ruc RUC del emisor (13 digitos)
     * @param ambiente "1" = pruebas, "2" = produccion
     * @param serie establecimiento (3 digitos) + punto emision (3 digitos), e.g. "001001"
     * @param secuencial numero de comprobante (1-999999999)
     * @param codigoNumerico 8 digitos aleatorios (puede ser un numero de control interno)
     * @param tipoEmision "1" = normal, "2" = contingencia
     */
    public String generar(LocalDate fecha, String tipoComprobante, String ruc, String ambiente,
                            String serie, long secuencial, String codigoNumerico, String tipoEmision) {
        validar(ruc, "RUC", 13);
        validar(ambiente, "ambiente", 1);
        validar(serie, "serie (estab+pe)", 6);
        validar(codigoNumerico, "codigo numerico", 8);
        validar(tipoEmision, "tipo emision", 1);

        String fechaStr = fecha.format(DateTimeFormatter.ofPattern("ddMMyyyy"));
        String tipo = tipoCodigo(tipoComprobante);
        String secuencialStr = String.format("%09d", secuencial);

        String claveSinDV = fechaStr + tipo + ruc + ambiente + serie + secuencialStr + codigoNumerico + tipoEmision;
        if (claveSinDV.length() != 48) {
            throw new IllegalStateException("La clave sin DV debe tener 48 digitos, tiene: " + claveSinDV.length());
        }

        int dv = digitoVerificadorModulo11(claveSinDV);
        return claveSinDV + dv;
    }

    /**
     * Calcula el digito verificador modulo 11 segun el SRI.
     * Pondera de derecha a izquierda con [2,3,4,5,6,7] ciclico.
     */
    public int digitoVerificadorModulo11(String numero) {
        int[] pesos = {2, 3, 4, 5, 6, 7};
        int suma = 0, p = 0;
        for (int i = numero.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(numero.charAt(i)) * pesos[p];
            p = (p + 1) % pesos.length;
        }
        int residuo = suma % 11;
        int dv = 11 - residuo;
        if (dv == 11) dv = 0;
        if (dv == 10) dv = 1;
        return dv;
    }

    public String generarCodigoNumerico(long ventaId) {
        // 8 digitos pseudoaleatorios basados en el id del documento + timestamp
        long base = (ventaId * 31L + System.currentTimeMillis()) % 100_000_000L;
        return String.format("%08d", Math.abs(base));
    }

    private void validar(String valor, String campo, int longitud) {
        if (valor == null || valor.length() != longitud) {
            throw new IllegalArgumentException(
                String.format("El campo %s debe tener exactamente %d caracteres (recibido: %s)",
                    campo, longitud, valor));
        }
        if (!valor.matches("\\d+")) {
            throw new IllegalArgumentException("El campo " + campo + " debe ser numerico");
        }
    }
}
