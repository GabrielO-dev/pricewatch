package pl.pricewatch.notification;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withNoContent;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;

class DiscordNotificationSenderTest {

    private static final String WEBHOOK_URL = "https://discord.test/api/webhooks/1/token";

    private static final PriceDropNotification NOTIFICATION = new PriceDropNotification(
            "Laptop", "Test Shop", "https://shop.test/laptop",
            new BigDecimal("1299.00"), new BigDecimal("1399.00"), "PLN");

    private final RestClient.Builder builder = RestClient.builder();
    private final MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();

    @Test
    void sendsMessageToWebhook() {
        DiscordNotificationSender sender = senderWithWebhook(WEBHOOK_URL);
        server.expect(requestTo(WEBHOOK_URL))
                .andExpect(method(HttpMethod.POST))
                .andExpect(jsonPath("$.content").value(containsString("**Laptop** (Test Shop)")))
                .andExpect(jsonPath("$.content").value(containsString("1299.00 PLN")))
                .andExpect(jsonPath("$.content").value(containsString("https://shop.test/laptop")))
                .andRespond(withNoContent());

        sender.send(NOTIFICATION);

        server.verify();
    }

    @Test
    void throwsNotificationExceptionWhenDiscordFails() {
        DiscordNotificationSender sender = senderWithWebhook(WEBHOOK_URL);
        server.expect(requestTo(WEBHOOK_URL)).andRespond(withServerError());

        assertThatThrownBy(() -> sender.send(NOTIFICATION))
                .isInstanceOf(NotificationException.class);
    }

    @Test
    void skipsSendingWhenWebhookIsNotConfigured() {
        DiscordNotificationSender sender = senderWithWebhook("");

        sender.send(NOTIFICATION);

        server.verify();
    }

    private DiscordNotificationSender senderWithWebhook(String webhookUrl) {
        return new DiscordNotificationSender(new DiscordProperties(webhookUrl, Duration.ofSeconds(5)), builder);
    }
}