package pl.pricewatch.scraper;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class HtmlPriceExtractor {

    private static final String DEFAULT_CURRENCY = "PLN";

    public Optional<ScrapedPrice> extract(String html) {
        Document document = Jsoup.parse(html);
        return fromSchemaOrg(document)
                .or(() -> fromOpenGraph(document));
    }

    private Optional<ScrapedPrice> fromSchemaOrg(Document document) {
        Element price = document.selectFirst("[itemprop=price]");
        if (price == null) {
            return Optional.empty();
        }
        Element currency = document.selectFirst("[itemprop=priceCurrency]");
        return Optional.of(new ScrapedPrice(
                PriceParser.parse(valueOf(price)),
                currency == null ? DEFAULT_CURRENCY : valueOf(currency).trim().toUpperCase()));
    }

    private Optional<ScrapedPrice> fromOpenGraph(Document document) {
        Element amount = document.selectFirst("meta[property=product:price:amount]");
        if (amount == null) {
            return Optional.empty();
        }
        Element currency = document.selectFirst("meta[property=product:price:currency]");
        return Optional.of(new ScrapedPrice(
                PriceParser.parse(amount.attr("content")),
                currency == null ? DEFAULT_CURRENCY : currency.attr("content").trim().toUpperCase()));
    }

    private String valueOf(Element element) {
        return element.hasAttr("content") ? element.attr("content") : element.text();
    }
}