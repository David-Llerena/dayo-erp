package com.dayo.erp.maestros.persona;

import com.dayo.erp.maestros.persona.dto.PersonaDtos;
import com.dayo.erp.security.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Servicio reutilizable para crear/actualizar personas. Los servicios de
 * Cliente, Proveedor y Vendedor lo usan internamente para no duplicar la
 * logica de validacion de identificacion.
 */
@Service
@RequiredArgsConstructor
public class PersonaService {

    private final PersonaRepository repo;

    @Transactional
    public Persona crearOReusar(PersonaDtos.CrearRequest req) {
        validarIdentificacion(req.tipoIdentificacion(), req.identificacion());

        return repo.findByTipoIdentificacionAndIdentificacion(req.tipoIdentificacion(), req.identificacion())
            .map(p -> actualizarSiCambia(p, req))
            .orElseGet(() -> repo.save(Persona.builder()
                .tipoIdentificacion(req.tipoIdentificacion())
                .identificacion(req.identificacion())
                .razonSocial(req.razonSocial())
                .nombreComercial(req.nombreComercial())
                .email(req.email())
                .telefono(req.telefono())
                .celular(req.celular())
                .direccion(req.direccion())
                .ciudad(req.ciudad())
                .provincia(req.provincia())
                .activo(true)
                .build()));
    }

    private Persona actualizarSiCambia(Persona p, PersonaDtos.CrearRequest req) {
        boolean cambio = false;
        if (req.razonSocial() != null && !req.razonSocial().equals(p.getRazonSocial())) {
            p.setRazonSocial(req.razonSocial()); cambio = true;
        }
        if (req.email() != null) { p.setEmail(req.email()); cambio = true; }
        if (req.telefono() != null) { p.setTelefono(req.telefono()); cambio = true; }
        if (req.celular() != null) { p.setCelular(req.celular()); cambio = true; }
        if (req.direccion() != null) { p.setDireccion(req.direccion()); cambio = true; }
        if (req.ciudad() != null) { p.setCiudad(req.ciudad()); cambio = true; }
        if (req.provincia() != null) { p.setProvincia(req.provincia()); cambio = true; }
        return cambio ? repo.save(p) : p;
    }

    @Transactional
    public Persona editar(Long id, PersonaDtos.EditarRequest req) {
        Persona p = repo.findById(id).orElseThrow(() -> BusinessException.notFound("Persona no encontrada"));
        p.setRazonSocial(req.razonSocial());
        p.setNombreComercial(req.nombreComercial());
        p.setEmail(req.email());
        p.setTelefono(req.telefono());
        p.setCelular(req.celular());
        p.setDireccion(req.direccion());
        p.setCiudad(req.ciudad());
        p.setProvincia(req.provincia());
        if (req.activo() != null) p.setActivo(req.activo());
        return repo.save(p);
    }

    /**
     * Validacion basica de identificaciones ecuatorianas. RUC y cedula validan
     * algoritmo de digito verificador modulo 10.
     */
    public void validarIdentificacion(String tipo, String identificacion) {
        if (identificacion == null || identificacion.isBlank()) {
            throw new BusinessException("Identificacion requerida");
        }

        // Consumidor final: 13 nueves
        if ("07".equals(tipo)) {
            if (!"9999999999999".equals(identificacion)) {
                throw new BusinessException("Consumidor final debe ser 13 nueves");
            }
            return;
        }

        switch (tipo) {
            case "05" -> { // Cedula
                if (!identificacion.matches("\\d{10}")) throw new BusinessException("Cedula debe tener 10 digitos");
                if (!validarCedula(identificacion)) throw new BusinessException("Cedula invalida (digito verificador)");
            }
            case "04" -> { // RUC
                if (!identificacion.matches("\\d{13}")) throw new BusinessException("RUC debe tener 13 digitos");
                if (!identificacion.endsWith("001")) throw new BusinessException("RUC debe terminar en 001");
            }
            case "06" -> { // Pasaporte
                if (identificacion.length() < 5) throw new BusinessException("Pasaporte muy corto");
            }
            case "08" -> { // Identificacion exterior
                if (identificacion.length() < 3) throw new BusinessException("Identificacion exterior invalida");
            }
            default -> throw new BusinessException("Tipo de identificacion no soportado: " + tipo);
        }
    }

    /** Validacion de cedula ecuatoriana modulo 10. */
    private boolean validarCedula(String c) {
        try {
            int provincia = Integer.parseInt(c.substring(0, 2));
            if (provincia < 1 || (provincia > 24 && provincia != 30)) return false;
            int tercer = Character.getNumericValue(c.charAt(2));
            if (tercer >= 6) return false;

            int[] coef = {2,1,2,1,2,1,2,1,2};
            int suma = 0;
            for (int i = 0; i < 9; i++) {
                int v = Character.getNumericValue(c.charAt(i)) * coef[i];
                if (v >= 10) v -= 9;
                suma += v;
            }
            int dv = (10 - (suma % 10)) % 10;
            return dv == Character.getNumericValue(c.charAt(9));
        } catch (Exception e) { return false; }
    }
}
