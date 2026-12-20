package pl.pricewatch.alert;

public class PriceAlertNotFoundException extends RuntimeException {

    public PriceAlertNotFoundException(Long id) {
        super("Price alert with id %d not found".formatted(id));
    }
}