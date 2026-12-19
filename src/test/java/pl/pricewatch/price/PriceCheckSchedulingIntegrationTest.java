package pl.pricewatch.price;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import pl.pricewatch.AbstractIntegrationTest;
import pl.pricewatch.product.Product;
import pl.pricewatch.scraper.FakePageFetcher;
import pl.pricewatch.store.Store;

import static org.assertj.core.api.Assertions.assertThat;

class PriceCheckSchedulingIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private PriceCheckService priceCheckService;

    @Autowired
    private ApplicationContext applicationContext;

    @Test
    void shouldCheckAllActiveProductsAndContinueAfterFailure() {
        Store store = saveStore();
        saveProduct(store, "Monitor", "schema-org-meta.html");
        saveProduct(store, "Headphones", "open-graph.html");
        saveProduct(store, "Broken link", "missing-page.html");

        PriceCheckSummary summary = priceCheckService.checkAllActivePrices();

        assertThat(summary.checked()).isEqualTo(2);
        assertThat(summary.failed()).isEqualTo(1);
        assertThat(summary.total()).isEqualTo(3);
        assertThat(priceHistoryRepository.count()).isEqualTo(2);
    }

    @Test
    void shouldSkipInactiveProducts() {
        Store store = saveStore();
        saveProduct(store, "Active monitor", "schema-org-meta.html");
        Product inactive = new Product(store, "Inactive headphones", FakePageFetcher.BASE_URL + "/open-graph.html");
        inactive.deactivate();
        productRepository.save(inactive);

        PriceCheckSummary summary = priceCheckService.checkAllActivePrices();

        assertThat(summary.checked()).isEqualTo(1);
        assertThat(summary.failed()).isZero();
        assertThat(priceHistoryRepository.count()).isEqualTo(1);
    }

    @Test
    void shouldNotRegisterSchedulerWhenDisabled() {
        assertThat(applicationContext.getBeansOfType(PriceCheckScheduler.class)).isEmpty();
    }

    private Store saveStore() {
        return storeRepository.save(new Store("Test shop", FakePageFetcher.BASE_URL));
    }

    private void saveProduct(Store store, String name, String pageFileName) {
        productRepository.save(new Product(store, name, FakePageFetcher.BASE_URL + "/" + pageFileName));
    }
}