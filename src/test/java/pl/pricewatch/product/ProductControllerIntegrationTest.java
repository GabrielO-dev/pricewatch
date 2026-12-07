package pl.pricewatch.product;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import pl.pricewatch.AbstractIntegrationTest;
import pl.pricewatch.store.Store;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ProductControllerIntegrationTest extends AbstractIntegrationTest {

    private static final String PRODUCT_URL = "https://www.x-kom.pl/p/1234-monitor-dell.html";

    @Test
    void shouldCreateProduct() throws Exception {
        Store store = saveStore();

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"storeId": %d, "name": "Monitor Dell", "url": "%s"}
                                """.formatted(store.getId(), PRODUCT_URL)))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.storeId").value(store.getId()))
                .andExpect(jsonPath("$.storeName").value("x-kom"))
                .andExpect(jsonPath("$.name").value("Monitor Dell"))
                .andExpect(jsonPath("$.url").value(PRODUCT_URL))
                .andExpect(jsonPath("$.active").value(true));

        assertThat(productRepository.count()).isEqualTo(1);
    }

    @Test
    void shouldReturnNotFoundWhenStoreDoesNotExist() throws Exception {
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"storeId": 999999, "name": "Monitor Dell", "url": "%s"}
                                """.formatted(PRODUCT_URL)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Store not found"));

        assertThat(productRepository.count()).isZero();
    }

    @Test
    void shouldReturnBadRequestWhenUrlDoesNotBelongToStore() throws Exception {
        Store store = saveStore();

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"storeId": %d, "name": "Monitor Dell", "url": "https://www.morele.net/monitor"}
                                """.formatted(store.getId())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Invalid product URL"));

        assertThat(productRepository.count()).isZero();
    }

    @Test
    void shouldReturnConflictWhenProductUrlAlreadyExists() throws Exception {
        Store store = saveStore();
        productRepository.save(new Product(store, "Monitor Dell", PRODUCT_URL));

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"storeId": %d, "name": "Monitor Dell", "url": "%s"}
                                """.formatted(store.getId(), PRODUCT_URL)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Product already exists"));

        assertThat(productRepository.count()).isEqualTo(1);
    }

    @Test
    void shouldListOnlyActiveProducts() throws Exception {
        Store store = saveStore();
        productRepository.save(new Product(store, "Monitor Dell", PRODUCT_URL));
        Product inactive = new Product(store, "Keychron K2", "https://www.x-kom.pl/p/5678-keychron.html");
        inactive.deactivate();
        productRepository.save(inactive);

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name").value("Monitor Dell"));
    }

    @Test
    void shouldDeactivateProduct() throws Exception {
        Store store = saveStore();
        Product product = productRepository.save(new Product(store, "Monitor Dell", PRODUCT_URL));

        mockMvc.perform(delete("/api/products/{id}", product.getId()))
                .andExpect(status().isNoContent());

        Product reloaded = productRepository.findById(product.getId()).orElseThrow();
        assertThat(reloaded.isActive()).isFalse();
    }

    @Test
    void shouldReturnNotFoundWhenProductDoesNotExist() throws Exception {
        mockMvc.perform(get("/api/products/{id}", 999_999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Product not found"));
    }

    private Store saveStore() {
        return storeRepository.save(new Store("x-kom", "https://www.x-kom.pl"));
    }
}