package com.dayo.erp.facturacion.comprobante;

import com.dayo.erp.common.ApiResponse;
import com.dayo.erp.facturacion.comprobante.dto.ComprobanteDtos;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/comprobantes")
@RequiredArgsConstructor
@Tag(name = "Comprobantes electronicos")
public class ComprobanteController {

    private final ComprobanteService service;

    @GetMapping
    @PreAuthorize("hasAuthority('PERM_FACTURACION_VER')")
    public ApiResponse<Page<ComprobanteDtos.Detalle>> buscar(
        @RequestParam(required = false) String estado,
        @RequestParam(required = false) String tipo,
        @RequestParam(required = false) String ambiente,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size
    ) {
        return ApiResponse.ok(service.buscar(estado, tipo, ambiente, page, size));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_FACTURACION_VER')")
    public ApiResponse<ComprobanteDtos.Detalle> obtener(@PathVariable Long id) {
        return ApiResponse.ok(service.obtener(id));
    }

    @GetMapping("/{id}/respuestas")
    @PreAuthorize("hasAuthority('PERM_FACTURACION_VER')")
    public ApiResponse<List<ComprobanteDtos.RespuestaDetalle>> respuestas(@PathVariable Long id) {
        return ApiResponse.ok(service.respuestas(id));
    }

    @GetMapping("/{id}/xml")
    @PreAuthorize("hasAuthority('PERM_FACTURACION_VER')")
    public ResponseEntity<String> xml(@PathVariable Long id) {
        String xml = service.obtenerXml(id);
        return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_XML)
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"comprobante-" + id + ".xml\"")
            .body(xml == null ? "<vacio/>" : xml);
    }

    @GetMapping("/{id}/ride.html")
    @PreAuthorize("hasAuthority('PERM_FACTURACION_VER')")
    public ResponseEntity<byte[]> ride(@PathVariable Long id) {
        byte[] data = service.obtenerRide(id);
        return ResponseEntity.ok()
            .contentType(MediaType.TEXT_HTML)
            .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"ride-" + id + ".html\"")
            .body(data);
    }

    @PostMapping
    @PreAuthorize("hasAuthority('PERM_FACTURACION_EMITIR')")
    public ApiResponse<ComprobanteDtos.Detalle> emitir(@Valid @RequestBody ComprobanteDtos.EmitirRequest req) {
        return ApiResponse.ok("Comprobante emitido", service.emitir(req));
    }

    @PostMapping("/{id}/reenviar")
    @PreAuthorize("hasAuthority('PERM_FACTURACION_REENVIAR')")
    public ApiResponse<ComprobanteDtos.Detalle> reintentar(@PathVariable Long id) {
        return ApiResponse.ok("Comprobante reintentado", service.reintentar(id));
    }
}
