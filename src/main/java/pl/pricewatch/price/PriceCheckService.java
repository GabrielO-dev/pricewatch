package pl.pricewatch.price;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import pl.pricewatch.alert.PriceAlertEvaluator;
import pl.pricewatch.price.dto.PriceHistoryResponse;
import pl.pricewatch.product.Product;
import pl.pricewatch.product.ProductNotFoundException;
import pl.pricewatch.product.ProductRepository;
import pl.pricewatch.scraper.HtmlPriceExtractor;
import pl.pricewatch.scraper.PageFetcher;
import pl.pricewatch.scraper.ScrapedPrice;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PriceCheckService {

    private static final Logger log = LoggerFactory.getLogger(PriceCheckService.class);

    private final ProductRepository productRepository;
    private final PriceHistoryRepository priceHistoryRepository;
    private final PageFetcher pageFetcher;
    private final HtmlPriceExtractor priceExtractor;
    private final Clock clock;
    private final PriceAlertEvaluator priceAlertEvaluator;

    public PriceCheckService(ProductRepository productRepository,
                             PriceHistoryRepository priceHistoryRepository,
                             PageFetcher pageFetcher,
                             HtmlPriceExtractor priceExtractor,
                             Clock clock,
                             PriceAlertEvaluator priceAlertEvaluator) {
        this.productRepository = productRepository;
        this.priceHistoryRepository = priceHistoryRepository;
        this.pageFetcher = pageFetcher;
        this.priceExtractor = priceExtractor;
        this.clock = clock;
        this.priceAlertEvaluator = priceAlertEvaluator;
    }

    public PriceHistoryResponse checkPrice(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));

        String html = pageFetcher.fetch(product.getUrl());

        ScrapedPrice scraped = priceExtractor.extract(html)
                .orElseThrow(() -> new PriceNotFoundException(product.getUrl()));

        PriceHistory saved = priceHistoryRepository.save(new PriceHistory(
                product,
                scraped.amount(),
                scraped.currency(),
                LocalDateTime.now(clock)));

        log.info("Price checked for product {} ({}): {} {}",
                product.getId(), product.getName(), scraped.amount(), scraped.currency());

        priceAlertEvaluator.evaluate(product.getId(), saved.getPrice(), saved.getCurrency());

        return PriceHistoryResponse.from(saved);
    }

    public PriceCheckSummary checkAllActivePrices() {
        List<Product> products = productRepository.findAllByActiveTrue();
        log.info("Scheduled price check started for {} active products", products.size());

        int checked = 0;
        int failed = 0;
        for (Product product : products) {
            try {
                checkPrice(product.getId());
                checked++;
            } catch (RuntimeException e) {
                failed++;
                log.warn("Price check failed for product {} ({}): {}",
                        product.getId(), product.getName(), e.getMessage());
            }
        }

        PriceCheckSummary summary = new PriceCheckSummary(checked, failed);
        log.info("Scheduled price check finished: {} checked, {} failed", summary.checked(), summary.failed());
        return summary;
    }
}