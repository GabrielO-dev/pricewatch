package pl.pricewatch.alert.dto;

import pl.pricewatch.alert.AlertStatus;
import pl.pricewatch.alert.PriceAlert;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PriceAlertResponse(
        Long id,
        Long productId,
        BigDecimal targetPrice,
        AlertStatus status,
        LocalDateTime triggeredAt,
        LocalDateTime createdAt
) {

    public static PriceAlertResponse from(PriceAlert alert) {
        return new PriceAlertResponse(
                alert.getId(),
                alert.getProduct().getId(),
                alert.getTargetPrice(),
                alert.getStatus(),
                alert.getTriggeredAt(),
                alert.getCreatedAt()
        );
    }
}