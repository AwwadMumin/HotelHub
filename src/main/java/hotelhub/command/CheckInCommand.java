package hotelhub.command;

import hotelhub.booking.state.BookingState;
import hotelhub.exception.UndoNotAllowedException;
import hotelhub.model.Booking;
import hotelhub.model.BookingStatus;
import hotelhub.model.room.RoomStatus;
import hotelhub.service.BookingService;

public class CheckInCommand implements Command {
    private final BookingService service;
    private final Booking booking;
    private BookingState stateBefore;
    private RoomStatus roomBefore;

    public CheckInCommand(BookingService service, Booking booking) {
        this.service = service;
        this.booking = booking;
    }

    @Override
    public void execute() {
        BookingState state = booking.state();
        RoomStatus room = booking.room().status();
        service.checkIn(booking);
        stateBefore = state;
        roomBefore = room;
    }

    @Override
    public void undo() {
        if (booking.status() != BookingStatus.CHECKED_IN) {
            throw new UndoNotAllowedException("booking " + booking.id() + " is now " + booking.status());
        }
        booking.transitionTo(stateBefore);
        booking.room().changeStatus(roomBefore);
        service.publish(booking);
    }

    @Override
    public String description() {
        return "check in booking " + booking.id();
    }
}
