package pl.pricewatch.price;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import pl.pricewatch.price.dto.PriceHistoryResponse;
import pl.pricewatch.product.Product;
import pl.pricewatch.product.ProductNotFoundException;
import pl.pricewatch.product.ProductRepository;
import pl.pricewatch.scraper.HtmlPriceExtractor;
import pl.pricewatch.scraper.PageFetcher;
import pl.pricewatch.scraper.ScrapedPrice;

import java.time.Clock;
import java.time.LocalDateTime;

@Service
public class PriceCheckService {

    private static final Logger log = LoggerFactory.getLogger(PriceCheckService.class);

    private final ProductRepository productRepository;
    private final PriceHistoryRepository priceHistoryRepository;
    private final PageFetcher pageFetcher;
    private final HtmlPriceExtractor priceExtractor;
    private final Clock clock;

    public PriceCheckService(ProductRepository productRepository,
                             PriceHistoryRepository priceHistoryRepository,
                             PageFetcher pageFetcher,
                             HtmlPriceExtractor priceExtractor,
                             Clock clock) {
        this.productRepository = productRepository;
        this.priceHistoryRepository = priceHistoryRepository;
        this.pageFetcher = pageFetcher;
        this.priceExtractor = priceExtractor;
        this.clock = clock;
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

        return PriceHistoryResponse.from(saved);
    }
}