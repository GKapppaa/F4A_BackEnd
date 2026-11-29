package F4A.web.Controller.dto.compartidos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record NameRequest(
        @NotBlank
        @Size(max = 100)
        String nombre
) {}
