package pl.pricewatch.price;

import org.junit.jupiter.api.Test;
import pl.pricewatch.AbstractIntegrationTest;
import pl.pricewatch.TestScraperConfiguration;
import pl.pricewatch.product.Product;
import pl.pricewatch.scraper.FakePageFetcher;
import pl.pricewatch.store.Store;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class PriceHistoryIntegrationTest extends AbstractIntegrationTest {

    private static final String PRICES = "/api/products/{productId}/prices";
    private static final LocalDateTime NOW = TestScraperConfiguration.NOW;

    @Test
    void shouldReturnHistoryOfLastDaysWithCurrentAndAllTimeLowestPrice() throws Exception {
        Product product = saveProduct();
        savePrice(product, "1399.00", NOW.minusDays(40));
        savePrice(product, "1599.99", NOW.minusDays(10));
        savePrice(product, "1479.00", NOW.minusDays(1));

        mockMvc.perform(get(PRICES, product.getId()).param("days", "30"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productName").value("Monitor Dell"))
                .andExpect(jsonPath("$.storeName").value("Test shop"))
                .andExpect(jsonPath("$.currentPrice").value(1479.00))
                .andExpect(jsonPath("$.lowestPrice").value(1399.00))
                .andExpect(jsonPath("$.currency").value("PLN"))
                .andExpect(jsonPath("$.history", hasSize(2)))
                .andExpect(jsonPath("$.history[0].price").value(1479.00))
                .andExpect(jsonPath("$.history[1].price").value(1599.99));
    }

    @Test
    void shouldUseThirtyDaysByDefault() throws Exception {
        Product product = saveProduct();
        savePrice(product, "1599.99", NOW.minusDays(29));
        savePrice(product, "1749.00", NOW.minusDays(31));

        mockMvc.perform(get(PRICES, product.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.history", hasSize(1)))
                .andExpect(jsonPath("$.history[0].price").value(1599.99));
    }

    @Test
    void shouldReturnEmptyHistoryForProductWithoutPrices() throws Exception {
        Product product = saveProduct();

        mockMvc.perform(get(PRICES, product.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.currentPrice").value(nullValue()))
                .andExpect(jsonPath("$.lowestPrice").value(nullValue()))
                .andExpect(jsonPath("$.history", hasSize(0)));
    }

    @Test
    void shouldRejectInvalidNumberOfDays() throws Exception {
        Product product = saveProduct();

        mockMvc.perform(get(PRICES, product.getId()).param("days", "0"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnNotFoundWhenProductDoesNotExist() throws Exception {
        mockMvc.perform(get(PRICES, 999_999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Product not found"));
    }

    private Product saveProduct() {
        Store store = storeRepository.save(new Store("Test shop", FakePageFetcher.BASE_URL));
        return productRepository.save(
                new Product(store, "Monitor Dell", FakePageFetcher.BASE_URL + "/monitor.html"));
    }

    private void savePrice(Product product, String price, LocalDateTime checkedAt) {
        priceHistoryRepository.save(new PriceHistory(product, new BigDecimal(price), "PLN", checkedAt));
    }
}