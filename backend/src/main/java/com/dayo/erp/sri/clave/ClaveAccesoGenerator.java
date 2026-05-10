package com.dayo.erp.sri.clave;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Generador de clave de acceso SRI segun Ficha Tecnica.
 *
 * Estructura (49 digitos):
 *   [01-08] Fecha de emision (ddMMyyyy)
 *   [09-10] Tipo de comprobante (01, 04, 05, 06, 07)
 *   [11-23] Numero RUC (13 digitos)
 *   [24]    Tipo de ambiente (1=Pruebas, 2=Produccion)
 *   [25-30] Serie (establecimiento + punto emision)
 *   [31-39] Numero secuencial (9 digitos)
 *   [40-47] Codigo numerico (8 digitos aleatorios)
 *   [48]    Tipo emision (1=Normal, 2=Contingencia)
 *   [49]    Digito verificador modulo 11
 */
@Component
@RequiredArgsConstructor
public class ClaveAccesoGenerator {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("ddMMyyyy");
    private static final SecureRandom RANDOM = new SecureRandom();

    public String generar(LocalDate fechaEmision, String tipoComprobante, String ruc,
                          String ambiente, String establecimiento, String puntoEmision,
                          long secuencial, String tipoEmision) {

        validarParametros(tipoComprobante, ruc, ambiente, establecimiento, puntoEmision, tipoEmision);

        StringBuilder sb = new StringBuilder(48);
        sb.append(fechaEmision.format(FORMATO_FECHA));      // 8
        sb.append(tipoComprobante);                          // 2
        sb.append(ruc);                                      // 13
        sb.append(ambiente);                                 // 1
        sb.append(establecimiento);                          // 3
        sb.append(puntoEmision);                             // 3
        sb.append(String.format("%09d", secuencial));        // 9
        sb.append(generarCodigoNumerico());                  // 8
        sb.append(tipoEmision);                              // 1
                                                             // Total: 48
        String base = sb.toString();
        int dv = calcularDigitoVerificadorModulo11(base);
        return base + dv;                                    // 49
    }

    /**
     * Algoritmo de digito verificador modulo 11 segun SRI.
     * Pesos: 2,3,4,5,6,7 (ciclico de derecha a izquierda)
     */
    public int calcularDigitoVerificadorModulo11(String numero) {
        int[] pesos = {2, 3, 4, 5, 6, 7};
        int suma = 0;
        int p = 0;

        for (int i = numero.length() - 1; i >= 0; i--) {
            int digito = Character.getNumericValue(numero.charAt(i));
            suma += digito * pesos[p];
            p = (p + 1) % pesos.length;
        }

        int residuo = suma % 11;
        int dv = 11 - residuo;
        if (dv == 11) return 0;
        if (dv == 10) return 1;
        return dv;
    }

    public boolean validarClaveAcceso(String clave) {
        if (clave == null || clave.length() != 49 || !clave.matches("\\d{49}")) return false;
        String base = clave.substring(0, 48);
        int dvEsperado = calcularDigitoVerificadorModulo11(base);
        int dvActual = Character.getNumericValue(clave.charAt(48));
        return dvEsperado == dvActual;
    }

    private String generarCodigoNumerico() {
        return String.format("%08d", RANDOM.nextInt(100_000_000));
    }

    private void validarParametros(String tipoComprobante, String ruc, String ambiente,
                                    String establecimiento, String puntoEmision, String tipoEmision) {
        if (tipoComprobante == null || !tipoComprobante.matches("\\d{2}"))
            throw new IllegalArgumentException("Tipo comprobante invalido: " + tipoComprobante);
        if (ruc == null || !ruc.matches("\\d{13}"))
            throw new IllegalArgumentException("RUC invalido: " + ruc);
        if (!"1".equals(ambiente) && !"2".equals(ambiente))
            throw new IllegalArgumentException("Ambiente invalido: " + ambiente);
        if (establecimiento == null || !establecimiento.matches("\\d{3}"))
            throw new IllegalArgumentException("Establecimiento invalido: " + establecimiento);
        if (puntoEmision == null || !puntoEmision.matches("\\d{3}"))
            throw new IllegalArgumentException("Punto de emision invalido: " + puntoEmision);
        if (!"1".equals(tipoEmision) && !"2".equals(tipoEmision))
            throw new IllegalArgumentException("Tipo emision invalido: " + tipoEmision);
    }
}
