package pl.pricewatch.alert;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import pl.pricewatch.notification.NotificationException;
import pl.pricewatch.notification.NotificationSender;
import pl.pricewatch.notification.PriceDropNotification;
import pl.pricewatch.product.Product;
import pl.pricewatch.product.ProductNotFoundException;
import pl.pricewatch.product.ProductRepository;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PriceAlertEvaluator {

    private static final Logger log = LoggerFactory.getLogger(PriceAlertEvaluator.class);

    private final PriceAlertRepository priceAlertRepository;
    private final ProductRepository productRepository;
    private final NotificationSender notificationSender;
    private final Clock clock;

    public PriceAlertEvaluator(PriceAlertRepository priceAlertRepository,
                               ProductRepository productRepository,
                               NotificationSender notificationSender,
                               Clock clock) {
        this.priceAlertRepository = priceAlertRepository;
        this.productRepository = productRepository;
        this.notificationSender = notificationSender;
        this.clock = clock;
    }

    public int evaluate(Long productId, BigDecimal currentPrice, String currency) {
        List<PriceAlert> satisfiedAlerts = priceAlertRepository
                .findByProductIdAndStatus(productId, AlertStatus.ACTIVE).stream()
                .filter(alert -> alert.isSatisfiedBy(currentPrice))
                .toList();

        if (satisfiedAlerts.isEmpty()) {
            return 0;
        }

        Product product = productRepository.findWithStoreById(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));

        int triggered = 0;
        for (PriceAlert alert : satisfiedAlerts) {
            try {
                notificationSender.send(new PriceDropNotification(
                        product.getName(),
                        product.getStore().getName(),
                        product.getUrl(),
                        currentPrice,
                        alert.getTargetPrice(),
                        currency));
                alert.markTriggered(LocalDateTime.now(clock));
                priceAlertRepository.save(alert);
                triggered++;
                log.info("Price alert {} triggered for product {} at {} {}",
                        alert.getId(), productId, currentPrice.toPlainString(), currency);
            } catch (NotificationException ex) {
                log.warn("Notification for price alert {} failed, will retry on next check: {}",
                        alert.getId(), ex.getMessage());
            }
        }
        return triggered;
    }
}