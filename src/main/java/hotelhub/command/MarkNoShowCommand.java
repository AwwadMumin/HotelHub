package hotelhub.command;

import hotelhub.exception.NoShowDateException;
import hotelhub.model.Booking;
import hotelhub.notification.BookingEvent;
import hotelhub.notification.BookingEventPublisher;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Objects;

/** Marks a confirmed reservation as a no-show on or after its check-in date. */
public final class MarkNoShowCommand implements Command {
    private final Booking booking;
    private final BookingEventPublisher events;
    private final Clock clock;

    public MarkNoShowCommand(Booking booking, BookingEventPublisher events, Clock clock) {
        this.booking = Objects.requireNonNull(booking);
        this.events = Objects.requireNonNull(events);
        this.clock = Objects.requireNonNull(clock);
    }

    @Override
    public String name() {
        return "Mark no-show for booking " + booking.id();
    }

    @Override
    public void execute() {
        if (LocalDate.now(clock).isBefore(booking.stay().checkIn())) {
            throw new NoShowDateException("No-show can only be marked on or after check-in date");
        }
        booking.markNoShow();
        publish();
    }

    @Override
    public void undo() {
        booking.undoLastTransition();
        publish();
    }

    private void publish() {
        events.publish(new BookingEvent(booking.id(), booking.status(), booking.guest(),
                booking.room().number(), booking.needsHousekeeping()));
    }
}
