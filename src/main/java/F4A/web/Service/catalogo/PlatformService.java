package F4A.web.Service.catalogo;

import F4A.web.Model.catalogo.Platform;
import F4A.web.Repository.catalogo.PlatformRepository;
import F4A.web.Controller.dto.compartidos.NameRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class PlatformService {
    private final PlatformRepository repository;

    public PlatformService(PlatformRepository repository) {
        this.repository = repository;
    }

    public List<Platform> findAll() {
        return repository.findAll(Sort.by(Sort.Direction.ASC, "nombre"));
    }

    public Platform findById(Long id) {
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Plataforma no encontrada"));
    }

    @Transactional
    public Platform create(NameRequest request) {
        String nombre = normalize(request.nombre());
        if (repository.existsByNombreIgnoreCase(nombre)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una plataforma con ese nombre");
        }

        Platform platform = new Platform();
        platform.setNombre(nombre);
        return repository.save(platform);
    }

    @Transactional
    public Platform update(Long id, NameRequest request) {
        Platform platform = findById(id);
        String nombre = normalize(request.nombre());
        if (repository.existsByNombreIgnoreCaseAndIdNot(nombre, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una plataforma con ese nombre");
        }

        platform.setNombre(nombre);
        return repository.save(platform);
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(findById(id));
    }

    private String normalize(String nombre) {
        return nombre.trim();
    }
}
