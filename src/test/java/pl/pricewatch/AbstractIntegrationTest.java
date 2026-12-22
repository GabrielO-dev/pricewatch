package pl.pricewatch;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import pl.pricewatch.alert.PriceAlertRepository;
import pl.pricewatch.notification.RecordingNotificationSender;
import pl.pricewatch.price.PriceHistoryRepository;
import pl.pricewatch.product.ProductRepository;
import pl.pricewatch.store.StoreRepository;

@SpringBootTest
@AutoConfigureMockMvc
@Import({TestcontainersConfiguration.class, TestScraperConfiguration.class, TestNotificationConfiguration.class})
@TestPropertySource(properties = "pricewatch.price-check.enabled=false")
public abstract class AbstractIntegrationTest {

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected StoreRepository storeRepository;

    @Autowired
    protected ProductRepository productRepository;

    @Autowired
    protected PriceHistoryRepository priceHistoryRepository;

    @Autowired
    protected PriceAlertRepository priceAlertRepository;

    @Autowired
    protected RecordingNotificationSender notificationSender;

    @BeforeEach
    void cleanDatabase() {
        notificationSender.reset();
        priceAlertRepository.deleteAll();
        priceHistoryRepository.deleteAll();
        productRepository.deleteAll();
        storeRepository.deleteAll();
    }
}