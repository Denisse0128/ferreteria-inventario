package pe.ferreteria.inventario.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ProductoRequest(
        @NotBlank @Size(max = 40) String sku,
        @NotBlank @Size(max = 120) String nombre,
        @Size(max = 255) String descripcion,
        @NotNull @DecimalMin("0.00") @Digits(integer = 8, fraction = 2) BigDecimal precioUnitario,
        @Min(0) int stockActual,
        @Min(0) int stockMinimo,
        @NotNull Long idCategoria) {
}
