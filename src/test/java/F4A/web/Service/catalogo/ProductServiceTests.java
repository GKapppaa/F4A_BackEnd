package F4A.web.Service.catalogo;

import F4A.web.Controller.dto.catalogo.ProductRequest;
import F4A.web.Model.catalogo.ActivationRegion;
import F4A.web.Model.catalogo.Category;
import F4A.web.Model.catalogo.Platform;
import F4A.web.Model.catalogo.Product;
import F4A.web.Repository.catalogo.ActivationRegionRepository;
import F4A.web.Repository.catalogo.CategoryRepository;
import F4A.web.Repository.catalogo.PlatformRepository;
import F4A.web.Repository.catalogo.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTests {
    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private PlatformRepository platformRepository;

    @Mock
    private ActivationRegionRepository activationRegionRepository;

    @InjectMocks
    private ProductService service;

    private void stubCatalogs() {
        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(new Category("Juegos", "Llaves digitales")));

        Platform platform = new Platform();
        platform.setNombre("Steam");
        when(platformRepository.findById(2L)).thenReturn(Optional.of(platform));

        ActivationRegion region = new ActivationRegion();
        region.setNombre("Global");
        when(activationRegionRepository.findById(3L)).thenReturn(Optional.of(region));

        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void createStoresPriceStockAndOfferFlag() {
        stubCatalogs();

        ProductRequest request = new ProductRequest(
                "Minecraft",
                "Sandbox de construcción y aventura.",
                new BigDecimal("13450.00"),
                13,
                true,
                1L,
                2L,
                3L,
                List.of("https://example.com/minecraft.png")
        );

        Product product = service.create(request);

        assertEquals(new BigDecimal("13450.00"), product.getPrecio());
        assertEquals(13, product.getStock());
        assertTrue(product.isEsOferta());
        assertEquals("Minecraft", product.getNombre());
        assertEquals("Steam", product.getPlataforma().getNombre());
        assertEquals("Global", product.getRegionActivacion().getNombre());
        assertEquals(1, product.getImagenes().size());
    }

    @Test
    void createTreatsMissingOfferFlagAsFalse() {
        stubCatalogs();

        ProductRequest request = new ProductRequest(
                "Windows 11 Pro", "Licencia digital", new BigDecimal("50000"), 20, null,
                1L, 2L, 3L, null
        );

        Product product = service.create(request);

        assertFalse(product.isEsOferta());
        assertTrue(product.getImagenes().isEmpty());
    }
}
