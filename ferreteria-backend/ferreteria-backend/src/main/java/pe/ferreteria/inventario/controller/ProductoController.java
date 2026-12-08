package pe.ferreteria.inventario.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pe.ferreteria.inventario.dto.ProductoRequest;
import pe.ferreteria.inventario.dto.ProductoResponse;
import pe.ferreteria.inventario.service.ProductoService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    private final ProductoService service;

    public ProductoController(ProductoService service) { this.service = service; }

    @GetMapping
    public Page<ProductoResponse> listar(@PageableDefault(size = 10, sort = "stockActual") Pageable pageable) {
        return service.listar(pageable);
    }

    @GetMapping("/bajo-stock")
    public List<ProductoResponse> bajoStock() { return service.bajoStock(); }

    @GetMapping("/{id}")
    public ProductoResponse buscar(@PathVariable Long id) { return service.buscar(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductoResponse crear(@Valid @RequestBody ProductoRequest r) { return service.crear(r); }

    @PostMapping("/carga-masiva")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Integer> cargaMasiva(@RequestBody @NotEmpty List<@Valid ProductoRequest> lista) {
        return Map.of("registrados", service.cargaMasiva(lista));
    }

    @PutMapping("/{id}")
    public ProductoResponse actualizar(@PathVariable Long id, @Valid @RequestBody ProductoRequest r) {
        return service.actualizar(id, r);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desactivar(@PathVariable Long id) { service.desactivar(id); }
}
