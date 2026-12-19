package pl.pricewatch;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import pl.pricewatch.scraper.FakePageFetcher;
import pl.pricewatch.scraper.PageFetcher;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

@TestConfiguration(proxyBeanMethods = false)
public class TestScraperConfiguration {

    public static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 19, 12, 0);

    @Bean
    @Primary
    PageFetcher fakePageFetcher() {
        return new FakePageFetcher();
    }

    @Bean
    @Primary
    Clock fixedClock() {
        Instant instant = NOW.toInstant(ZoneOffset.UTC);
        return Clock.fixed(instant, ZoneOffset.UTC);
    }
}