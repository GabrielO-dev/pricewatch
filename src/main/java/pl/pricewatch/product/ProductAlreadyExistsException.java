package pl.pricewatch.product;

public class ProductAlreadyExistsException extends RuntimeException {
    public ProductAlreadyExistsException(String url) {
        super("Product with url " + url + " already exists");
    }
}
