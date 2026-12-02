package pl.pricewatch;

import org.springframework.boot.SpringApplication;

public class TestPricewatchApplication {

    public static void main(String[] args) {
        SpringApplication.from(PricewatchApplication::main).with(TestcontainersConfiguration.class).run(args);
    }

}
