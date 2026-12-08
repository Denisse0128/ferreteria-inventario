package pe.ferreteria.inventario.dto;

import pe.ferreteria.inventario.entity.Movimiento;
import java.time.LocalDateTime;

public record MovimientoResponse(Long id, String tipo, LocalDateTime fecha, String sku,
                                 String producto, int cantidad, String usuario,
                                 String observacion, int stockActualProducto) {

    public static MovimientoResponse de(Movimiento m) {
        return new MovimientoResponse(m.getId(), m.getTipo(), m.getFecha(), m.getProducto().getSku(),
                m.getProducto().getNombre(), m.getCantidad(), m.getUsuario().getUsername(),
                m.getObservacion(), m.getProducto().getStockActual());
    }
}
