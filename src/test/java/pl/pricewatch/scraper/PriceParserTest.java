package pl.pricewatch.scraper;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PriceParserTest {

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource(delimiter = '|', textBlock = """
            1599.99          | 1599.99
            1599,99          | 1599.99
            1 599,99 zł      | 1599.99
            1.599,99 €       | 1599.99
            1,599.99         | 1599.99
            1 599            | 1599.00
            1.599            | 1599.00
            1,599            | 1599.00
            99,9             | 99.90
            PLN 49.5         | 49.50
            2 999,00 PLN     | 2999.00
            """)
    void shouldParsePriceText(String rawText, String expected) {
        BigDecimal result = PriceParser.parse(rawText);

        assertThat(result).isEqualByComparingTo(expected);
        assertThat(result.scale()).isEqualTo(2);
    }

    @Test
    void shouldRejectTextWithoutDigits() {
        assertThatThrownBy(() -> PriceParser.parse("call us"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("No digits");
    }

    @Test
    void shouldRejectBlankText() {
        assertThatThrownBy(() -> PriceParser.parse("   "))
                .isInstanceOf(IllegalArgumentException.class);
    }
}