package F4A.web.Service.catalogo;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ProductImageServiceTests {

    @Test
    void acceptsPngWithValidSignature() {
        byte[] pngSignature = {
                (byte) 0x89, 'P', 'N', 'G', (byte) 0x0d, (byte) 0x0a, (byte) 0x1a, (byte) 0x0a
        };

        assertDoesNotThrow(() -> ProductImageService.validateFile("image/png", pngSignature));
    }

    @Test
    void rejectsUnsupportedContentType() {
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> ProductImageService.validateFile("text/html", new byte[]{1, 2, 3})
        );

        assertEquals(HttpStatus.UNSUPPORTED_MEDIA_TYPE, exception.getStatusCode());
    }

    @Test
    void rejectsImageLargerThanTwoMegabytes() {
        byte[] oversized = new byte[(int) ProductImageService.MAX_IMAGE_BYTES + 1];
        oversized[0] = (byte) 0x89;
        oversized[1] = 'P';
        oversized[2] = 'N';
        oversized[3] = 'G';
        oversized[4] = (byte) 0x0d;
        oversized[5] = (byte) 0x0a;
        oversized[6] = (byte) 0x1a;
        oversized[7] = (byte) 0x0a;

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> ProductImageService.validateFile("image/png", oversized)
        );

        assertEquals(HttpStatus.CONTENT_TOO_LARGE, exception.getStatusCode());
    }
}
