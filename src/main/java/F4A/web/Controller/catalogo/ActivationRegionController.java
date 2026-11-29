package F4A.web.Controller.catalogo;

import F4A.web.Model.catalogo.ActivationRegion;
import F4A.web.Service.catalogo.ActivationRegionService;
import F4A.web.Controller.dto.compartidos.NameRequest;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v2/activation-regions")
@SecurityRequirement(name = "bearerAuth")
public class ActivationRegionController {
    private final ActivationRegionService service;

    public ActivationRegionController(ActivationRegionService service) {
        this.service = service;
    }

    @GetMapping
    public List<ActivationRegion> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public ActivationRegion findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public ResponseEntity<ActivationRegion> create(@Valid @RequestBody NameRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @PutMapping("/{id}")
    public ActivationRegion update(@PathVariable Long id, @Valid @RequestBody NameRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
