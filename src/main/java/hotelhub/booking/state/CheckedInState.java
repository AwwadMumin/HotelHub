package hotelhub.booking.state;

import hotelhub.model.Booking;
import hotelhub.model.BookingStatus;

public class CheckedInState extends AbstractBookingState {
    @Override
    public void checkOut(Booking booking) {
        booking.transitionTo(new CheckedOutState());
    }

    @Override
    public BookingStatus status() {
        return BookingStatus.CHECKED_IN;
    }
}
