package pl.pricewatch.alert;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pl.pricewatch.alert.dto.CreatePriceAlertRequest;
import pl.pricewatch.alert.dto.PriceAlertResponse;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "Price alerts", description = "Notify when a product price drops to a target")
public class PriceAlertController {

    private final PriceAlertService priceAlertService;

    public PriceAlertController(PriceAlertService priceAlertService) {
        this.priceAlertService = priceAlertService;
    }

    @PostMapping("/products/{productId}/alerts")
    @Operation(summary = "Create a price alert for a product")
    public ResponseEntity<PriceAlertResponse> create(@PathVariable Long productId,
                                                     @Valid @RequestBody CreatePriceAlertRequest request) {
        PriceAlertResponse created = priceAlertService.create(productId, request);
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/alerts/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping("/products/{productId}/alerts")
    @Operation(summary = "List price alerts of a product, newest first")
    public List<PriceAlertResponse> findAllForProduct(@PathVariable Long productId) {
        return priceAlertService.findAllForProduct(productId);
    }

    @GetMapping("/alerts/{id}")
    @Operation(summary = "Get a price alert")
    public PriceAlertResponse findById(@PathVariable Long id) {
        return priceAlertService.findById(id);
    }

    @DeleteMapping("/alerts/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Cancel a price alert")
    public void cancel(@PathVariable Long id) {
        priceAlertService.cancel(id);
    }
}