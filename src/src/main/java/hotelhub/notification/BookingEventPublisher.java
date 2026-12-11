package hotelhub.notification;

public interface BookingEventPublisher {
    void subscribe(BookingEventListener listener);

    void publish(BookingEvent event);
}
