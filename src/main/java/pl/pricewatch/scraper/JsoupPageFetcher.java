package pl.pricewatch.scraper;

import org.jsoup.Jsoup;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class JsoupPageFetcher implements PageFetcher {

    private static final Logger log = LoggerFactory.getLogger(JsoupPageFetcher.class);

    private final ScraperProperties properties;

    public JsoupPageFetcher(ScraperProperties properties) {
        this.properties = properties;
        log.info("Page fetcher configured: timeout={}, userAgent='{}'",
                properties.timeout(), properties.userAgent());
    }

    @Override
    public String fetch(String url) {
        log.debug("Fetching page {}", url);
        try {
            return Jsoup.connect(url)
                    .userAgent(properties.userAgent())
                    .timeout((int) properties.timeout().toMillis())
                    .get()
                    .outerHtml();
        } catch (IOException e) {
            throw new PageFetchException(url, e);
        }
    }
}