package pe.ferreteria.inventario.dto;

import pe.ferreteria.inventario.entity.Producto;
import java.math.BigDecimal;

public record ProductoResponse(Long id, String sku, String nombre, String descripcion,
                               BigDecimal precioUnitario, int stockActual, int stockMinimo,
                               boolean bajoStock, Long idCategoria, String categoria) {

    public static ProductoResponse de(Producto p) {
        return new ProductoResponse(p.getId(), p.getSku(), p.getNombre(), p.getDescripcion(),
                p.getPrecioUnitario(), p.getStockActual(), p.getStockMinimo(), p.isBajoStock(),
                p.getCategoria().getId(), p.getCategoria().getNombre());
    }
}
