package hotelhub.booking.state;

import hotelhub.model.Booking;
import hotelhub.model.BookingStatus;

public class PendingState extends AbstractBookingState {
    @Override
    public void pay(Booking booking) {
        booking.transitionTo(new ConfirmedState());
    }

    @Override
    public void cancel(Booking booking) {
        booking.transitionTo(new CancelledState());
    }

    @Override
    public BookingStatus status() {
        return BookingStatus.PENDING;
    }
}
