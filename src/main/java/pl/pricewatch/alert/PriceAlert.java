package pl.pricewatch.alert;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.CreationTimestamp;
import pl.pricewatch.product.Product;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "price_alerts")
public class PriceAlert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false, updatable = false)
    private Product product;

    @Column(name = "target_price", nullable = false, precision = 10, scale = 2, updatable = false)
    private BigDecimal targetPrice;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AlertStatus status;

    @Column(name = "triggered_at")
    private LocalDateTime triggeredAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected PriceAlert() {
    }

    public PriceAlert(Product product, BigDecimal targetPrice) {
        this.product = Objects.requireNonNull(product, "Product must not be null");
        Objects.requireNonNull(targetPrice, "Target price must not be null");
        if (targetPrice.signum() <= 0) {
            throw new IllegalArgumentException("Target price must be positive");
        }
        this.targetPrice = targetPrice;
        this.status = AlertStatus.ACTIVE;
    }

    public boolean isSatisfiedBy(BigDecimal currentPrice) {
        return status == AlertStatus.ACTIVE && currentPrice.compareTo(targetPrice) <= 0;
    }

    public void markTriggered(LocalDateTime triggeredAt) {
        if (status != AlertStatus.ACTIVE) {
            throw new IllegalStateException("Only an active alert can be triggered");
        }
        this.status = AlertStatus.TRIGGERED;
        this.triggeredAt = Objects.requireNonNull(triggeredAt, "Trigger time must not be null");
    }

    public void cancel() {
        if (status == AlertStatus.ACTIVE) {
            this.status = AlertStatus.CANCELLED;
        }
    }

    public Long getId() {
        return id;
    }

    public Product getProduct() {
        return product;
    }

    public BigDecimal getTargetPrice() {
        return targetPrice;
    }

    public AlertStatus getStatus() {
        return status;
    }

    public LocalDateTime getTriggeredAt() {
        return triggeredAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}