package pl.pricewatch.price;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pl.pricewatch.price.dto.PriceHistoryResponse;
import pl.pricewatch.price.dto.ProductPriceHistoryResponse;

@Tag(name = "Prices", description = "Price checks and price history")
@RestController
@RequestMapping("/api/products/{productId}")
public class PriceController {

    private final PriceCheckService priceCheckService;
    private final PriceHistoryService priceHistoryService;

    public PriceController(PriceCheckService priceCheckService, PriceHistoryService priceHistoryService) {
        this.priceCheckService = priceCheckService;
        this.priceHistoryService = priceHistoryService;
    }

    @Operation(summary = "Check the current price of a product and save it in price history")
    @PostMapping("/price-checks")
    @ResponseStatus(HttpStatus.CREATED)
    public PriceHistoryResponse checkPrice(@PathVariable Long productId) {
        return priceCheckService.checkPrice(productId);
    }

    @Operation(summary = "Get price history of a product with current and lowest price")
    @GetMapping("/prices")
    public ProductPriceHistoryResponse getHistory(
            @PathVariable Long productId,
            @RequestParam(defaultValue = "30") @Min(1) @Max(365) int days) {
        return priceHistoryService.getHistory(productId, days);
    }
}