package pe.ferreteria.inventario.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.ferreteria.inventario.entity.Proveedor;

public interface ProveedorRepository extends JpaRepository<Proveedor, Long> {
}
