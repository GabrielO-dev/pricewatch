package pl.pricewatch.alert;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import pl.pricewatch.product.Product;
import pl.pricewatch.store.Store;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PriceAlertTest {

    private static final BigDecimal TARGET = new BigDecimal("1399.00");
    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 19, 12, 0);

    @ParameterizedTest(name = "price {0} -> {1}")
    @CsvSource({
            "1299.00, true",
            "1399.00, true",
            "1399,    true",
            "1399.01, false",
            "1500.00, false"
    })
    void activeAlertIsSatisfiedWhenPriceDropsToTargetOrBelow(BigDecimal price, boolean expected) {
        PriceAlert alert = new PriceAlert(product(), TARGET);

        assertThat(alert.isSatisfiedBy(price)).isEqualTo(expected);
    }

    @Test
    void triggeredAlertIsNeverSatisfiedAgain() {
        PriceAlert alert = new PriceAlert(product(), TARGET);

        alert.markTriggered(NOW);

        assertThat(alert.getStatus()).isEqualTo(AlertStatus.TRIGGERED);
        assertThat(alert.getTriggeredAt()).isEqualTo(NOW);
        assertThat(alert.isSatisfiedBy(new BigDecimal("999.00"))).isFalse();
    }

    @Test
    void cancelledAlertCannotBeTriggered() {
        PriceAlert alert = new PriceAlert(product(), TARGET);

        alert.cancel();

        assertThat(alert.getStatus()).isEqualTo(AlertStatus.CANCELLED);
        assertThat(alert.isSatisfiedBy(new BigDecimal("999.00"))).isFalse();
        assertThatThrownBy(() -> alert.markTriggered(NOW))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void rejectsNonPositiveTargetPrice() {
        assertThatThrownBy(() -> new PriceAlert(product(), BigDecimal.ZERO))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Target price must be positive");
    }

    private static Product product() {
        Store store = new Store("Test Shop", "https://shop.test");
        return new Product(store, "Laptop", "https://shop.test/laptop");
    }
}