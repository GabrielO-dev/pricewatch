package pl.pricewatch.store;

public class StoreAlreadyExistsException extends RuntimeException {

    public StoreAlreadyExistsException(String name) {
        super("Store with name '" + name + "' already exists");
    }
}