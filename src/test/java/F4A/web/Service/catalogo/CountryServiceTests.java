package F4A.web.Service.catalogo;

import F4A.web.Model.catalogo.Country;
import F4A.web.Repository.catalogo.CountryRepository;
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
class CountryServiceTests {
    @Mock
    private CountryRepository repository;

    @InjectMocks
    private CountryService service;

    @Test
    void createsCountryWithTrimmedName() {
        when(repository.existsByNombreIgnoreCase("Chile")).thenReturn(false);
        when(repository.save(any(Country.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Country created = service.create(new NameRequest(" Chile "));

        assertEquals("Chile", created.getNombre());
        verify(repository).save(any(Country.class));
    }

    @Test
    void rejectsDuplicateCountry() {
        when(repository.existsByNombreIgnoreCase("Chile")).thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.create(new NameRequest("Chile"))
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
    }

    @Test
    void updatesExistingCountry() {
        Country country = new Country();
        country.setNombre("Chile");
        when(repository.findById(1L)).thenReturn(Optional.of(country));
        when(repository.existsByNombreIgnoreCaseAndIdNot("Argentina", 1L)).thenReturn(false);
        when(repository.save(country)).thenReturn(country);

        Country updated = service.update(1L, new NameRequest("Argentina"));

        assertEquals("Argentina", updated.getNombre());
        verify(repository).save(country);
    }

    @Test
    void returnsNotFoundForMissingCountry() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.findById(99L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void deletesExistingCountry() {
        Country country = new Country();
        when(repository.findById(1L)).thenReturn(Optional.of(country));

        service.delete(1L);

        verify(repository).delete(country);
    }
}
