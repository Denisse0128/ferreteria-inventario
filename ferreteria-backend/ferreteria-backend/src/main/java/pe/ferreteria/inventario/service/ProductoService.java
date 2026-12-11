package pe.ferreteria.inventario.service;

import jakarta.persistence.EntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.ferreteria.inventario.dto.ProductoRequest;
import pe.ferreteria.inventario.dto.ProductoResponse;
import pe.ferreteria.inventario.entity.Producto;
import pe.ferreteria.inventario.exception.ReglaNegocioException;
import pe.ferreteria.inventario.repository.CategoriaRepository;
import pe.ferreteria.inventario.repository.ProductoRepository;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class ProductoService {

    private static final int TAMANIO_LOTE = 50;

    private final ProductoRepository productos;
    private final CategoriaRepository categorias;
    private final EntityManager em;

    public ProductoService(ProductoRepository productos, CategoriaRepository categorias, EntityManager em) {
        this.productos = productos;
        this.categorias = categorias;
        this.em = em;
    }

    public Page<ProductoResponse> listar(Pageable pageable) {
        return productos.findActivos(pageable).map(ProductoResponse::de);
    }

    public List<ProductoResponse> bajoStock() {
        return productos.findBajoStock().stream().map(ProductoResponse::de).toList();
    }

    public ProductoResponse buscar(Long id) {
        return productos.findWithCategoriaById(id).map(ProductoResponse::de)
                .orElseThrow(() -> new ReglaNegocioException("Producto no encontrado"));
    }

    @Transactional
    public ProductoResponse crear(ProductoRequest r) {
        validarSkus(List.of(r));
        Producto p = new Producto();
        copiar(r, p);
        p.setStockActual(r.stockActual());
        return ProductoResponse.de(productos.save(p));
    }

    // El stock no se edita aqui: solo cambia con entradas y salidas
    @Transactional
    public ProductoResponse actualizar(Long id, ProductoRequest r) {
        Producto p = productos.findForUpdate(id)
                .orElseThrow(() -> new ReglaNegocioException("Producto no encontrado"));
        copiar(r, p);
        return ProductoResponse.de(p);
    }

    @Transactional
    public void desactivar(Long id) {
        productos.findById(id)
                .orElseThrow(() -> new ReglaNegocioException("Producto no encontrado"))
                .setActivo(false);
    }

    // Carga masiva con batching: cada 50 productos se envia el lote y se libera memoria
    @Transactional
    public int cargaMasiva(List<ProductoRequest> lista) {
        validarSkus(lista);
        for (int i = 0; i < lista.size(); i++) {
            Producto p = new Producto();
            copiar(lista.get(i), p);
            p.setStockActual(lista.get(i).stockActual());
            em.persist(p);
            if ((i + 1) % TAMANIO_LOTE == 0) {
                em.flush();
                em.clear();
            }
        }
        return lista.size();
    }

    private void validarSkus(List<ProductoRequest> lista) {
        Set<String> vistos = new HashSet<>();
        for (ProductoRequest r : lista) {
            if (!vistos.add(r.sku().toUpperCase())) {
                throw new ReglaNegocioException("SKU repetido en la carga: " + r.sku());
            }
        }
        // SQL Server admite maximo 2100 parametros por consulta, por eso se parte
        List<String> skus = lista.stream().map(ProductoRequest::sku).toList();
        for (int i = 0; i < skus.size(); i += 1000) {
            List<String> existentes = productos.findSkusExistentes(
                    skus.subList(i, Math.min(i + 1000, skus.size())));
            if (!existentes.isEmpty()) {
                throw new ReglaNegocioException("SKU ya registrado: " + String.join(", ", existentes));
            }
        }
    }

    private void copiar(ProductoRequest r, Producto p) {
        p.setSku(r.sku());
        p.setNombre(r.nombre());
        p.setDescripcion(r.descripcion());
        p.setPrecioUnitario(r.precioUnitario());
        p.setStockMinimo(r.stockMinimo());
        p.setCategoria(categorias.findById(r.idCategoria())
                .orElseThrow(() -> new ReglaNegocioException("Categoria no existe: " + r.idCategoria())));
    }
}
