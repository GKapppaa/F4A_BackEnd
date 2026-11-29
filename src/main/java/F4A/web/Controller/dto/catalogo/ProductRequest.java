package F4A.web.Controller.dto.catalogo;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

public record ProductRequest(
        @NotBlank @Size(max = 160) String nombre,
        @Size(max = 1000) String descripcion,
        @NotNull
        @DecimalMin(value = "0.0", message = "El precio no puede ser negativo")
        @Digits(integer = 10, fraction = 2, message = "El precio admite hasta 2 decimales")
        BigDecimal precio,
        @NotNull @Min(value = 0, message = "El stock no puede ser negativo") Integer stock,
        Boolean esOferta,
        @NotNull Long categoriaId,
        @NotNull Long plataformaId,
        @NotNull Long regionActivacionId,
        List<@NotBlank @Size(max = 1000) String> imagenes
) {
}
