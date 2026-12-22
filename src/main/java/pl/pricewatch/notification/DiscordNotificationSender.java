package pl.pricewatch.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.util.Map;

@Component
public class DiscordNotificationSender implements NotificationSender {

    private static final Logger log = LoggerFactory.getLogger(DiscordNotificationSender.class);

    private final DiscordProperties properties;
    private final RestClient restClient;

    @Autowired
    public DiscordNotificationSender(DiscordProperties properties) {
        this(properties, RestClient.builder().requestFactory(requestFactory(properties.timeout())));
    }

    DiscordNotificationSender(DiscordProperties properties, RestClient.Builder restClientBuilder) {
        this.properties = properties;
        this.restClient = restClientBuilder.build();
    }

    @Override
    public void send(PriceDropNotification notification) {
        if (!properties.isConfigured()) {
            log.info("Discord webhook is not configured, skipping notification for '{}'", notification.productName());
            return;
        }
        try {
            restClient.post()
                    .uri(properties.webhookUrl())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("content", formatMessage(notification)))
                    .retrieve()
                    .toBodilessEntity();
            log.info("Discord notification sent for '{}'", notification.productName());
        } catch (RestClientException ex) {
            throw new NotificationException("Failed to send Discord notification", ex);
        }
    }

    static String formatMessage(PriceDropNotification notification) {
        return """
                📉 **%s** (%s) is now **%s %s** – your target was %s %s
                %s"""
                .formatted(
                        notification.productName(),
                        notification.storeName(),
                        notification.currentPrice().toPlainString(),
                        notification.currency(),
                        notification.targetPrice().toPlainString(),
                        notification.currency(),
                        notification.productUrl());
    }

    private static String formatAmount(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    private static ClientHttpRequestFactory requestFactory(Duration timeout) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(timeout);
        factory.setReadTimeout(timeout);
        return factory;
    }
}