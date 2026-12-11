package hotelhub.notification;

import static org.junit.jupiter.api.Assertions.assertEquals;

import hotelhub.model.BookingStatus;
import hotelhub.model.Email;
import hotelhub.model.Guest;
import hotelhub.model.MembershipLevel;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class ObserverDeliveryTest {
    @Test
    void laterListenersReceiveEventEvenWhenEarlierListenerFails() {
        List<String> failures = new ArrayList<>();
        List<String> delivered = new ArrayList<>();
        SimpleBookingEventPublisher publisher = new SimpleBookingEventPublisher(
                failure -> failures.add(failure.getMessage()));
        publisher.subscribe(event -> { throw new IllegalStateException("email output unavailable"); });
        publisher.subscribe(event -> delivered.add(event.bookingId()));

        publisher.publish(new BookingEvent("B-test", BookingStatus.PENDING,
                new Guest("Guest", new Email("guest@example.com"), null, MembershipLevel.REGULAR),
                "101", false));

        assertEquals(List.of("B-test"), delivered);
        assertEquals(List.of("email output unavailable"), failures);
    }
}
