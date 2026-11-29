package F4A.web.Controller.sistema;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HealthControllerTests {
    @Test
    void reportsApplicationAsUp() {
        assertEquals("UP", new HealthController().health().get("status"));
    }
}
