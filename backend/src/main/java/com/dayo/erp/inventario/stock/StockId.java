package com.dayo.erp.inventario.stock;

import lombok.*;
import java.io.Serializable;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @EqualsAndHashCode
public class StockId implements Serializable {
    private Long productoId;
    private Long bodegaId;
}
