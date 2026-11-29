package F4A.web.Controller.dto.autenticacion;

public record LoginResponse(
        String token,
        String tipo,
        long expiraEnSegundos,
        String correo,
        String rol,
        String nombre,
        String apellidos
) {}
