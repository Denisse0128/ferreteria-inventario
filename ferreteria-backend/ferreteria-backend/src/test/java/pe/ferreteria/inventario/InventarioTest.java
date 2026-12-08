package pe.ferreteria.inventario;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.Hibernate;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import pe.ferreteria.inventario.dto.ProductoRequest;
import pe.ferreteria.inventario.entity.*;
import pe.ferreteria.inventario.repository.*;
import pe.ferreteria.inventario.service.ProductoService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class InventarioTest {

    @Autowired MockMvc mvc;
    @Autowired EntityManager em;
    @Autowired EntityManagerFactory emf;
    @Autowired ProductoService service;
    @Autowired ProductoRepository productos;
    @Autowired CategoriaRepository categorias;
    @Autowired ProveedorRepository proveedores;
    @Autowired UsuarioRepository usuarios;
    @Autowired PasswordEncoder encoder;

    Long idCategoria, idProducto, idProveedor;

    @BeforeEach
    void datos() {
        Categoria c = new Categoria();
        c.setNombre("Herramientas");
        idCategoria = categorias.save(c).getId();

        Proveedor pr = new Proveedor();
        pr.setRuc("20100123451");
        pr.setRazonSocial("Proveedor SAC");
        idProveedor = proveedores.save(pr).getId();

        for (Rol rol : Rol.values()) {
            Usuario u = new Usuario();
            u.setUsername(rol.name().toLowerCase());
            u.setPassword(encoder.encode("clave"));
            u.setNombreCompleto(rol.name());
            u.setRol(rol);
            usuarios.save(u);
        }
        idProducto = service.crear(request("SKU-1", 4, 10)).id();
        em.flush();
        em.clear();
    }

    ProductoRequest request(String sku, int stock, int minimo) {
        return new ProductoRequest(sku, "Martillo", null, new BigDecimal("28.50"), stock, minimo, idCategoria);
    }

    @Test
    void fetchLazyYEntityGraph() {
        Producto lazy = productos.findById(idProducto).orElseThrow();
        assertFalse(Hibernate.isInitialized(lazy.getCategoria()));
        em.clear();
        Producto cargado = productos.findWithCategoriaById(idProducto).orElseThrow();
        assertTrue(Hibernate.isInitialized(cargado.getCategoria()));
    }

    @Test
    void cargaMasivaUsaLotes() {
        var stats = emf.unwrap(SessionFactory.class).getStatistics();
        stats.clear();
        service.cargaMasiva(IntStream.range(0, 200).mapToObj(i -> request("M-" + i, 20, 5)).toList());
        em.flush();
        assertEquals(200, stats.getEntityInsertCount());
        // sin batching serian mas de 200 sentencias preparadas
        System.out.println("Sentencias preparadas para 200 productos: " + stats.getPrepareStatementCount());
        assertTrue(stats.getPrepareStatementCount() < 30);
    }

    @Test
    void bajoStockYPaginacion() throws Exception {
        mvc.perform(get("/api/productos/bajo-stock").with(httpBasic("almacenero", "clave")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].sku").value("SKU-1"))
                .andExpect(jsonPath("$[0].categoria").value("Herramientas"));
        mvc.perform(get("/api/productos?page=0&size=5&sort=stockActual,desc").with(httpBasic("almacenero", "clave")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page.totalElements").value(1));
    }

    @Test
    void roles() throws Exception {
        mvc.perform(get("/api/productos")).andExpect(status().isUnauthorized());
        mvc.perform(delete("/api/productos/" + idProducto).with(httpBasic("almacenero", "clave")))
                .andExpect(status().isForbidden());
        mvc.perform(delete("/api/productos/" + idProducto).with(httpBasic("administrador", "clave")))
                .andExpect(status().isNoContent());
    }

    @Test
    void entradasSalidasYRango() throws Exception {
        mvc.perform(post("/api/movimientos/entradas").with(httpBasic("almacenero", "clave"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"idProducto\":%d,\"cantidad\":6,\"idProveedor\":%d}".formatted(idProducto, idProveedor)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.stockActualProducto").value(10));
        em.flush();
        em.clear();
        String hoy = LocalDate.now().toString();
        mvc.perform(get("/api/movimientos?desde=" + hoy + "&hasta=" + hoy).with(httpBasic("almacenero", "clave")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].tipo").value("ENTRADA"));
        // stock insuficiente: se rechaza
        mvc.perform(post("/api/movimientos/salidas").with(httpBasic("almacenero", "clave"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"idProducto\":%d,\"cantidad\":99,\"motivo\":\"VENTA\"}".formatted(idProducto)))
                .andExpect(status().isBadRequest());
    }
}
