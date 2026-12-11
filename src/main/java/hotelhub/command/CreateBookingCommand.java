package hotelhub.command;

import hotelhub.exception.BookingCannotBeRemovedException;
import hotelhub.model.Booking;
import hotelhub.notification.BookingEvent;
import hotelhub.notification.BookingEventPublisher;
import hotelhub.repository.BookingRepository;
import java.util.Objects;

/** Owns the persistence and reversal behavior for creating a booking. */
public final class CreateBookingCommand implements Command {
    private final Booking booking;
    private final BookingRepository bookings;
    private final BookingEventPublisher events;

    public CreateBookingCommand(Booking booking, BookingRepository bookings, BookingEventPublisher events) {
        this.booking = Objects.requireNonNull(booking);
        this.bookings = Objects.requireNonNull(bookings);
        this.events = Objects.requireNonNull(events);
    }
    @Override public String name() { return "Create booking " + booking.id(); }
    @Override public void execute() { bookings.save(booking); publish(); }
    @Override public void undo() {
        if (!booking.canUndoCreation()) throw new BookingCannotBeRemovedException("A booking with payment or later activity cannot be removed; cancel it instead");
        bookings.remove(booking.id());
    }
    private void publish() { events.publish(new BookingEvent(booking.id(), booking.status(), booking.guest(), booking.room().number(), booking.needsHousekeeping())); }
}
