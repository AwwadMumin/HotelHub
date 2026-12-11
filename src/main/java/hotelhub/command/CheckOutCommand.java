package hotelhub.command;

import hotelhub.model.Booking;
import hotelhub.model.room.RoomStatus;
import hotelhub.notification.BookingEvent;
import hotelhub.notification.BookingEventPublisher;
import hotelhub.service.HousekeepingService;
import java.util.Objects;

/** Moves a booking to checked out and maintains the room cleaning task. */
public final class CheckOutCommand implements Command {
    private final Booking booking;
    private final HousekeepingService housekeeping;
    private final BookingEventPublisher events;

    public CheckOutCommand(Booking booking, HousekeepingService housekeeping, BookingEventPublisher events) {
        this.booking = Objects.requireNonNull(booking);
        this.housekeeping = Objects.requireNonNull(housekeeping);
        this.events = Objects.requireNonNull(events);
    }

    @Override public String name() { return "Check out booking " + booking.id(); }

    @Override public void execute() {
        booking.checkOut();
        booking.room().changeStatus(RoomStatus.DIRTY);
        housekeeping.addTask(booking.room().number());
        publish();
    }

    @Override public void undo() {
        booking.undoLastTransition();
        booking.room().changeStatus(RoomStatus.OCCUPIED);
        housekeeping.removePendingTask(booking.room().number());
        publish();
    }

    private void publish() {
        events.publish(new BookingEvent(booking.id(), booking.status(), booking.guest(),
                booking.room().number(), booking.needsHousekeeping()));
    }
}
