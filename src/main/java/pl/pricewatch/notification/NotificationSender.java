package pl.pricewatch.notification;

public interface NotificationSender {

    void send(PriceDropNotification notification);
}