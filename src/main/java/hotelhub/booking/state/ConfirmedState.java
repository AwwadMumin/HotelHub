package hotelhub.booking.state;

import hotelhub.exception.InvalidStateTransitionException;
import hotelhub.model.Booking;
import hotelhub.model.BookingStatus;
import hotelhub.model.room.Room;
import hotelhub.model.room.RoomStatus;

import java.time.LocalDate;

public class ConfirmedState extends AbstractBookingState {
    @Override
    public void checkIn(Booking booking, LocalDate today) {
        LocalDate checkIn = booking.stay().checkIn();
        if (!today.equals(checkIn)) {
            throw new InvalidStateTransitionException("check-in is only possible on " + checkIn);
        }
        Room room = booking.room();
        if (!room.status().isReadyForCheckIn()) {
            throw new InvalidStateTransitionException(
                    "room " + room.number() + " is " + room.status() + " and cannot be checked into");
        }
        room.changeStatus(RoomStatus.OCCUPIED);
        booking.transitionTo(new CheckedInState());
    }

    @Override
    public void cancel(Booking booking) {
        booking.transitionTo(new CancelledState());
    }

    @Override
    public void markNoShow(Booking booking, LocalDate today) {
        if (today.isBefore(booking.stay().checkIn())) {
            throw new InvalidStateTransitionException(
                    "no-show cannot be marked before " + booking.stay().checkIn());
        }
        booking.transitionTo(new NoShowState());
    }

    @Override
    public BookingStatus status() {
        return BookingStatus.CONFIRMED;
    }
}
