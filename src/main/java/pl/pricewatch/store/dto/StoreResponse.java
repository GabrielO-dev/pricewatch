package pl.pricewatch.store.dto;

import pl.pricewatch.store.Store;

import java.time.LocalDateTime;

public record StoreResponse(
        Long id,
        String name,
        String baseUrl,
        LocalDateTime createdAt
) {

    public static StoreResponse from(Store store) {
        return new StoreResponse(
                store.getId(),
                store.getName(),
                store.getBaseUrl(),
                store.getCreatedAt()
        );
    }
}
