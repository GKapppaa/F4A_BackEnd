package F4A.web.Repository.autenticacion;

import F4A.web.Model.autenticacion.Role;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepository extends JpaRepository<Role, Long> {
    java.util.Optional<Role> findByNombreIgnoreCase(String nombre);
}
