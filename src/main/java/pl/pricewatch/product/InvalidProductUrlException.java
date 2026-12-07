package pl.pricewatch.product;

public class InvalidProductUrlException extends RuntimeException {
    public InvalidProductUrlException(String url, String storeBaseUrl) {
        super("Product url " + url + " does not belong to store " + storeBaseUrl);
    }
}
