package pe.ferreteria.inventario.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.ferreteria.inventario.dto.EntradaRequest;
import pe.ferreteria.inventario.dto.MovimientoResponse;
import pe.ferreteria.inventario.dto.SalidaRequest;
import pe.ferreteria.inventario.entity.*;
import pe.ferreteria.inventario.exception.ReglaNegocioException;
import pe.ferreteria.inventario.repository.*;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class MovimientoService {

    private final MovimientoRepository movimientos;
    private final ProductoRepository productos;
    private final ProveedorRepository proveedores;
    private final UsuarioRepository usuarios;

    public MovimientoService(MovimientoRepository movimientos, ProductoRepository productos,
                             ProveedorRepository proveedores, UsuarioRepository usuarios) {
        this.movimientos = movimientos;
        this.productos = productos;
        this.proveedores = proveedores;
        this.usuarios = usuarios;
    }

    @Transactional(readOnly = true)
    public List<MovimientoResponse> porRango(LocalDate desde, LocalDate hasta) {
        if (hasta.isBefore(desde)) {
            throw new ReglaNegocioException("La fecha 'hasta' no puede ser menor que 'desde'");
        }
        // plusDays(1) para incluir todo el ultimo dia
        return movimientos.findPorRango(desde.atStartOfDay(), hasta.plusDays(1).atStartOfDay())
                .stream().map(MovimientoResponse::de).toList();
    }

    public MovimientoResponse registrarEntrada(EntradaRequest r, String username) {
        Producto p = bloquearProducto(r.idProducto());
        Entrada e = new Entrada();
        e.setProveedor(proveedores.findById(r.idProveedor())
                .orElseThrow(() -> new ReglaNegocioException("Proveedor no existe")));
        e.setNumeroGuia(r.numeroGuia());
        completar(e, p, r.cantidad(), r.observacion(), username);
        p.setStockActual(p.getStockActual() + r.cantidad());
        return MovimientoResponse.de(movimientos.save(e));
    }

    public MovimientoResponse registrarSalida(SalidaRequest r, String username) {
        Producto p = bloquearProducto(r.idProducto());
        if (r.cantidad() > p.getStockActual()) {
            throw new ReglaNegocioException("Stock insuficiente. Disponible: " + p.getStockActual());
        }
        Salida s = new Salida();
        s.setMotivo(r.motivo());
        s.setDestino(r.destino());
        completar(s, p, r.cantidad(), r.observacion(), username);
        p.setStockActual(p.getStockActual() - r.cantidad());
        return MovimientoResponse.de(movimientos.save(s));
    }

    private Producto bloquearProducto(Long id) {
        Producto p = productos.findForUpdate(id)
                .orElseThrow(() -> new ReglaNegocioException("Producto no existe"));
        if (!p.isActivo()) {
            throw new ReglaNegocioException("El producto esta inactivo");
        }
        return p;
    }

    private void completar(Movimiento m, Producto p, int cantidad, String observacion, String username) {
        m.setProducto(p);
        m.setCantidad(cantidad);
        m.setObservacion(observacion);
        m.setUsuario(usuarios.findByUsername(username)
                .orElseThrow(() -> new ReglaNegocioException("Usuario no existe")));
    }
}
