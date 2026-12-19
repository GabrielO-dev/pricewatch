package pl.pricewatch.scraper;

public class PageFetchException extends RuntimeException {

    public PageFetchException(String url, Throwable cause) {
        super("Could not fetch page '" + url + "': " + cause.getMessage(), cause);
    }
}