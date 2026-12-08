package pe.ferreteria.inventario.dto;

import jakarta.validation.constraints.*;

public record EntradaRequest(
        @NotNull Long idProducto,
        @Positive int cantidad,
        @NotNull Long idProveedor,
        @Size(max = 40) String numeroGuia,
        @Size(max = 250) String observacion) {
}
