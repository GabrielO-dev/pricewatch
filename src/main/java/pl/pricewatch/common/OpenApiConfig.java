package pl.pricewatch.common;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI priceWatchOpenApi() {
        return new OpenAPI()
                .info( new Info()
                        .title("PriceWatch API")
                        .version("v0.1")
                        .description("Price monitoring backend for online stores"));
    }
}