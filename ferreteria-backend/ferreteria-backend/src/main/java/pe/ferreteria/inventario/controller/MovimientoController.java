package pe.ferreteria.inventario.controller;

import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import pe.ferreteria.inventario.dto.*;
import pe.ferreteria.inventario.service.MovimientoService;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/movimientos")
public class MovimientoController {

    private final MovimientoService service;

    public MovimientoController(MovimientoService service) { this.service = service; }

    @GetMapping
    public List<MovimientoResponse> porRango(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return service.porRango(desde, hasta);
    }

    @PostMapping("/entradas")
    @ResponseStatus(HttpStatus.CREATED)
    public MovimientoResponse entrada(@Valid @RequestBody EntradaRequest r, Authentication auth) {
        return service.registrarEntrada(r, auth.getName());
    }

    @PostMapping("/salidas")
    @ResponseStatus(HttpStatus.CREATED)
    public MovimientoResponse salida(@Valid @RequestBody SalidaRequest r, Authentication auth) {
        return service.registrarSalida(r, auth.getName());
    }
}
