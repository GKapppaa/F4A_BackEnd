package F4A.web.Repository.catalogo;

import F4A.web.Model.catalogo.ActivationRegion;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ActivationRegionRepository extends JpaRepository<ActivationRegion, Long> {
    boolean existsByNombreIgnoreCase(String nombre);

    boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Long id);
}
