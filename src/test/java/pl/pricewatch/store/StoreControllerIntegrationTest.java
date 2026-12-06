package pl.pricewatch.store;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import pl.pricewatch.TestcontainersConfiguration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class StoreControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private StoreRepository storeRepository;

    @BeforeEach
    void cleanDatabase() {
        storeRepository.deleteAll();
    }

    @Test
    void shouldCreateStore() throws Exception {
        mockMvc.perform(post("/api/stores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "x-kom", "baseUrl": "https://www.x-kom.pl"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("x-kom"))
                .andExpect(jsonPath("$.baseUrl").value("https://www.x-kom.pl"))
                .andExpect(jsonPath("$.createdAt").exists());

        assertThat(storeRepository.count()).isEqualTo(1);
    }

    @Test
    void shouldListAllStores() throws Exception {
        storeRepository.save(new Store("x-kom", "https://www.x-kom.pl"));
        storeRepository.save(new Store("Morele", "https://www.morele.net"));

        mockMvc.perform(get("/api/stores"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void shouldReturnStoreById() throws Exception {
        Store store = storeRepository.save(new Store("x-kom", "https://www.x-kom.pl"));

        mockMvc.perform(get("/api/stores/{id}", store.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(store.getId()))
                .andExpect(jsonPath("$.name").value("x-kom"));
    }

    @Test
    void shouldReturnConflictWhenStoreNameAlreadyExists() throws Exception {
        storeRepository.save(new Store("x-kom", "https://www.x-kom.pl"));

        mockMvc.perform(post("/api/stores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "X-KOM", "baseUrl": "https://www.x-kom.pl"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Store already exists"));

        assertThat(storeRepository.count()).isEqualTo(1);
    }

    @Test
    void shouldReturnNotFoundWhenStoreDoesNotExist() throws Exception {
        mockMvc.perform(get("/api/stores/{id}", 999_999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.title").value("Store not found"));
    }

    @Test
    void shouldReturnBadRequestWhenPayloadIsInvalid() throws Exception {
        mockMvc.perform(post("/api/stores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "", "baseUrl": "not-a-url"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation failed"))
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.baseUrl").exists());

        assertThat(storeRepository.count()).isZero();
    }
}