package pe.ferreteria.inventario.security;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import pe.ferreteria.inventario.repository.UsuarioRepository;

import java.util.Map;

// Reemplaza los hashes de ejemplo del script por claves reales (solo para pruebas)
@Component
public class ClavesDePrueba implements CommandLineRunner {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;

    public ClavesDePrueba(UsuarioRepository usuarios, PasswordEncoder encoder) {
        this.usuarios = usuarios;
        this.encoder = encoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        Map.of("admin_ferre", "Admin123*", "almacen_ferre", "Almacen123*").forEach((user, clave) ->
                usuarios.findByUsername(user)
                        .filter(u -> u.getPassword().contains("EjemploHash"))
                        .ifPresent(u -> u.setPassword(encoder.encode(clave))));
    }
}
