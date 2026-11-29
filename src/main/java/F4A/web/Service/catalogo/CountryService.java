package F4A.web.Service.catalogo;

import F4A.web.Model.catalogo.Country;
import F4A.web.Repository.catalogo.CountryRepository;
import F4A.web.Controller.dto.compartidos.NameRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class CountryService {
    private final CountryRepository repository;

    public CountryService(CountryRepository repository) {
        this.repository = repository;
    }

    public List<Country> findAll() {
        return repository.findAll(Sort.by(Sort.Direction.ASC, "nombre"));
    }

    public Country findById(Long id) {
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "País no encontrado"));
    }

    @Transactional
    public Country create(NameRequest request) {
        String nombre = normalize(request.nombre());
        if (repository.existsByNombreIgnoreCase(nombre)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un país con ese nombre");
        }

        Country country = new Country();
        country.setNombre(nombre);
        return repository.save(country);
    }

    @Transactional
    public Country update(Long id, NameRequest request) {
        Country country = findById(id);
        String nombre = normalize(request.nombre());
        if (repository.existsByNombreIgnoreCaseAndIdNot(nombre, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un país con ese nombre");
        }

        country.setNombre(nombre);
        return repository.save(country);
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(findById(id));
    }

    private String normalize(String nombre) {
        return nombre.trim();
    }
}
