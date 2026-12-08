package pe.ferreteria.inventario.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pe.ferreteria.inventario.entity.Categoria;
import pe.ferreteria.inventario.repository.CategoriaRepository;

import java.util.List;

@RestController
@RequestMapping("/api/categorias")
public class CategoriaController {

    private final CategoriaRepository repo;

    public CategoriaController(CategoriaRepository repo) { this.repo = repo; }

    @GetMapping
    public List<Categoria> listar() { return repo.findAll(); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Categoria crear(@Valid @RequestBody Categoria nuevo) {
        nuevo.setId(null);
        return repo.save(nuevo);
    }
}
