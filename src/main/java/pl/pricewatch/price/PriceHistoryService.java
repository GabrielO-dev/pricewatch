package pl.pricewatch.price;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.pricewatch.price.dto.PriceHistoryResponse;
import pl.pricewatch.price.dto.ProductPriceHistoryResponse;
import pl.pricewatch.product.Product;
import pl.pricewatch.product.ProductNotFoundException;
import pl.pricewatch.product.ProductRepository;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class PriceHistoryService {

    private final ProductRepository productRepository;
    private final PriceHistoryRepository priceHistoryRepository;
    private final Clock clock;

    public PriceHistoryService(ProductRepository productRepository,
                               PriceHistoryRepository priceHistoryRepository,
                               Clock clock) {
        this.productRepository = productRepository;
        this.priceHistoryRepository = priceHistoryRepository;
        this.clock = clock;
    }

    public ProductPriceHistoryResponse getHistory(Long productId, int days) {
        Product product = productRepository.findWithStoreById(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));

        LocalDateTime from = LocalDateTime.now(clock).minusDays(days);

        List<PriceHistoryResponse> history = priceHistoryRepository
                .findByProductIdAndCheckedAtAfterOrderByCheckedAtDesc(productId, from)
                .stream()
                .map(PriceHistoryResponse::from)
                .toList();

        Optional<PriceHistory> latest = priceHistoryRepository.findFirstByProductIdOrderByCheckedAtDesc(productId);
        BigDecimal lowestPrice = priceHistoryRepository.findLowestPrice(productId).orElse(null);

        return new ProductPriceHistoryResponse(
                product.getId(),
                product.getName(),
                product.getStore().getName(),
                latest.map(PriceHistory::getPrice).orElse(null),
                lowestPrice,
                latest.map(PriceHistory::getCurrency).orElse(null),
                history
        );
    }
}