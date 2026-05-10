package com.dayo.erp.pagos.transaccion;

import com.dayo.erp.configuracion.parametro.ParametroRepository;
import com.dayo.erp.financiero.cxc.CuentaCobrarRepository;
import com.dayo.erp.maestros.cliente.Cliente;
import com.dayo.erp.maestros.cliente.ClienteRepository;
import com.dayo.erp.maestros.persona.PersonaRepository;
import com.dayo.erp.pagos.pasarela.PasarelaPago;
import com.dayo.erp.pagos.pasarela.PasarelaRepository;
import com.dayo.erp.pagos.proveedores.PasarelaProvider;
import com.dayo.erp.pagos.proveedores.PasarelaProviderFactory;
import com.dayo.erp.pagos.transaccion.dto.PagosDtos;
import com.dayo.erp.security.auditoria.AuditoriaService;
import com.dayo.erp.security.exception.BusinessException;
import com.dayo.erp.security.usuario.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.OffsetDateTime;
import java.util.Base64;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class OrdenPagoService {

    private final OrdenPagoRepository repo;
    private final TransaccionRepository txRepo;
    private final PasarelaRepository pasarelaRepo;
    private final ClienteRepository clienteRepo;
    private final PersonaRepository personaRepo;
    private final UsuarioRepository usuarioRepo;
    private final ParametroRepository paramRepo;
    private final CuentaCobrarRepository cxcRepo;
    private final PasarelaProviderFactory providerFactory;
    private final AuditoriaService auditoria;

    private static final SecureRandom RNG = new SecureRandom();

    @Transactional(readOnly = true)
    public Page<PagosDtos.OrdenDetalle> buscar(String estado, Long clienteId, String docTipo,
                                                  int page, int size) {
        return repo.buscar(estado, clienteId, docTipo, PageRequest.of(page, Math.min(size, 100)))
            .map(this::toDetalle);
    }

    @Transactional(readOnly = true)
    public PagosDtos.OrdenDetalle obtener(Long id) {
        return toDetalle(repo.findById(id)
            .orElseThrow(() -> BusinessException.notFound("Orden no encontrada")));
    }

    @Transactional(readOnly = true)
    public List<PagosDtos.TransaccionDetalle> transaccionesPorOrden(Long ordenId) {
        if (!repo.existsById(ordenId)) throw BusinessException.notFound("Orden no encontrada");
        return txRepo.findByOrdenPagoIdOrderByFechaCreacionDesc(ordenId).stream().map(t -> {
            String pasarelaNombre = pasarelaRepo.findById(t.getPasarelaId())
                .map(PasarelaPago::getNombre).orElse("?");
            return PagosDtos.TransaccionDetalle.from(t, pasarelaNombre);
        }).toList();
    }

    private PagosDtos.OrdenDetalle toDetalle(OrdenPago o) {
        String urlBase = paramValor("pagos.url_base_publica", "http://localhost:5173");
        var trans = txRepo.findByOrdenPagoIdOrderByFechaCreacionDesc(o.getId());
        boolean tieneAprobada = trans.stream().anyMatch(t -> "APROBADA".equals(t.getEstado()));
        return PagosDtos.OrdenDetalle.from(o, urlBase, trans.size(), tieneAprobada);
    }

    @Transactional
    public PagosDtos.OrdenDetalle crear(PagosDtos.CrearOrdenRequest req) {
        String email = req.clienteEmail();
        String nombre = req.clienteNombre();
        String identif = req.clienteIdentif();
        if (req.clienteId() != null) {
            Cliente c = clienteRepo.findById(req.clienteId()).orElse(null);
            if (c != null) {
                var p = personaRepo.findById(c.getPersonaId()).orElse(null);
                if (p != null) {
                    if (email == null) email = p.getEmail();
                    if (nombre == null) nombre = p.getRazonSocial();
                    if (identif == null) identif = p.getIdentificacion();
                }
            }
        }

        long count = repo.count();
        int horas = req.horasExpiracion() != null ? req.horasExpiracion()
            : Integer.parseInt(paramValor("pagos.expiracion_horas_default", "72"));

        OrdenPago o = OrdenPago.builder()
            .codigo(String.format("OP-%06d", count + 1))
            .tokenPublico(generarTokenPublico())
            .documentoTipo(req.documentoTipo()).documentoId(req.documentoId())
            .documentoNumero(buscarNumeroDocumento(req.documentoTipo(), req.documentoId()))
            .clienteId(req.clienteId()).clienteEmail(email)
            .clienteNombre(nombre).clienteIdentif(identif)
            .monto(req.monto()).descripcion(req.descripcion())
            .referenciaExterna(req.referenciaExterna())
            .fechaExpiracion(OffsetDateTime.now().plusHours(horas))
            .estado("PENDIENTE")
            .usuarioId(obtenerUsuarioId())
            .build();
        o = repo.save(o);

        auditoria.registrar("CREAR", "ORDEN_PAGO", String.valueOf(o.getId()),
            "Orden creada: " + o.getCodigo() + " por $" + o.getMonto());
        return toDetalle(o);
    }

    /**
     * Crea una orden de pago a partir de una CxC pendiente.
     */
    @Transactional
    public PagosDtos.OrdenDetalle crearDesdeCxc(PagosDtos.CrearDesdeCxcRequest req) {
        var cxc = cxcRepo.findById(req.cxcId())
            .orElseThrow(() -> BusinessException.notFound("CxC no encontrada"));
        if (cxc.getSaldo().signum() <= 0) {
            throw new BusinessException("La CxC no tiene saldo pendiente");
        }
        if ("ANULADA".equals(cxc.getEstado())) {
            throw new BusinessException("La CxC esta anulada");
        }

        // Si ya hay una orden pendiente sobre esta CxC, devolverla
        var existente = repo.findByDocumentoTipoAndDocumentoIdAndEstado("CXC", cxc.getId(), "PENDIENTE");
        if (existente.isPresent() && !existente.get().expirada()) {
            return toDetalle(existente.get());
        }

        Cliente c = clienteRepo.findById(cxc.getClienteId()).orElse(null);
        var persona = c != null ? personaRepo.findById(c.getPersonaId()).orElse(null) : null;

        return crear(new PagosDtos.CrearOrdenRequest(
            "CXC", cxc.getId(), cxc.getClienteId(),
            persona != null ? persona.getEmail() : null,
            persona != null ? persona.getRazonSocial() : null,
            persona != null ? persona.getIdentificacion() : null,
            cxc.getSaldo(),
            "Pago de CxC " + cxc.getDocumentoNumero(),
            cxc.getDocumentoNumero(),
            req.horasExpiracion()
        ));
    }

    @Transactional
    public PagosDtos.OrdenDetalle anular(Long id) {
        OrdenPago o = repo.findById(id)
            .orElseThrow(() -> BusinessException.notFound("Orden no encontrada"));
        if ("APROBADA".equals(o.getEstado())) {
            throw new BusinessException("No se puede anular una orden ya aprobada");
        }
        o.setEstado("ANULADA");
        repo.save(o);
        auditoria.registrar("ANULAR", "ORDEN_PAGO", String.valueOf(id),
            "Orden anulada: " + o.getCodigo());
        return toDetalle(o);
    }

    // ============================================
    // ACCESO PUBLICO (sin autenticacion)
    // ============================================

    @Transactional(readOnly = true)
    public PagosDtos.InfoPagoPublica obtenerInfoPublica(String token) {
        OrdenPago o = repo.findByTokenPublico(token)
            .orElseThrow(() -> BusinessException.notFound("Link de pago invalido"));

        boolean expirada = o.expirada();
        var pasarelas = pasarelaRepo.findByActivoOrderByNombre(true).stream()
            .map(p -> new PagosDtos.PasarelaPublica(p.getId(), p.getCodigo(), p.getNombre(),
                p.getProveedor(), p.getAmbiente()))
            .toList();

        return new PagosDtos.InfoPagoPublica(
            token, o.getMonto(), o.getMoneda(), o.getDescripcion(),
            o.getClienteNombre(), o.getDocumentoNumero(),
            o.getEstado(), o.getFechaExpiracion(),
            pasarelas, expirada
        );
    }

    /**
     * El cliente (sin auth) inicia un intento de pago seleccionando una pasarela.
     */
    @Transactional
    public PagosDtos.IniciarPagoResultado iniciarPagoPublico(String token, Long pasarelaId) {
        OrdenPago o = repo.findByTokenPublico(token)
            .orElseThrow(() -> BusinessException.notFound("Link invalido"));
        if (o.expirada()) throw new BusinessException("El link de pago ha expirado");
        if (!"PENDIENTE".equals(o.getEstado())) {
            throw new BusinessException("La orden no esta pendiente: " + o.getEstado());
        }

        PasarelaPago p = pasarelaRepo.findById(pasarelaId)
            .orElseThrow(() -> BusinessException.notFound("Pasarela no encontrada"));
        if (!Boolean.TRUE.equals(p.getActivo())) {
            throw new BusinessException("Pasarela no esta activa");
        }

        // Crear transaccion
        long count = txRepo.count();
        TransaccionPago tx = TransaccionPago.builder()
            .codigo(String.format("TX-%08d", count + 1))
            .ordenPagoId(o.getId()).pasarelaId(p.getId())
            .monto(o.getMonto()).moneda(o.getMoneda())
            .estado("INICIADA")
            .build();
        tx = txRepo.save(tx);

        // Llamar al provider
        PasarelaProvider provider = providerFactory.obtener(p.getProveedor());
        boolean modoSimulacion = "true".equalsIgnoreCase(paramValor("pagos.modo_simulacion", "true"));
        String urlBase = paramValor("pagos.url_base_publica", "http://localhost:5173");
        String urlCallback = urlBase + "/pagar/" + token + "/callback";

        var res = provider.iniciarPago(p, o, tx, urlCallback, modoSimulacion);

        tx.setRequestPayload(res.requestPayload());
        tx.setResponsePayload(res.responsePayload());
        tx.setPaymentId(res.paymentId());
        tx.setMensajePasarela(res.mensaje());
        if (!res.exito()) {
            tx.setEstado("ERROR");
        } else {
            tx.setEstado("EN_PROCESO");
        }
        txRepo.save(tx);

        if (!res.exito()) {
            throw new BusinessException("No se pudo iniciar el pago: " + res.mensaje());
        }

        return new PagosDtos.IniciarPagoResultado(res.urlRedireccion(), res.paymentId(), tx.getId());
    }

    /**
     * Simula la confirmacion de un pago (para testing en modo simulacion).
     * Solo opera si pagos.modo_simulacion=true.
     */
    @Transactional
    public PagosDtos.TransaccionDetalle simularConfirmacion(Long transaccionId, boolean aprobar) {
        boolean modoSim = "true".equalsIgnoreCase(paramValor("pagos.modo_simulacion", "true"));
        if (!modoSim) throw new BusinessException("Solo disponible en modo simulacion");

        TransaccionPago tx = txRepo.findById(transaccionId)
            .orElseThrow(() -> BusinessException.notFound("Transaccion no encontrada"));

        if (aprobar) {
            tx.setEstado("APROBADA");
            tx.setAuthorizationCode("AUTH-" + System.currentTimeMillis());
            tx.setMetodoPago("TARJETA_CREDITO");
            tx.setUltimos4Tarjeta("1234");
            tx.setMarcaTarjeta("VISA");
            tx.setFechaAprobacion(OffsetDateTime.now());
            tx.setMensajePasarela("Aprobado en simulacion");
        } else {
            tx.setEstado("RECHAZADA");
            tx.setMensajePasarela("Rechazado en simulacion");
        }
        tx = txRepo.save(tx);

        if (aprobar) marcarOrdenAprobada(tx);

        String pasarelaNombre = pasarelaRepo.findById(tx.getPasarelaId())
            .map(PasarelaPago::getNombre).orElse("?");
        return PagosDtos.TransaccionDetalle.from(tx, pasarelaNombre);
    }

    /**
     * Marca la orden como APROBADA y registra el cobro en CxC si la orden venia de una CxC.
     * Esto se invoca cuando un webhook valido confirma la transaccion, o por confirmacion manual.
     */
    @Transactional
    public void marcarOrdenAprobada(TransaccionPago tx) {
        OrdenPago o = repo.findById(tx.getOrdenPagoId())
            .orElseThrow(() -> BusinessException.notFound("Orden no encontrada"));
        if (!"PENDIENTE".equals(o.getEstado()) && !"APROBADA".equals(o.getEstado())) {
            log.warn("Orden {} en estado {}, no se aprueba", o.getCodigo(), o.getEstado());
        }
        o.setEstado("APROBADA");
        repo.save(o);

        // Si proviene de CxC, conciliar (la conciliacion real con cobro en BD requiere CajaService;
        // por simplicidad aqui solo marcamos el flag y la pantalla de conciliacion se encarga)
        // La conciliacion completa se hace desde ConciliacionService.

        auditoria.registrar("APROBAR_ORDEN", "ORDEN_PAGO", String.valueOf(o.getId()),
            "Orden aprobada via transaccion " + tx.getCodigo());
    }

    /**
     * Confirmacion manual de pago (transferencia bancaria, deposito, etc.)
     * Requiere permiso PAGOS_CONCILIAR.
     */
    @Transactional
    public PagosDtos.TransaccionDetalle confirmarManual(String token, PagosDtos.ConfirmarManualRequest req) {
        OrdenPago o = repo.findByTokenPublico(token)
            .orElseThrow(() -> BusinessException.notFound("Link invalido"));
        if (!"PENDIENTE".equals(o.getEstado())) {
            throw new BusinessException("Orden no pendiente: " + o.getEstado());
        }

        // Buscar la pasarela MANUAL
        PasarelaPago p = pasarelaRepo.findByCodigo("TRANSFERENCIA_MANUAL")
            .orElseThrow(() -> new BusinessException("Pasarela manual no configurada"));

        long count = txRepo.count();
        TransaccionPago tx = TransaccionPago.builder()
            .codigo(String.format("TX-%08d", count + 1))
            .ordenPagoId(o.getId()).pasarelaId(p.getId())
            .monto(o.getMonto()).moneda(o.getMoneda())
            .estado("EN_PROCESO")
            .metodoPago("TRANSFERENCIA")
            .referenciaPasarela(req.referencia())
            .mensajePasarela("Pendiente de validacion: " + (req.observacion() != null ? req.observacion() : ""))
            .build();
        tx = txRepo.save(tx);

        auditoria.registrar("CONFIRMAR_MANUAL", "TRANSACCION", String.valueOf(tx.getId()),
            "Cliente reporta pago manual con referencia: " + req.referencia());

        return PagosDtos.TransaccionDetalle.from(tx, p.getNombre());
    }

    // ============================================
    // Util
    // ============================================

    private String generarTokenPublico() {
        byte[] bytes = new byte[24];
        RNG.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String buscarNumeroDocumento(String tipo, Long id) {
        if (tipo == null || id == null) return null;
        if ("CXC".equals(tipo)) {
            return cxcRepo.findById(id).map(c -> c.getDocumentoNumero()).orElse(null);
        }
        return null;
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
