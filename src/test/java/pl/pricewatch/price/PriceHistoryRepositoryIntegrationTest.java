package pl.pricewatch.price;

import org.junit.jupiter.api.Test;
import pl.pricewatch.AbstractIntegrationTest;
import pl.pricewatch.product.Product;
import pl.pricewatch.store.Store;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class PriceHistoryRepositoryIntegrationTest extends AbstractIntegrationTest {

    @Test
    void shouldReturnPriceHistoryOfProductNewestFirst() {
        Store store = storeRepository.save(new Store("x-kom", "https://www.x-kom.pl"));
        Product product = productRepository.save(
                new Product(store, "Monitor Dell", "https://www.x-kom.pl/p/1234-monitor-dell.html"));

        LocalDateTime now = LocalDateTime.of(2026, 12, 7, 12, 0);
        priceHistoryRepository.save(new PriceHistory(product, new BigDecimal("1749.00"), "PLN", now.minusDays(2)));
        priceHistoryRepository.save(new PriceHistory(product, new BigDecimal("1599.99"), "PLN", now));
        priceHistoryRepository.save(new PriceHistory(product, new BigDecimal("1699.50"), "PLN", now.minusDays(1)));

        List<PriceHistory> history = priceHistoryRepository.findByProductIdOrderByCheckedAtDesc(product.getId());

        assertThat(history).hasSize(3);
        assertThat(history)
                .extracting(PriceHistory::getPrice)
                .usingElementComparator(BigDecimal::compareTo)
                .containsExactly(
                        new BigDecimal("1599.99"),
                        new BigDecimal("1699.50"),
                        new BigDecimal("1749.00"));
    }
}