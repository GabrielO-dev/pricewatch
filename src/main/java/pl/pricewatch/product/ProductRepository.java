package pl.pricewatch.product;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    boolean existsByUrl(String url);

    @EntityGraph(attributePaths = "store")
    List<Product> findAllByActiveTrue();

    @EntityGraph(attributePaths = "store")
    Optional<Product> findWithStoreById(Long id);
}