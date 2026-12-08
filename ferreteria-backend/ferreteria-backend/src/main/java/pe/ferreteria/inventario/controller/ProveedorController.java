package pe.ferreteria.inventario.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pe.ferreteria.inventario.entity.Proveedor;
import pe.ferreteria.inventario.repository.ProveedorRepository;

import java.util.List;

@RestController
@RequestMapping("/api/proveedores")
public class ProveedorController {

    private final ProveedorRepository repo;

    public ProveedorController(ProveedorRepository repo) { this.repo = repo; }

    @GetMapping
    public List<Proveedor> listar() { return repo.findAll(); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Proveedor crear(@Valid @RequestBody Proveedor nuevo) {
        nuevo.setId(null);
        return repo.save(nuevo);
    }
}
