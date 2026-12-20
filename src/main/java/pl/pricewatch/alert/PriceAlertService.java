package pl.pricewatch.alert;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.pricewatch.alert.dto.CreatePriceAlertRequest;
import pl.pricewatch.alert.dto.PriceAlertResponse;
import pl.pricewatch.product.Product;
import pl.pricewatch.product.ProductNotFoundException;
import pl.pricewatch.product.ProductRepository;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class PriceAlertService {

    private final PriceAlertRepository priceAlertRepository;
    private final ProductRepository productRepository;

    public PriceAlertService(PriceAlertRepository priceAlertRepository, ProductRepository productRepository) {
        this.priceAlertRepository = priceAlertRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public PriceAlertResponse create(Long productId, CreatePriceAlertRequest request) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));

        if (priceAlertRepository.existsByProductIdAndTargetPriceAndStatus(
                productId, request.targetPrice(), AlertStatus.ACTIVE)) {
            throw new PriceAlertAlreadyExistsException(productId, request.targetPrice());
        }

        PriceAlert alert = priceAlertRepository.save(new PriceAlert(product, request.targetPrice()));
        return PriceAlertResponse.from(alert);
    }

    public List<PriceAlertResponse> findAllForProduct(Long productId) {
        if (!productRepository.existsById(productId)) {
            throw new ProductNotFoundException(productId);
        }
        return priceAlertRepository.findByProductIdOrderByIdDesc(productId).stream()
                .map(PriceAlertResponse::from)
                .toList();
    }

    public PriceAlertResponse findById(Long id) {
        return PriceAlertResponse.from(getAlert(id));
    }

    @Transactional
    public void cancel(Long id) {
        getAlert(id).cancel();
    }

    private PriceAlert getAlert(Long id) {
        return priceAlertRepository.findById(id)
                .orElseThrow(() -> new PriceAlertNotFoundException(id));
    }
}