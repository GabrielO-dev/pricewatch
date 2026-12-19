package pl.pricewatch.scraper;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.time.Duration;

@ConfigurationProperties(prefix = "pricewatch.scraper")
public record ScraperProperties(

        @DefaultValue("10s")
        Duration timeout,

        @DefaultValue("PriceWatch/0.2")
        String userAgent
) {
}