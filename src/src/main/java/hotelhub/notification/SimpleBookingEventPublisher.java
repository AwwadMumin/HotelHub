package hotelhub.notification;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
public final class SimpleBookingEventPublisher implements BookingEventPublisher {
    private final List<BookingEventListener> listeners = new ArrayList<>();
    private final Consumer<RuntimeException> failureHandler;

    public SimpleBookingEventPublisher() {
        this(exception -> System.err.println("Booking event listener failed: " + exception.getMessage()));
    }

    public SimpleBookingEventPublisher(Consumer<RuntimeException> failureHandler) {
        this.failureHandler = Objects.requireNonNull(failureHandler);
    }

    @Override public void subscribe(BookingEventListener listener) {
        listeners.add(Objects.requireNonNull(listener));
    }

    @Override public void publish(BookingEvent event) {
        for (BookingEventListener listener : List.copyOf(listeners)) {
            try {
                listener.onEvent(event);
            } catch (RuntimeException failure) {
                try {
                    failureHandler.accept(failure);
                } catch (RuntimeException handlerFailure) {
                    failure.addSuppressed(handlerFailure);
                    System.err.println("Booking event error handler failed: " + handlerFailure.getMessage());
                }
            }
        }
    }
}
