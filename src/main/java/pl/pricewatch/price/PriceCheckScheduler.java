package pl.pricewatch.price;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "pricewatch.price-check.enabled", havingValue = "true", matchIfMissing = true)
public class PriceCheckScheduler {

    private final PriceCheckService priceCheckService;

    public PriceCheckScheduler(PriceCheckService priceCheckService) {
        this.priceCheckService = priceCheckService;
    }

    @Scheduled(cron = "${pricewatch.price-check.cron}")
    public void checkAllPrices() {
        priceCheckService.checkAllActivePrices();
    }
}