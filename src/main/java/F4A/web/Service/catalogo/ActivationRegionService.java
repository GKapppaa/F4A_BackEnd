package F4A.web.Service.catalogo;

import F4A.web.Model.catalogo.ActivationRegion;
import F4A.web.Repository.catalogo.ActivationRegionRepository;
import F4A.web.Controller.dto.compartidos.NameRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ActivationRegionService {
    private final ActivationRegionRepository repository;

    public ActivationRegionService(ActivationRegionRepository repository) {
        this.repository = repository;
    }

    public List<ActivationRegion> findAll() {
        return repository.findAll(Sort.by(Sort.Direction.ASC, "nombre"));
    }

    public ActivationRegion findById(Long id) {
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Región de activación no encontrada"));
    }

    @Transactional
    public ActivationRegion create(NameRequest request) {
        String nombre = normalize(request.nombre());
        if (repository.existsByNombreIgnoreCase(nombre)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe una región de activación con ese nombre"
            );
        }

        ActivationRegion region = new ActivationRegion();
        region.setNombre(nombre);
        return repository.save(region);
    }

    @Transactional
    public ActivationRegion update(Long id, NameRequest request) {
        ActivationRegion region = findById(id);
        String nombre = normalize(request.nombre());
        if (repository.existsByNombreIgnoreCaseAndIdNot(nombre, id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe una región de activación con ese nombre"
            );
        }

        region.setNombre(nombre);
        return repository.save(region);
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(findById(id));
    }

    private String normalize(String nombre) {
        return nombre.trim();
    }
}
