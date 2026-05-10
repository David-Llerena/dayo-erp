package com.dayo.erp.facturacion.comprobante;

import com.dayo.erp.configuracion.empresa.Empresa;
import com.dayo.erp.configuracion.empresa.EmpresaRepository;
import com.dayo.erp.configuracion.parametro.ParametroRepository;
import com.dayo.erp.configuracion.secuencial.Secuencial;
import com.dayo.erp.configuracion.secuencial.SecuencialRepository;
import com.dayo.erp.facturacion.comprobante.dto.ComprobanteDtos;
import com.dayo.erp.facturacion.firma.FirmaXadesService;
import com.dayo.erp.facturacion.ride.RideService;
import com.dayo.erp.facturacion.sri.ClaveAccesoService;
import com.dayo.erp.facturacion.sri.SriClientService;
import com.dayo.erp.facturacion.xml.XmlGeneratorService;
import com.dayo.erp.maestros.cliente.Cliente;
import com.dayo.erp.maestros.cliente.ClienteRepository;
import com.dayo.erp.maestros.persona.Persona;
import com.dayo.erp.maestros.persona.PersonaRepository;
import com.dayo.erp.security.auditoria.AuditoriaService;
import com.dayo.erp.security.exception.BusinessException;
import com.dayo.erp.security.usuario.UsuarioRepository;
import com.dayo.erp.ventas.notacredito.NotaCreditoCab;
import com.dayo.erp.ventas.notacredito.NotaCreditoCabRepository;
import com.dayo.erp.ventas.venta.VentaCab;
import com.dayo.erp.ventas.venta.VentaCabRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class ComprobanteService {

    private final ComprobanteRepository repo;
    private final RespuestaSriRepository respuestaRepo;
    private final EmpresaRepository empresaRepo;
    private final ParametroRepository paramRepo;
    private final SecuencialRepository secuencialRepo;
    private final ClienteRepository clienteRepo;
    private final PersonaRepository personaRepo;
    private final UsuarioRepository usuarioRepo;
    private final VentaCabRepository ventaRepo;
    private final NotaCreditoCabRepository ncRepo;

    private final ClaveAccesoService claveAccesoSvc;
    private final XmlGeneratorService xmlSvc;
    private final FirmaXadesService firmaSvc;
    private final SriClientService sriSvc;
    private final RideService rideSvc;

    private final AuditoriaService auditoria;

    @Transactional(readOnly = true)
    public Page<ComprobanteDtos.Detalle> buscar(String estado, String tipo, String ambiente,
                                                  int page, int size) {
        return repo.buscar(estado, tipo, ambiente, PageRequest.of(page, Math.min(size, 100)))
            .map(ComprobanteDtos.Detalle::from);
    }

    @Transactional(readOnly = true)
    public ComprobanteDtos.Detalle obtener(Long id) {
        return ComprobanteDtos.Detalle.from(repo.findById(id)
            .orElseThrow(() -> BusinessException.notFound("Comprobante no encontrado")));
    }

    @Transactional(readOnly = true)
    public List<ComprobanteDtos.RespuestaDetalle> respuestas(Long id) {
        if (!repo.existsById(id)) throw BusinessException.notFound("Comprobante no encontrado");
        return respuestaRepo.findByComprobanteIdOrderByFechaDesc(id).stream()
            .map(ComprobanteDtos.RespuestaDetalle::from).toList();
    }

    @Transactional(readOnly = true)
    public String obtenerXml(Long id) {
        ComprobanteElectronico c = repo.findById(id)
            .orElseThrow(() -> BusinessException.notFound("Comprobante no encontrado"));
        if (c.getXmlAutorizado() != null) return c.getXmlAutorizado();
        if (c.getXmlFirmado() != null) return c.getXmlFirmado();
        return c.getXmlGenerado();
    }

    @Transactional(readOnly = true)
    public byte[] obtenerRide(Long id) {
        ComprobanteElectronico c = repo.findById(id)
            .orElseThrow(() -> BusinessException.notFound("Comprobante no encontrado"));
        return rideSvc.generarHtmlBytes(c);
    }

    /**
     * Emite un comprobante electronico para un documento existente del ERP.
     * Flujo completo: generar -> firmar -> enviar -> consultar autorizacion.
     */
    @Transactional
    public ComprobanteDtos.Detalle emitir(ComprobanteDtos.EmitirRequest req) {
        // Si ya existe un comprobante para este documento, retornarlo
        var existente = repo.findByDocumentoTipoAndDocumentoId(req.documentoTipo(), req.documentoId());
        if (existente.isPresent()) {
            ComprobanteElectronico c = existente.get();
            if ("AUTORIZADO".equals(c.getEstado())) {
                throw new BusinessException("El documento ya tiene un comprobante AUTORIZADO");
            }
            // Si esta en error o devuelto, intentar reenviar
            return reintentar(c.getId());
        }

        Empresa empresa = empresaRepo.findAll().stream().findFirst()
            .orElseThrow(() -> new BusinessException("No hay empresa configurada"));

        String ambiente = paramValor("sri.ambiente_default", "1");
        boolean modoSimulacion = "true".equalsIgnoreCase(paramValor("sri.modo_simulacion", "true"));

        // Construir el comprobante segun el tipo de documento origen
        ComprobanteElectronico c;
        if ("FACTURA".equals(req.tipoComprobante())) {
            c = construirDesdeFactura(req.documentoId(), empresa, ambiente);
        } else if ("NOTA_CREDITO".equals(req.tipoComprobante())) {
            c = construirDesdeNotaCredito(req.documentoId(), empresa, ambiente);
        } else {
            throw new BusinessException("Tipo de comprobante no soportado: " + req.tipoComprobante());
        }

        c = repo.save(c);

        // Generar XML, firmar, enviar
        try {
            generarYEnviar(c, empresa, modoSimulacion);
        } catch (Exception e) {
            log.error("Error emitiendo comprobante", e);
            c.setEstado("ERROR");
            c.setMotivoRechazo(e.getMessage());
            c = repo.save(c);
        }

        auditoria.registrar("EMITIR", "COMPROBANTE", String.valueOf(c.getId()),
            "Comprobante " + c.getNumeroCompleto() + " - estado: " + c.getEstado());
        return ComprobanteDtos.Detalle.from(c);
    }

    /**
     * Reintenta el envio de un comprobante en error o devuelto.
     */
    @Transactional
    public ComprobanteDtos.Detalle reintentar(Long id) {
        ComprobanteElectronico c = repo.findById(id)
            .orElseThrow(() -> BusinessException.notFound("Comprobante no encontrado"));
        if ("AUTORIZADO".equals(c.getEstado())) {
            throw new BusinessException("El comprobante ya esta AUTORIZADO");
        }

        Empresa empresa = empresaRepo.findById(1L).orElse(null);
        if (empresa == null) empresa = empresaRepo.findAll().stream().findFirst().orElse(null);
        if (empresa == null) throw new BusinessException("No hay empresa configurada");

        boolean modoSimulacion = "true".equalsIgnoreCase(paramValor("sri.modo_simulacion", "true"));

        try {
            generarYEnviar(c, empresa, modoSimulacion);
        } catch (Exception e) {
            log.error("Error reintentando", e);
            c.setEstado("ERROR");
            c.setMotivoRechazo(e.getMessage());
            c = repo.save(c);
        }

        auditoria.registrar("REENVIAR", "COMPROBANTE", String.valueOf(id),
            "Reintento. Estado: " + c.getEstado());
        return ComprobanteDtos.Detalle.from(c);
    }

    private void generarYEnviar(ComprobanteElectronico c, Empresa empresa, boolean modoSimulacion) {
        c.setIntentosEnvio(c.getIntentosEnvio() + 1);
        c.setFechaUltimoIntento(OffsetDateTime.now());

        // 1. Generar XML segun tipo
        String xml = generarXml(c);
        c.setXmlGenerado(xml);
        c.setEstado("GENERADO");

        // 2. Firmar
        String xmlFirmado = firmaSvc.firmar(xml, empresa.getId(), modoSimulacion);
        c.setXmlFirmado(xmlFirmado);
        c.setEstado("FIRMADO");

        // 3. Enviar a recepcion
        String urlRecepcion = "1".equals(c.getAmbiente())
            ? paramValor("sri.url_recepcion_pruebas", "")
            : paramValor("sri.url_recepcion_produccion", "");
        var resRecepcion = sriSvc.enviarRecepcion(c, urlRecepcion, modoSimulacion);
        if (!resRecepcion.exito()) {
            c.setEstado("DEVUELTO");
            c.setMotivoRechazo(resRecepcion.mensaje());
            repo.save(c);
            return;
        }
        c.setEstado("RECIBIDO");
        repo.save(c);

        // 4. Consultar autorizacion
        String urlAutorizacion = "1".equals(c.getAmbiente())
            ? paramValor("sri.url_autorizacion_pruebas", "")
            : paramValor("sri.url_autorizacion_produccion", "");
        var resAuth = sriSvc.consultarAutorizacion(c, urlAutorizacion, modoSimulacion);
        if (resAuth.exito() && "AUTORIZADO".equals(resAuth.estado())) {
            c.setEstado("AUTORIZADO");
            c.setNumeroAutorizacion(c.getClaveAcceso());
            c.setFechaAutorizacion(OffsetDateTime.now());
            c.setXmlAutorizado(resAuth.xmlRespuesta());
            c.setMotivoRechazo(null);
        } else {
            c.setEstado("NO_AUTORIZADO");
            c.setMotivoRechazo(resAuth.mensaje());
        }
        repo.save(c);
    }

    private String generarXml(ComprobanteElectronico c) {
        if ("FACTURA".equals(c.getTipoComprobante())) {
            VentaCab venta = ventaRepo.findById(c.getDocumentoId())
                .orElseThrow(() -> BusinessException.notFound("Venta no encontrada"));
            Cliente cliente = clienteRepo.findById(venta.getClienteId()).orElse(null);
            Persona persona = cliente != null ? personaRepo.findById(cliente.getPersonaId()).orElse(null) : null;
            return xmlSvc.generarFacturaXml(c, venta, persona);
        }
        if ("NOTA_CREDITO".equals(c.getTipoComprobante())) {
            NotaCreditoCab nc = ncRepo.findById(c.getDocumentoId())
                .orElseThrow(() -> BusinessException.notFound("Nota de credito no encontrada"));
            VentaCab venta = ventaRepo.findById(nc.getVentaId()).orElse(null);
            Cliente cliente = venta != null ? clienteRepo.findById(venta.getClienteId()).orElse(null) : null;
            Persona persona = cliente != null ? personaRepo.findById(cliente.getPersonaId()).orElse(null) : null;
            // Buscar clave de acceso de la factura original (si tiene comprobante)
            String claveFactura = repo.findByDocumentoTipoAndDocumentoId("VENTA", venta != null ? venta.getId() : 0L)
                .map(ComprobanteElectronico::getClaveAcceso).orElse(null);
            return xmlSvc.generarNotaCreditoXml(c, nc, venta, persona, claveFactura);
        }
        throw new BusinessException("Tipo no soportado: " + c.getTipoComprobante());
    }

    private ComprobanteElectronico construirDesdeFactura(Long ventaId, Empresa empresa, String ambiente) {
        VentaCab venta = ventaRepo.findById(ventaId)
            .orElseThrow(() -> BusinessException.notFound("Venta no encontrada"));
        if ("ANULADA".equals(venta.getEstado())) {
            throw new BusinessException("No se pueden emitir comprobantes de ventas anuladas");
        }
        Cliente cliente = clienteRepo.findById(venta.getClienteId()).orElse(null);
        Persona persona = cliente != null ? personaRepo.findById(cliente.getPersonaId()).orElse(null) : null;
        if (persona == null) throw new BusinessException("Cliente sin datos de persona");

        // Reservar secuencial atomicamente
        Secuencial sec = obtenerSecuencial(empresa.getId(), "001", "001", "FACTURA", ambiente);
        long siguiente = sec.getSecuenciaActual() + 1;
        sec.setSecuenciaActual(siguiente);
        secuencialRepo.save(sec);
        String secuencialStr = String.format("%09d", siguiente);

        String codigoNumerico = claveAccesoSvc.generarCodigoNumerico(ventaId);
        String claveAcceso = claveAccesoSvc.generar(
            venta.getFechaEmision(), "FACTURA", empresa.getRuc(), ambiente,
            "001001", siguiente, codigoNumerico, "1");

        return ComprobanteElectronico.builder()
            .tipoComprobante("FACTURA")
            .documentoTipo("VENTA").documentoId(venta.getId()).documentoNumero(venta.getNumero())
            .establecimiento("001").puntoEmision("001").secuencial(secuencialStr)
            .numeroCompleto("001-001-" + secuencialStr)
            .claveAcceso(claveAcceso)
            .ambiente(ambiente).tipoEmision("1")
            .rucEmisor(empresa.getRuc()).razonSocialEmisor(empresa.getRazonSocial())
            .nombreComercial(empresa.getNombreComercial())
            .direccionMatriz(empresa.getDireccionMatriz())
            .direccionEstablecimiento(empresa.getDireccionMatriz())
            .obligadoContabilidad(Boolean.TRUE.equals(empresa.getObligadoContabilidad()) ? "SI" : "NO")
            .contribuyenteEspecial(empresa.getContribuyenteEspecial())
            .tipoIdentificacionReceptor(mapearTipoId(persona.getTipoIdentificacion()))
            .identificacionReceptor(persona.getIdentificacion())
            .razonSocialReceptor(persona.getRazonSocial())
            .direccionReceptor(persona.getDireccion())
            .emailReceptor(persona.getEmail())
            .fechaEmision(venta.getFechaEmision())
            .totalSinImpuestos(venta.getBaseIva().add(venta.getBaseNoIva()))
            .totalDescuento(venta.getDescuento())
            .valorIva(venta.getIva())
            .valorIce(BigDecimal.ZERO)
            .importeTotal(venta.getTotal())
            .estado("BORRADOR")
            .usuarioId(obtenerUsuarioId())
            .build();
    }

    private ComprobanteElectronico construirDesdeNotaCredito(Long ncId, Empresa empresa, String ambiente) {
        NotaCreditoCab nc = ncRepo.findById(ncId)
            .orElseThrow(() -> BusinessException.notFound("Nota de credito no encontrada"));
        VentaCab venta = ventaRepo.findById(nc.getVentaId())
            .orElseThrow(() -> BusinessException.notFound("Venta de la NC no encontrada"));
        Cliente cliente = clienteRepo.findById(venta.getClienteId()).orElse(null);
        Persona persona = cliente != null ? personaRepo.findById(cliente.getPersonaId()).orElse(null) : null;
        if (persona == null) throw new BusinessException("Cliente sin datos de persona");

        Secuencial sec = obtenerSecuencial(empresa.getId(), "001", "001", "NOTA_CREDITO", ambiente);
        long siguiente = sec.getSecuenciaActual() + 1;
        sec.setSecuenciaActual(siguiente);
        secuencialRepo.save(sec);
        String secuencialStr = String.format("%09d", siguiente);

        String codigoNumerico = claveAccesoSvc.generarCodigoNumerico(ncId);
        String claveAcceso = claveAccesoSvc.generar(
            nc.getFecha(), "NOTA_CREDITO", empresa.getRuc(), ambiente,
            "001001", siguiente, codigoNumerico, "1");

        return ComprobanteElectronico.builder()
            .tipoComprobante("NOTA_CREDITO")
            .documentoTipo("NOTA_CREDITO").documentoId(nc.getId()).documentoNumero(nc.getNumero())
            .establecimiento("001").puntoEmision("001").secuencial(secuencialStr)
            .numeroCompleto("001-001-" + secuencialStr)
            .claveAcceso(claveAcceso)
            .ambiente(ambiente).tipoEmision("1")
            .rucEmisor(empresa.getRuc()).razonSocialEmisor(empresa.getRazonSocial())
            .nombreComercial(empresa.getNombreComercial())
            .direccionMatriz(empresa.getDireccionMatriz())
            .direccionEstablecimiento(empresa.getDireccionMatriz())
            .obligadoContabilidad(Boolean.TRUE.equals(empresa.getObligadoContabilidad()) ? "SI" : "NO")
            .tipoIdentificacionReceptor(mapearTipoId(persona.getTipoIdentificacion()))
            .identificacionReceptor(persona.getIdentificacion())
            .razonSocialReceptor(persona.getRazonSocial())
            .direccionReceptor(persona.getDireccion())
            .emailReceptor(persona.getEmail())
            .fechaEmision(nc.getFecha())
            .totalSinImpuestos(nc.getSubtotal())
            .totalDescuento(BigDecimal.ZERO)
            .valorIva(nc.getIva())
            .valorIce(BigDecimal.ZERO)
            .importeTotal(nc.getTotal())
            .estado("BORRADOR")
            .usuarioId(obtenerUsuarioId())
            .build();
    }

    private Secuencial obtenerSecuencial(Long empresaId, String estab, String pe, String tipo, String ambiente) {
        return secuencialRepo
            .findByEmpresaIdAndEstablecimientoAndPuntoEmisionAndTipoComprobanteAndAmbiente(
                empresaId, estab, pe, tipo, ambiente)
            .orElseThrow(() -> new BusinessException(
                "No hay secuencial configurado para " + tipo + " en establ " + estab + " punto " + pe));
    }

    private String mapearTipoId(String tipo) {
        // SRI: 04=RUC, 05=Cedula, 06=Pasaporte, 07=Consumidor Final, 08=Identif. exterior
        if (tipo == null) return "07";
        return switch (tipo.toUpperCase()) {
            case "RUC"               -> "04";
            case "CEDULA"            -> "05";
            case "PASAPORTE"         -> "06";
            case "CONSUMIDOR_FINAL"  -> "07";
            default                  -> "07";
        };
    }

    private String paramValor(String clave, String defaultV) {
        return paramRepo.findByClave(clave).map(p -> p.getValor()).orElse(defaultV);
    }

    private Long obtenerUsuarioId() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) throw BusinessException.unauthorized("No autenticado");
        return usuarioRepo.findByUsername(auth.getName())
            .orElseThrow(() -> BusinessException.unauthorized("Usuario no encontrado"))
            .getId();
    }
}
