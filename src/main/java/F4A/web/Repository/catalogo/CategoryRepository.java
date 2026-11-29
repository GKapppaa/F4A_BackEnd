package F4A.web.Repository.catalogo;

import org.springframework.data.jpa.repository.JpaRepository;

import F4A.web.Model.catalogo.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {
}
