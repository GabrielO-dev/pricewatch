package pl.pricewatch.store;

public class StoreNotFoundException extends RuntimeException {

    public StoreNotFoundException(Long id) {
        super("Store with id " + id + " not found");
    }
}
