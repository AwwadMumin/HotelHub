package hotelhub.command;

import hotelhub.exception.NoShowDateException;
import hotelhub.exception.RoomNotAvailableException;
import hotelhub.exception.UndoNotAvailableException;
import hotelhub.model.Booking;
import hotelhub.notification.BookingEvent;
import hotelhub.notification.BookingEventPublisher;
import hotelhub.service.BookingAvailability;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Objects;

/** Marks a confirmed reservation as a no-show on or after its check-in date. */
public final class MarkNoShowCommand implements Command {
    private final Booking booking;
    private final BookingEventPublisher events;
    private final Clock clock;
    private final BookingAvailability availability;

    public MarkNoShowCommand(Booking booking, BookingEventPublisher events, Clock clock,
                             BookingAvailability availability) {
        this.booking = Objects.requireNonNull(booking);
        this.events = Objects.requireNonNull(events);
        this.clock = Objects.requireNonNull(clock);
        this.availability = Objects.requireNonNull(availability);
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
        try {
            availability.ensureAvailable(booking.room(), booking.stay(), booking.id());
        } catch (RoomNotAvailableException exception) {
            throw new UndoNotAvailableException(
                    "Cannot undo the no-show because the room was booked for those dates");
        }
        booking.undoNoShow();
        publish();
    }

    private void publish() {
        events.publish(new BookingEvent(booking.id(), booking.status(), booking.guest(),
                booking.room().number(), booking.needsHousekeeping()));
    }
}
