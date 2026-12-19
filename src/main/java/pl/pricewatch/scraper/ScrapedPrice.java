package pl.pricewatch.scraper;

import java.math.BigDecimal;
import java.util.Objects;

public record ScrapedPrice(BigDecimal amount, String currency) {

    public ScrapedPrice {
        Objects.requireNonNull(amount, "amount must not be null");
        Objects.requireNonNull(currency, "currency must not be null");
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("Price must be positive, got " + amount);
        }
        if (!currency.matches("[A-Z]{3}")) {
            throw new IllegalArgumentException("Currency must be a 3-letter ISO code, got '" + currency + "'");
        }
    }
}