package pl.pricewatch.scraper;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

class HtmlPriceExtractorTest {

    private final HtmlPriceExtractor extractor = new HtmlPriceExtractor();

    @Test
    void shouldExtractPriceFromSchemaOrgMetaTags() throws IOException {
        assertThat(extractor.extract(readHtml("schema-org-meta.html")))
                .hasValueSatisfying(price -> {
                    assertThat(price.amount()).isEqualByComparingTo("1599.99");
                    assertThat(price.currency()).isEqualTo("PLN");
                });
    }

    @Test
    void shouldExtractPriceFromSchemaOrgElementText() throws IOException {
        assertThat(extractor.extract(readHtml("schema-org-text.html")))
                .hasValueSatisfying(price -> {
                    assertThat(price.amount()).isEqualByComparingTo("1749.00");
                    assertThat(price.currency()).isEqualTo("PLN");
                });
    }

    @Test
    void shouldExtractPriceFromOpenGraphTags() throws IOException {
        assertThat(extractor.extract(readHtml("open-graph.html")))
                .hasValueSatisfying(price -> {
                    assertThat(price.amount()).isEqualByComparingTo("1299.00");
                    assertThat(price.currency()).isEqualTo("PLN");
                });
    }

    @Test
    void shouldReturnEmptyWhenPageHasNoStructuredPrice() throws IOException {
        assertThat(extractor.extract(readHtml("no-price.html"))).isEmpty();
    }

    private String readHtml(String fileName) throws IOException {
        try (InputStream input = getClass().getResourceAsStream("/html/" + fileName)) {
            if (input == null) {
                throw new IllegalStateException("Test file not found: " + fileName);
            }
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}