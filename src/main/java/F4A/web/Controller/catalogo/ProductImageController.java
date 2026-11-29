package F4A.web.Controller.catalogo;

import F4A.web.Model.catalogo.ProductImage;
import F4A.web.Service.catalogo.ProductImageService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api/v2/products/{productId}/images")
@SecurityRequirement(name = "bearerAuth")
public class ProductImageController {
    private final ProductImageService service;

    public ProductImageController(ProductImageService service) {
        this.service = service;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProductImage> upload(
            @PathVariable Long productId,
            @RequestPart("archivo") MultipartFile archivo
    ) {
        return ResponseEntity.status(201).body(service.upload(productId, archivo));
    }

    @GetMapping("/{imageId}")
    public ResponseEntity<byte[]> getContent(
            @PathVariable Long productId,
            @PathVariable Long imageId
    ) {
        ProductImageService.StoredImage image = service.findContent(productId, imageId);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(image.contentType()))
                .cacheControl(CacheControl.maxAge(1, TimeUnit.HOURS).cachePublic())
                .header("X-Content-Type-Options", "nosniff")
                .body(image.content());
    }

    @DeleteMapping("/{imageId}")
    public ResponseEntity<Void> delete(
            @PathVariable Long productId,
            @PathVariable Long imageId
    ) {
        service.delete(productId, imageId);
        return ResponseEntity.noContent().build();
    }
}
