package pl.pricewatch.product;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.pricewatch.product.dto.CreateProductRequest;
import pl.pricewatch.product.dto.ProductResponse;
import pl.pricewatch.store.Store;
import pl.pricewatch.store.StoreNotFoundException;
import pl.pricewatch.store.StoreRepository;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;
    private final StoreRepository storeRepository;

    public ProductService(ProductRepository productRepository, StoreRepository storeRepository) {
        this.productRepository = productRepository;
        this.storeRepository = storeRepository;
    }

    @Transactional
    public ProductResponse create(CreateProductRequest request) {
        Store store = storeRepository.findById(request.storeId())
                .orElseThrow(() -> new StoreNotFoundException(request.storeId()));

        if (!request.url().startsWith(store.getBaseUrl())) {
            throw new InvalidProductUrlException(request.url(), store.getBaseUrl());
        }
        if (productRepository.existsByUrl(request.url())) {
            throw new ProductAlreadyExistsException(request.url());
        }

        Product product = productRepository.save(new Product(store, request.name(), request.url()));
        return ProductResponse.from(product);
    }

    public List<ProductResponse> findAllActive() {
        return productRepository.findAllByActiveTrue().stream()
                .map(ProductResponse::from)
                .toList();
    }

    public ProductResponse findById(Long id) {
        return productRepository.findWithStoreById(id)
                .map(ProductResponse::from)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    @Transactional
    public void deactivate(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
        product.deactivate();
    }
}