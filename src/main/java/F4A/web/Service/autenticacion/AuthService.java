package F4A.web.Service.autenticacion;

import F4A.web.Controller.dto.autenticacion.RegisterRequest;
import F4A.web.Model.autenticacion.Role;
import F4A.web.Repository.autenticacion.RoleRepository;
import F4A.web.Model.autenticacion.User;
import F4A.web.Repository.autenticacion.UserRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;

@Service
@Validated
public class AuthService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public User findByCorreo(String correo) {
        return userRepository.findByCorreoIgnoreCase(correo.trim().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }

    @Transactional
    public User register(@Valid RegisterRequest request) {
        String correo = request.correo().trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByCorreoIgnoreCase(correo)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una cuenta con ese correo");
        }

        Role role = roleRepository.findByNombreIgnoreCase("CLIENTE")
                .or(() -> roleRepository.findByNombreIgnoreCase("ROLE_CLIENTE"))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "No está configurado el rol CLIENTE"
                ));

        User user = new User();
        user.setNombre(request.nombre().trim());
        user.setApellidos(request.apellidos().trim());
        user.setCorreo(correo);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRol(role);
        return userRepository.save(user);
    }
}
