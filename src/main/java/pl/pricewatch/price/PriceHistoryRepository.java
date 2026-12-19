package pl.pricewatch.price;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface PriceHistoryRepository extends JpaRepository<PriceHistory, Long> {

    List<PriceHistory> findByProductIdOrderByCheckedAtDesc(Long productId);

    List<PriceHistory> findByProductIdAndCheckedAtAfterOrderByCheckedAtDesc(Long productId, LocalDateTime from);

    Optional<PriceHistory> findFirstByProductIdOrderByCheckedAtDesc(Long productId);

    @Query("select min(p.price) from PriceHistory p where p.product.id = :productId")
    Optional<BigDecimal> findLowestPrice(@Param("productId") Long productId);
}