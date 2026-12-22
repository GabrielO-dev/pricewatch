package pl.pricewatch.notification;

import java.math.BigDecimal;

public record PriceDropNotification(
        String productName,
        String storeName,
        String productUrl,
        BigDecimal currentPrice,
        BigDecimal targetPrice,
        String currency
) {
}