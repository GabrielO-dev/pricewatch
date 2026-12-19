package pl.pricewatch.scraper;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class FakePageFetcher implements PageFetcher {

    public static final String BASE_URL = "https://shop.test";

    @Override
    public String fetch(String url) {
        String fileName = url.substring(url.lastIndexOf('/') + 1);
        try (InputStream input = getClass().getResourceAsStream("/html/" + fileName)) {
            if (input == null) {
                throw new PageFetchException(url, new IOException("Simulated HTTP 404"));
            }
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new PageFetchException(url, e);
        }
    }
}