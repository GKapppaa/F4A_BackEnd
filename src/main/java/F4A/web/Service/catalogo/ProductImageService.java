package F4A.web.Service.catalogo;

import F4A.web.Model.catalogo.Product;
import F4A.web.Model.catalogo.ProductImage;
import F4A.web.Model.catalogo.ProductImageContent;
import F4A.web.Repository.catalogo.ProductImageContentRepository;
import F4A.web.Repository.catalogo.ProductImageRepository;
import F4A.web.Repository.catalogo.ProductRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.Locale;
import java.util.Set;

@Service
public class ProductImageService {
    static final long MAX_IMAGE_BYTES = 2 * 1024 * 1024;
    private static final Set<String> SUPPORTED_TYPES = Set.of("image/jpeg", "image/png", "image/webp");

    private final ProductRepository productRepository;
    private final ProductImageRepository imageRepository;
    private final ProductImageContentRepository contentRepository;

    public ProductImageService(
            ProductRepository productRepository,
            ProductImageRepository imageRepository,
            ProductImageContentRepository contentRepository
    ) {
        this.productRepository = productRepository;
        this.imageRepository = imageRepository;
        this.contentRepository = contentRepository;
    }

    @Transactional
    public ProductImage upload(Long productId, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selecciona un archivo de imagen");
        }
        if (file.getSize() > MAX_IMAGE_BYTES) {
            throw new ResponseStatusException(HttpStatus.CONTENT_TOO_LARGE, "La imagen supera el límite de 2 MB");
        }

        String contentType = normalizeContentType(file.getContentType());
        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No se pudo leer la imagen", exception);
        }
        validateFile(contentType, bytes);

        Product product = productRepository.findById(productId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado"));

        ProductImage image = new ProductImage("/pending", product);
        image.setTipoContenido(contentType);
        product.getImagenes().add(image);
        productRepository.saveAndFlush(product);

        image.setUrlImagen("/api/v2/products/" + productId + "/images/" + image.getId());
        imageRepository.save(image);
        contentRepository.save(new ProductImageContent(image, bytes));
        return image;
    }

    @Transactional(readOnly = true)
    public StoredImage findContent(Long productId, Long imageId) {
        ProductImage image = imageRepository.findByIdAndProducto_Id(imageId, productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Imagen no encontrada"));
        if (image.getTipoContenido() == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "La imagen solo tiene una URL externa");
        }

        ProductImageContent content = contentRepository.findById(imageId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Contenido no encontrado"));
        return new StoredImage(image.getTipoContenido(), content.getContent());
    }

    @Transactional
    public void delete(Long productId, Long imageId) {
        ProductImage image = imageRepository.findByIdAndProducto_Id(imageId, productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Imagen no encontrada"));
        contentRepository.deleteById(imageId);
        imageRepository.delete(image);
    }

    static void validateFile(String contentType, byte[] bytes) {
        if (contentType == null || !SUPPORTED_TYPES.contains(contentType)) {
            throw new ResponseStatusException(
                    HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                    "Solo se aceptan imágenes JPEG, PNG o WebP"
            );
        }
        if (bytes == null || bytes.length == 0 || bytes.length > MAX_IMAGE_BYTES) {
            throw new ResponseStatusException(HttpStatus.CONTENT_TOO_LARGE, "La imagen debe pesar como máximo 2 MB");
        }

        boolean validSignature = switch (contentType) {
            case "image/jpeg" -> bytes.length >= 3
                    && (bytes[0] & 0xff) == 0xff
                    && (bytes[1] & 0xff) == 0xd8
                    && (bytes[2] & 0xff) == 0xff;
            case "image/png" -> bytes.length >= 8
                    && (bytes[0] & 0xff) == 0x89
                    && bytes[1] == 'P'
                    && bytes[2] == 'N'
                    && bytes[3] == 'G'
                    && (bytes[4] & 0xff) == 0x0d
                    && (bytes[5] & 0xff) == 0x0a
                    && (bytes[6] & 0xff) == 0x1a
                    && (bytes[7] & 0xff) == 0x0a;
            case "image/webp" -> bytes.length >= 12
                    && ascii(bytes, 0, "RIFF")
                    && ascii(bytes, 8, "WEBP");
            default -> false;
        };

        if (!validSignature) {
            throw new ResponseStatusException(
                    HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                    "El contenido del archivo no coincide con su tipo de imagen"
            );
        }
    }

    private static String normalizeContentType(String contentType) {
        if (contentType == null) {
            return null;
        }
        return contentType.split(";", 2)[0].trim().toLowerCase(Locale.ROOT);
    }

    private static boolean ascii(byte[] bytes, int offset, String expected) {
        if (bytes.length < offset + expected.length()) {
            return false;
        }
        for (int index = 0; index < expected.length(); index++) {
            if (bytes[offset + index] != (byte) expected.charAt(index)) {
                return false;
            }
        }
        return true;
    }

    public record StoredImage(String contentType, byte[] content) {}
}
