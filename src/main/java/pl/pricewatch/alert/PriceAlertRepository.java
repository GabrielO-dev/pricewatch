package pl.pricewatch.alert;

import org.springframework.data.jpa.repository.JpaRepository;

import java.math.BigDecimal;
import java.util.List;

public interface PriceAlertRepository extends JpaRepository<PriceAlert, Long> {

    List<PriceAlert> findByProductIdAndStatus(Long productId, AlertStatus status);

    List<PriceAlert> findByProductIdOrderByIdDesc(Long productId);

    boolean existsByProductIdAndTargetPriceAndStatus(Long productId, BigDecimal targetPrice, AlertStatus status);
}