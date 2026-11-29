package F4A.web.Repository.catalogo;

import F4A.web.Model.catalogo.ProductImage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProductImageRepository extends JpaRepository<ProductImage, Long> {
    Optional<ProductImage> findByIdAndProducto_Id(Long id, Long productId);
}
