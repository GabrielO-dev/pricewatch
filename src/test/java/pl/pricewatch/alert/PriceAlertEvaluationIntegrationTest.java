package pl.pricewatch.alert;

import org.junit.jupiter.api.Test;
import pl.pricewatch.AbstractIntegrationTest;
import pl.pricewatch.product.Product;
import pl.pricewatch.store.Store;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class PriceAlertEvaluationIntegrationTest extends AbstractIntegrationTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 19, 12, 0);

    @Test
    void shouldNotifyAndTriggerAlertWhenPriceDropsToTarget() throws Exception {
        Product product = saveProduct();
        PriceAlert alert = priceAlertRepository.save(new PriceAlert(product, new BigDecimal("1700.00")));

        checkPrice(product);

        assertThat(notificationSender.sent()).singleElement().satisfies(notification -> {
            assertThat(notification.productName()).isEqualTo("Laptop");
            assertThat(notification.storeName()).isEqualTo("Test Shop");
            assertThat(notification.currentPrice()).isEqualByComparingTo("1599.99");
            assertThat(notification.targetPrice()).isEqualByComparingTo("1700.00");
            assertThat(notification.currency()).isEqualTo("PLN");
        });
        PriceAlert reloaded = reload(alert);
        assertThat(reloaded.getStatus()).isEqualTo(AlertStatus.TRIGGERED);
        assertThat(reloaded.getTriggeredAt()).isEqualTo(NOW);
    }

    @Test
    void shouldNotNotifyWhenPriceIsAboveTarget() throws Exception {
        Product product = saveProduct();
        PriceAlert alert = priceAlertRepository.save(new PriceAlert(product, new BigDecimal("1500.00")));

        checkPrice(product);

        assertThat(notificationSender.sent()).isEmpty();
        assertThat(reload(alert).getStatus()).isEqualTo(AlertStatus.ACTIVE);
    }

    @Test
    void shouldNotifyOnlyOnce() throws Exception {
        Product product = saveProduct();
        priceAlertRepository.save(new PriceAlert(product, new BigDecimal("1700.00")));

        checkPrice(product);
        checkPrice(product);

        assertThat(notificationSender.sent()).hasSize(1);
    }

    @Test
    void shouldKeepAlertActiveWhenNotificationFailsAndRetryOnNextCheck() throws Exception {
        Product product = saveProduct();
        PriceAlert alert = priceAlertRepository.save(new PriceAlert(product, new BigDecimal("1700.00")));
        notificationSender.failing(true);

        checkPrice(product);

        assertThat(notificationSender.sent()).isEmpty();
        assertThat(reload(alert).getStatus()).isEqualTo(AlertStatus.ACTIVE);

        notificationSender.failing(false);
        checkPrice(product);

        assertThat(notificationSender.sent()).hasSize(1);
        assertThat(reload(alert).getStatus()).isEqualTo(AlertStatus.TRIGGERED);
    }

    @Test
    void shouldIgnoreCancelledAlerts() throws Exception {
        Product product = saveProduct();
        PriceAlert alert = new PriceAlert(product, new BigDecimal("1700.00"));
        alert.cancel();
        priceAlertRepository.save(alert);

        checkPrice(product);

        assertThat(notificationSender.sent()).isEmpty();
    }

    private void checkPrice(Product product) throws Exception {
        mockMvc.perform(post("/api/products/{productId}/price-checks", product.getId()))
                .andExpect(status().isCreated());
    }

    private PriceAlert reload(PriceAlert alert) {
        return priceAlertRepository.findById(alert.getId()).orElseThrow();
    }

    private Product saveProduct() {
        Store store = storeRepository.save(new Store("Test Shop", "https://shop.test"));
        return productRepository.save(new Product(store, "Laptop", "https://shop.test/schema-org-meta.html"));
    }
}