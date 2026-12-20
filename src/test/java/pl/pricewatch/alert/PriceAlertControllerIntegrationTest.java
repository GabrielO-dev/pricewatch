package pl.pricewatch.alert;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import pl.pricewatch.AbstractIntegrationTest;
import pl.pricewatch.product.Product;
import pl.pricewatch.store.Store;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class PriceAlertControllerIntegrationTest extends AbstractIntegrationTest {

    @Test
    void shouldCreateAlert() throws Exception {
        Product product = saveProduct();

        mockMvc.perform(post("/api/products/{productId}/alerts", product.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"targetPrice": 1399.99}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/alerts/")))
                .andExpect(jsonPath("$.productId").value(product.getId()))
                .andExpect(jsonPath("$.targetPrice").value(1399.99))
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        assertThat(priceAlertRepository.findAll()).hasSize(1);
    }

    @Test
    void shouldReturnBadRequestWhenTargetPriceIsInvalid() throws Exception {
        Product product = saveProduct();

        mockMvc.perform(post("/api/products/{productId}/alerts", product.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"targetPrice": 10.999}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.targetPrice").exists());
    }

    @Test
    void shouldReturnConflictWhenSameActiveAlertExists() throws Exception {
        Product product = saveProduct();
        priceAlertRepository.save(new PriceAlert(product, new BigDecimal("1399.99")));

        mockMvc.perform(post("/api/products/{productId}/alerts", product.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"targetPrice": 1399.99}
                                """))
                .andExpect(status().isConflict());
    }

    @Test
    void shouldReturnNotFoundWhenProductDoesNotExist() throws Exception {
        mockMvc.perform(post("/api/products/{productId}/alerts", 999999)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"targetPrice": 1399.99}
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldListAlertsOfProductNewestFirst() throws Exception {
        Product product = saveProduct();
        PriceAlert older = priceAlertRepository.save(new PriceAlert(product, new BigDecimal("1500.00")));
        PriceAlert newer = priceAlertRepository.save(new PriceAlert(product, new BigDecimal("1399.00")));

        mockMvc.perform(get("/api/products/{productId}/alerts", product.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(newer.getId()))
                .andExpect(jsonPath("$[1].id").value(older.getId()));
    }

    @Test
    void shouldCancelAlert() throws Exception {
        Product product = saveProduct();
        PriceAlert alert = priceAlertRepository.save(new PriceAlert(product, new BigDecimal("1399.00")));

        mockMvc.perform(delete("/api/alerts/{id}", alert.getId()))
                .andExpect(status().isNoContent());

        assertThat(priceAlertRepository.findById(alert.getId()).orElseThrow().getStatus())
                .isEqualTo(AlertStatus.CANCELLED);
    }

    @Test
    void shouldReturnNotFoundWhenAlertDoesNotExist() throws Exception {
        mockMvc.perform(delete("/api/alerts/{id}", 999999))
                .andExpect(status().isNotFound());
    }

    private Product saveProduct() {
        Store store = storeRepository.save(new Store("Test Shop", "https://shop.test"));
        return productRepository.save(new Product(store, "Laptop", "https://shop.test/laptop"));
    }
}