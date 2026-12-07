package pl.pricewatch.product.dto;

import pl.pricewatch.product.Product;

import java.time.LocalDateTime;

public record ProductResponse(
        Long id,
        Long storeId,
        String storeName,
        String name,
        String url,
        boolean active,
        LocalDateTime createdAt
) {

    public static ProductResponse from(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getStore().getId(),
                product.getStore().getName(),
                product.getName(),
                product.getUrl(),
                product.isActive(),
                product.getCreatedAt()
        );
    }
}