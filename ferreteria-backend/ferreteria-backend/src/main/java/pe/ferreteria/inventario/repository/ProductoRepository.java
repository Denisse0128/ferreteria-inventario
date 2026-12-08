package pe.ferreteria.inventario.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import pe.ferreteria.inventario.entity.Producto;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ProductoRepository extends JpaRepository<Producto, Long> {

    // JPQL 1: productos con bajo stock (primero los mas criticos)
    @Query("""
            SELECT p FROM Producto p
            JOIN FETCH p.categoria
            WHERE p.activo = true AND p.stockActual <= p.stockMinimo
            ORDER BY p.stockActual ASC
            """)
    List<Producto> findBajoStock();

    // JPQL 2: listado paginado y ordenable (ej. ?sort=stockActual,asc)
    @Query(value = "SELECT p FROM Producto p JOIN FETCH p.categoria WHERE p.activo = true",
           countQuery = "SELECT COUNT(p) FROM Producto p WHERE p.activo = true")
    Page<Producto> findActivos(Pageable pageable);

    // Carga "ansiosa" puntual: trae producto y categoria en un solo SELECT
    @EntityGraph(attributePaths = "categoria")
    Optional<Producto> findWithCategoriaById(Long id);

    // Bloquea la fila para que dos salidas simultaneas no descuadren el stock
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Producto p WHERE p.id = :id")
    Optional<Producto> findForUpdate(@Param("id") Long id);

    @Query("SELECT p.sku FROM Producto p WHERE p.sku IN :skus")
    List<String> findSkusExistentes(@Param("skus") Collection<String> skus);
}
