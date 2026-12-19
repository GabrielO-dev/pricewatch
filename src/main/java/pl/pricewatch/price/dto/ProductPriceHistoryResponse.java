package pl.pricewatch.price.dto;

import java.math.BigDecimal;
import java.util.List;

public record ProductPriceHistoryResponse(
        Long productId,
        String productName,
        String storeName,
        BigDecimal currentPrice,
        BigDecimal lowestPrice,
        String currency,
        List<PriceHistoryResponse> history
) {
}