package pl.pricewatch.alert;

import org.junit.jupiter.api.Test;
import pl.pricewatch.AbstractIntegrationTest;
import pl.pricewatch.product.Product;
import pl.pricewatch.store.Store;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class PriceAlertRepositoryIntegrationTest extends AbstractIntegrationTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 19, 12, 0);

    @Test
    void findsOnlyActiveAlertsOfGivenProduct() {
        Store store = storeRepository.save(new Store("Test Shop", "https://shop.test"));
        Product laptop = productRepository.save(new Product(store, "Laptop", "https://shop.test/laptop"));
        Product mouse = productRepository.save(new Product(store, "Mouse", "https://shop.test/mouse"));

        PriceAlert active = priceAlertRepository.save(new PriceAlert(laptop, new BigDecimal("1399.00")));
        PriceAlert triggered = new PriceAlert(laptop, new BigDecimal("1500.00"));
        triggered.markTriggered(NOW);
        priceAlertRepository.save(triggered);
        priceAlertRepository.save(new PriceAlert(mouse, new BigDecimal("99.00")));

        List<PriceAlert> result = priceAlertRepository.findByProductIdAndStatus(laptop.getId(), AlertStatus.ACTIVE);

        assertThat(result)
                .extracting(PriceAlert::getId)
                .containsExactly(active.getId());
    }

    @Test
    void savedAlertIsActiveAndKeepsExactTargetPrice() {
        Store store = storeRepository.save(new Store("Test Shop", "https://shop.test"));
        Product laptop = productRepository.save(new Product(store, "Laptop", "https://shop.test/laptop"));

        Long id = priceAlertRepository.save(new PriceAlert(laptop, new BigDecimal("1399.99"))).getId();

        PriceAlert found = priceAlertRepository.findById(id).orElseThrow();
        assertThat(found.getTargetPrice()).isEqualByComparingTo("1399.99");
        assertThat(found.getStatus()).isEqualTo(AlertStatus.ACTIVE);
        assertThat(found.getTriggeredAt()).isNull();
        assertThat(found.getCreatedAt()).isNotNull();
    }
}