package F4A.web.Repository.catalogo;

import F4A.web.Model.catalogo.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {
}