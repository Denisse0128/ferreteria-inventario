package pe.ferreteria.inventario.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.ferreteria.inventario.entity.Categoria;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
}
