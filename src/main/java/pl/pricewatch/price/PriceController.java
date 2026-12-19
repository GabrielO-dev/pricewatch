package pl.pricewatch.price;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pl.pricewatch.price.dto.PriceHistoryResponse;

@Tag(name = "Prices", description = "Price checks and price history")
@RestController
@RequestMapping("/api/products/{productId}/price-checks")
public class PriceController {

    private final PriceCheckService priceCheckService;

    public PriceController(PriceCheckService priceCheckService) {
        this.priceCheckService = priceCheckService;
    }

    @Operation(summary = "Check the current price of a product and save it in price history")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PriceHistoryResponse checkPrice(@PathVariable Long productId) {
        return priceCheckService.checkPrice(productId);
    }
}