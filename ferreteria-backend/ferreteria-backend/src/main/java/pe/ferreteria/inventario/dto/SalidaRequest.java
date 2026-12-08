package pe.ferreteria.inventario.dto;

import jakarta.validation.constraints.*;

public record SalidaRequest(
        @NotNull Long idProducto,
        @Positive int cantidad,
        @NotBlank @Size(max = 100) String motivo,
        @Size(max = 120) String destino,
        @Size(max = 250) String observacion) {
}
