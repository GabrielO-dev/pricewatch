package pl.pricewatch.notification;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class RecordingNotificationSender implements NotificationSender {

    private final List<PriceDropNotification> sent = new CopyOnWriteArrayList<>();
    private volatile boolean failing;

    @Override
    public void send(PriceDropNotification notification) {
        if (failing) {
            throw new NotificationException("Simulated Discord failure", null);
        }
        sent.add(notification);
    }

    public List<PriceDropNotification> sent() {
        return List.copyOf(sent);
    }

    public void failing(boolean failing) {
        this.failing = failing;
    }

    public void reset() {
        sent.clear();
        failing = false;
    }
}