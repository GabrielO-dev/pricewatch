package pl.pricewatch.price;

public class PriceNotFoundException extends RuntimeException {

    public PriceNotFoundException(String url) {
        super("No price found on page '" + url + "'");
    }
}