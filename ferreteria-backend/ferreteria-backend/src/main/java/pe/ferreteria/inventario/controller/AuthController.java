package pe.ferreteria.inventario.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.ferreteria.inventario.repository.UsuarioRepository;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UsuarioRepository usuarios;

    public AuthController(UsuarioRepository usuarios) { this.usuarios = usuarios; }

    // Angular lo usara para el login y para saber que botones mostrar
    @GetMapping("/me")
    public Map<String, String> yo(Authentication auth) {
        var u = usuarios.findByUsername(auth.getName()).orElseThrow();
        return Map.of("username", u.getUsername(),
                      "nombre", u.getNombreCompleto(),
                      "rol", u.getRol().name());
    }
}
