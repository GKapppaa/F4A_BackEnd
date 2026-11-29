package F4A.web.Service.catalogo;

import F4A.web.Model.catalogo.ActivationRegion;
import F4A.web.Repository.catalogo.ActivationRegionRepository;
import F4A.web.Controller.dto.compartidos.NameRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ActivationRegionServiceTests {
    @Mock
    private ActivationRegionRepository repository;

    @InjectMocks
    private ActivationRegionService service;

    @Test
    void createsRegionWithTrimmedName() {
        when(repository.existsByNombreIgnoreCase("Global")).thenReturn(false);
        when(repository.save(any(ActivationRegion.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ActivationRegion created = service.create(new NameRequest(" Global "));

        assertEquals("Global", created.getNombre());
        verify(repository).save(any(ActivationRegion.class));
    }

    @Test
    void rejectsDuplicateRegion() {
        when(repository.existsByNombreIgnoreCase("Global")).thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.create(new NameRequest("Global"))
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
    }

    @Test
    void updatesExistingRegion() {
        ActivationRegion region = new ActivationRegion();
        region.setNombre("Global");
        when(repository.findById(1L)).thenReturn(Optional.of(region));
        when(repository.existsByNombreIgnoreCaseAndIdNot("Latinoamérica", 1L)).thenReturn(false);
        when(repository.save(region)).thenReturn(region);

        ActivationRegion updated = service.update(1L, new NameRequest("Latinoamérica"));

        assertEquals("Latinoamérica", updated.getNombre());
        verify(repository).save(region);
    }

    @Test
    void returnsNotFoundForMissingRegion() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.findById(99L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void deletesExistingRegion() {
        ActivationRegion region = new ActivationRegion();
        when(repository.findById(1L)).thenReturn(Optional.of(region));

        service.delete(1L);

        verify(repository).delete(region);
    }
}
