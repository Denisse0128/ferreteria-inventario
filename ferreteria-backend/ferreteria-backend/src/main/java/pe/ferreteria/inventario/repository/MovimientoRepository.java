package pe.ferreteria.inventario.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.ferreteria.inventario.entity.Movimiento;

import java.time.LocalDateTime;
import java.util.List;

public interface MovimientoRepository extends JpaRepository<Movimiento, Long> {

    // JPQL 3: movimientos por rango de fechas
    @Query("""
            SELECT m FROM Movimiento m
            JOIN FETCH m.producto
            JOIN FETCH m.usuario
            WHERE m.fecha >= :desde AND m.fecha < :hasta
            ORDER BY m.fecha DESC
            """)
    List<Movimiento> findPorRango(@Param("desde") LocalDateTime desde,
                                  @Param("hasta") LocalDateTime hasta);
}
