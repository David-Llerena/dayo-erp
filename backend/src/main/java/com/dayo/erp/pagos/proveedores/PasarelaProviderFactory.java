package com.dayo.erp.pagos.proveedores;

import com.dayo.erp.security.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class PasarelaProviderFactory {

    private final List<PasarelaProvider> providers;

    private Map<String, PasarelaProvider> mapa() {
        return providers.stream().collect(Collectors.toMap(
            PasarelaProvider::codigoProveedor, p -> p));
    }

    public PasarelaProvider obtener(String proveedor) {
        PasarelaProvider p = mapa().get(proveedor);
        if (p == null) throw new BusinessException("Proveedor no soportado: " + proveedor);
        return p;
    }
}
