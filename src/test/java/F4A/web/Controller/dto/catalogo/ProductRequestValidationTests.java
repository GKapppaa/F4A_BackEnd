package F4A.web.Controller.dto.catalogo;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProductRequestValidationTests {
    private static Validator validator;
    private static ValidatorFactory validatorFactory;

    @BeforeAll
    static void createValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void closeValidator() {
        validatorFactory.close();
    }

    private ProductRequest validRequest() {
        return new ProductRequest(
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
    }

    @Test
    void acceptsValidProduct() {
        assertTrue(validator.validate(validRequest()).isEmpty());
    }

    @Test
    void rejectsNegativePrice() {
        ProductRequest request = new ProductRequest(
                "Minecraft", "desc", new BigDecimal("-1"), 13, true, 1L, 2L, 3L, null
        );

        var violations = validator.validate(request);
        assertEquals(1, violations.size());
        assertEquals("precio", violations.iterator().next().getPropertyPath().toString());
    }

    @Test
    void rejectsMissingStock() {
        ProductRequest request = new ProductRequest(
                "Minecraft", "desc", new BigDecimal("100"), null, true, 1L, 2L, 3L, null
        );

        var violations = validator.validate(request);
        assertEquals(1, violations.size());
        assertEquals("stock", violations.iterator().next().getPropertyPath().toString());
    }

    @Test
    void rejectsNegativeStock() {
        ProductRequest request = new ProductRequest(
                "Minecraft", "desc", new BigDecimal("100"), -5, true, 1L, 2L, 3L, null
        );

        var violations = validator.validate(request);
        assertEquals(1, violations.size());
        assertEquals("stock", violations.iterator().next().getPropertyPath().toString());
    }

    @Test
    void rejectsPriceWithTooManyDecimals() {
        ProductRequest request = new ProductRequest(
                "Minecraft", "desc", new BigDecimal("10.999"), 13, true, 1L, 2L, 3L, null
        );

        var violations = validator.validate(request);
        assertEquals(1, violations.size());
        assertEquals("precio", violations.iterator().next().getPropertyPath().toString());
    }
}
