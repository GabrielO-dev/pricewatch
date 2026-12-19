package pl.pricewatch.scraper;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class PriceParser {

    private PriceParser() {
    }

    public static BigDecimal parse(String rawText) {
        if (rawText == null || rawText.isBlank()) {
            throw new IllegalArgumentException("Price text is empty");
        }

        String cleaned = rawText.replaceAll("[^0-9,.]", "");
        if (!cleaned.matches(".*\\d.*")) {
            throw new IllegalArgumentException("No digits in price text: '" + rawText + "'");
        }

        int separatorIndex = Math.max(cleaned.lastIndexOf(','), cleaned.lastIndexOf('.'));
        if (separatorIndex == -1) {
            return new BigDecimal(cleaned).setScale(2, RoundingMode.HALF_UP);
        }

        String integerPart = cleaned.substring(0, separatorIndex).replaceAll("[,.]", "");
        String fractionPart = cleaned.substring(separatorIndex + 1);

        String normalized = fractionPart.length() == 3
                ? integerPart + fractionPart
                : integerPart + "." + fractionPart;

        return new BigDecimal(normalized).setScale(2, RoundingMode.HALF_UP);
    }
}