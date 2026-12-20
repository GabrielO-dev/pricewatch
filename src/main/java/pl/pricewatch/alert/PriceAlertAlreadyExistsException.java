package pl.pricewatch.alert;

import java.math.BigDecimal;

public class PriceAlertAlreadyExistsException extends RuntimeException {

    public PriceAlertAlreadyExistsException(Long productId, BigDecimal targetPrice) {
        super("Active alert with target price %s already exists for product %d"
                .formatted(targetPrice.toPlainString(), productId));
    }
}