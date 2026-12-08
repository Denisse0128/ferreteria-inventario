package pe.ferreteria.inventario.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.ferreteria.inventario.entity.Usuario;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByUsername(String username);
}
