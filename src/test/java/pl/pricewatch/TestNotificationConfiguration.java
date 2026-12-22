package pl.pricewatch;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import pl.pricewatch.notification.RecordingNotificationSender;

@TestConfiguration(proxyBeanMethods = false)
public class TestNotificationConfiguration {

    @Bean
    @Primary
    RecordingNotificationSender recordingNotificationSender() {
        return new RecordingNotificationSender();
    }
}