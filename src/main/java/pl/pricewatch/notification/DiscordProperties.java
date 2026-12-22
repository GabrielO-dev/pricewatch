package pl.pricewatch.notification;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.time.Duration;

@ConfigurationProperties("pricewatch.notification.discord")
public record DiscordProperties(
        String webhookUrl,
        @DefaultValue("5s") Duration timeout
) {

    public boolean isConfigured() {
        return webhookUrl != null && !webhookUrl.isBlank();
    }
}