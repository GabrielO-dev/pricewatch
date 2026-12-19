package pl.pricewatch.price;

import org.junit.jupiter.api.Test;
import pl.pricewatch.AbstractIntegrationTest;
import pl.pricewatch.TestScraperConfiguration;
import pl.pricewatch.product.Product;
import pl.pricewatch.scraper.FakePageFetcher;
import pl.pricewatch.store.Store;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class PriceCheckIntegrationTest extends AbstractIntegrationTest {

    private static final String PRICE_CHECKS = "/api/products/{productId}/price-checks";

    @Test
    void shouldCheckPriceAndSaveItInHistory() throws Exception {
        Product product = saveProduct("schema-org-meta.html");

        mockMvc.perform(post(PRICE_CHECKS, product.getId()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.productId").value(product.getId()))
                .andExpect(jsonPath("$.price").value(1599.99))
                .andExpect(jsonPath("$.currency").value("PLN"));

        List<PriceHistory> history = priceHistoryRepository.findByProductIdOrderByCheckedAtDesc(product.getId());
        assertThat(history).hasSize(1);
        assertThat(history.getFirst().getPrice()).isEqualByComparingTo("1599.99");
        assertThat(history.getFirst().getCheckedAt()).isEqualTo(TestScraperConfiguration.NOW);
    }

    @Test
    void shouldReturnUnprocessableContentWhenPageHasNoPrice() throws Exception {
        Product product = saveProduct("no-price.html");

        mockMvc.perform(post(PRICE_CHECKS, product.getId()))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.title").value("Price not found"));

        assertThat(priceHistoryRepository.count()).isZero();
    }

    @Test
    void shouldReturnBadGatewayWhenPageCannotBeFetched() throws Exception {
        Product product = saveProduct("missing-page.html");

        mockMvc.perform(post(PRICE_CHECKS, product.getId()))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.title").value("Store page unavailable"));

        assertThat(priceHistoryRepository.count()).isZero();
    }

    @Test
    void shouldReturnNotFoundWhenProductDoesNotExist() throws Exception {
        mockMvc.perform(post(PRICE_CHECKS, 999_999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Product not found"));
    }

    private Product saveProduct(String pageFileName) {
        Store store = storeRepository.save(new Store("Test shop", FakePageFetcher.BASE_URL));
        return productRepository.save(
                new Product(store, "Test product", FakePageFetcher.BASE_URL + "/" + pageFileName));
    }
}