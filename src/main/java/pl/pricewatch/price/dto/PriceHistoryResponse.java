package pl.pricewatch.price.dto;

import pl.pricewatch.price.PriceHistory;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PriceHistoryResponse(
        Long id,
        Long productId,
        BigDecimal price,
        String currency,
        LocalDateTime checkedAt
) {

    public static PriceHistoryResponse from(PriceHistory priceHistory) {
        return new PriceHistoryResponse(
                priceHistory.getId(),
                priceHistory.getProduct().getId(),
                priceHistory.getPrice(),
                priceHistory.getCurrency(),
                priceHistory.getCheckedAt()
        );
    }
}