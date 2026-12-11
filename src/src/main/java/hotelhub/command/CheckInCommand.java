package hotelhub.command;

import hotelhub.model.Booking;
import hotelhub.model.room.RoomStatus;
import hotelhub.exception.CheckInDateException;
import hotelhub.exception.RoomNotReadyException;
import hotelhub.notification.BookingEvent;
import hotelhub.notification.BookingEventPublisher;
import java.util.Objects;
import java.time.Clock;
import java.time.LocalDate;

/** Moves a confirmed booking into and out of the checked-in state. */
public final class CheckInCommand implements Command {
    private final Booking booking;
    private final BookingEventPublisher events;
    private final Clock clock;

    public CheckInCommand(Booking booking, BookingEventPublisher events, Clock clock) {
        this.booking = Objects.requireNonNull(booking);
        this.events = Objects.requireNonNull(events);
        this.clock = Objects.requireNonNull(clock);
    }

    @Override public String name() { return "Check in booking " + booking.id(); }

    @Override public void execute() {
        if (!LocalDate.now(clock).equals(booking.stay().checkIn())) {
            throw new CheckInDateException("Check-in is only allowed on the check-in date");
        }
        if (!booking.room().status().isReadyForCheckIn()) {
            throw new RoomNotReadyException("Room is not clean and ready");
        }
        booking.checkIn();
        booking.room().changeStatus(RoomStatus.OCCUPIED);
        publish();
    }

    @Override public void undo() {
        booking.undoLastTransition();
        booking.room().changeStatus(RoomStatus.AVAILABLE);
        publish();
    }

    private void publish() {
        events.publish(new BookingEvent(booking.id(), booking.status(), booking.guest(),
                booking.room().number(), booking.needsHousekeeping()));
    }
}
