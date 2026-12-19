package pl.pricewatch.price;

public record PriceCheckSummary(int checked, int failed) {

    public int total() {
        return checked + failed;
    }
}