package hotelhub.command;

import hotelhub.booking.state.BookingState;
import hotelhub.exception.UndoNotAllowedException;
import hotelhub.housekeeping.HousekeepingTasks;
import hotelhub.model.Booking;
import hotelhub.model.BookingStatus;
import hotelhub.model.room.RoomStatus;
import hotelhub.service.BookingService;

public class CheckOutCommand implements Command {
    private final BookingService service;
    private final HousekeepingTasks housekeeping;
    private final Booking booking;
    private BookingState stateBefore;
    private RoomStatus roomBefore;
    private RoomStatus roomAfter;

    public CheckOutCommand(BookingService service, HousekeepingTasks housekeeping, Booking booking) {
        this.service = service;
        this.housekeeping = housekeeping;
        this.booking = booking;
    }

    @Override
    public void execute() {
        BookingState state = booking.state();
        RoomStatus room = booking.room().status();
        service.checkOut(booking);
        stateBefore = state;
        roomBefore = room;
        roomAfter = booking.room().status();
    }

    @Override
    public void undo() {
        if (booking.status() != BookingStatus.CHECKED_OUT || booking.room().status() != roomAfter) {
            throw new UndoNotAllowedException("room " + booking.room().number() + " has changed since check-out");
        }
        housekeeping.removeTaskFor(booking.id());
        booking.transitionTo(stateBefore);
        booking.room().changeStatus(roomBefore);
        service.publish(booking);
    }

    @Override
    public String description() {
        return "check out booking " + booking.id();
    }
}
