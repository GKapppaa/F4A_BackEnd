package F4A.web.Service.catalogo;

import F4A.web.Model.catalogo.Platform;
import F4A.web.Repository.catalogo.PlatformRepository;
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
class PlatformServiceTests {
    @Mock
    private PlatformRepository repository;

    @InjectMocks
    private PlatformService service;

    @Test
    void createsPlatformWithTrimmedName() {
        when(repository.existsByNombreIgnoreCase("PC")).thenReturn(false);
        when(repository.save(any(Platform.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Platform created = service.create(new NameRequest(" PC "));

        assertEquals("PC", created.getNombre());
        verify(repository).save(any(Platform.class));
    }

    @Test
    void rejectsDuplicatePlatform() {
        when(repository.existsByNombreIgnoreCase("PC")).thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.create(new NameRequest("PC"))
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
    }

    @Test
    void updatesExistingPlatform() {
        Platform platform = new Platform();
        platform.setNombre("PC");
        when(repository.findById(1L)).thenReturn(Optional.of(platform));
        when(repository.existsByNombreIgnoreCaseAndIdNot("PlayStation", 1L)).thenReturn(false);
        when(repository.save(platform)).thenReturn(platform);

        Platform updated = service.update(1L, new NameRequest("PlayStation"));

        assertEquals("PlayStation", updated.getNombre());
        verify(repository).save(platform);
    }

    @Test
    void returnsNotFoundForMissingPlatform() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.findById(99L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void deletesExistingPlatform() {
        Platform platform = new Platform();
        when(repository.findById(1L)).thenReturn(Optional.of(platform));

        service.delete(1L);

        verify(repository).delete(platform);
    }
}
