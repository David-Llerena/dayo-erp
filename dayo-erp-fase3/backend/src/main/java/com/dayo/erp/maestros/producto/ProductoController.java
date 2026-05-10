package com.dayo.erp.maestros.producto;

import com.dayo.erp.common.ApiResponse;
import com.dayo.erp.maestros.producto.dto.ProductoDtos;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/productos")
@RequiredArgsConstructor
@Tag(name = "Productos")
public class ProductoController {

    private final ProductoService service;

    @GetMapping
    @PreAuthorize("hasAuthority('PERM_PRODUCTO_VER')")
    public ApiResponse<Page<ProductoDtos.Detalle>> buscar(
        @RequestParam(required = false) String q,
        @RequestParam(required = false) Long marcaId,
        @RequestParam(required = false) Long categoriaId,
        @RequestParam(defaultValue = "false") boolean soloActivos,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size
    ) {
        return ApiResponse.ok(service.buscar(q, marcaId, categoriaId, soloActivos, page, size));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_PRODUCTO_VER')")
    public ApiResponse<ProductoDtos.Detalle> obtener(@PathVariable Long id) {
        return ApiResponse.ok(service.obtener(id));
    }

    @GetMapping("/codigo/{codigo}")
    @PreAuthorize("hasAuthority('PERM_PRODUCTO_VER')")
    public ApiResponse<ProductoDtos.Detalle> obtenerPorCodigo(@PathVariable String codigo) {
        return ApiResponse.ok(service.obtenerPorCodigo(codigo));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('PERM_PRODUCTO_GESTIONAR')")
    public ApiResponse<ProductoDtos.Detalle> crear(@Valid @RequestBody ProductoDtos.CrearRequest req) {
        return ApiResponse.ok("Producto creado", service.crear(req));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_PRODUCTO_GESTIONAR')")
    public ApiResponse<ProductoDtos.Detalle> editar(@PathVariable Long id, @Valid @RequestBody ProductoDtos.EditarRequest req) {
        return ApiResponse.ok("Producto actualizado", service.editar(id, req));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_PRODUCTO_GESTIONAR')")
    public ApiResponse<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ApiResponse.ok("Producto eliminado", null);
    }

    // Codigos alternos
    @GetMapping("/{id}/codigos-alternos")
    @PreAuthorize("hasAuthority('PERM_PRODUCTO_VER')")
    public ApiResponse<List<ProductoDtos.CodigoAlternoDto>> listarCodigos(@PathVariable Long id) {
        return ApiResponse.ok(service.listarCodigosAlternos(id));
    }

    @PostMapping("/{id}/codigos-alternos")
    @PreAuthorize("hasAuthority('PERM_PRODUCTO_GESTIONAR')")
    public ApiResponse<ProductoDtos.CodigoAlternoDto> agregarCodigo(@PathVariable Long id,
                                                                      @Valid @RequestBody ProductoDtos.CrearCodigoAlternoRequest req) {
        return ApiResponse.ok("Codigo alterno agregado", service.agregarCodigoAlterno(id, req));
    }

    @DeleteMapping("/codigos-alternos/{codigoId}")
    @PreAuthorize("hasAuthority('PERM_PRODUCTO_GESTIONAR')")
    public ApiResponse<Void> eliminarCodigo(@PathVariable Long codigoId) {
        service.eliminarCodigoAlterno(codigoId);
        return ApiResponse.ok("Codigo alterno eliminado", null);
    }

    // Compatibilidad vehicular
    @GetMapping("/{id}/compatibilidad")
    @PreAuthorize("hasAuthority('PERM_PRODUCTO_VER')")
    public ApiResponse<List<ProductoDtos.CompatibilidadDto>> listarCompatibilidad(@PathVariable Long id) {
        return ApiResponse.ok(service.listarCompatibilidad(id));
    }

    @PostMapping("/{id}/compatibilidad")
    @PreAuthorize("hasAuthority('PERM_PRODUCTO_GESTIONAR')")
    public ApiResponse<ProductoDtos.CompatibilidadDto> agregarCompatibilidad(@PathVariable Long id,
                                                                              @Valid @RequestBody ProductoDtos.CrearCompatibilidadRequest req) {
        return ApiResponse.ok("Compatibilidad agregada", service.agregarCompatibilidad(id, req));
    }

    @DeleteMapping("/compatibilidad/{compatId}")
    @PreAuthorize("hasAuthority('PERM_PRODUCTO_GESTIONAR')")
    public ApiResponse<Void> eliminarCompatibilidad(@PathVariable Long compatId) {
        service.eliminarCompatibilidad(compatId);
        return ApiResponse.ok("Compatibilidad eliminada", null);
    }
}
