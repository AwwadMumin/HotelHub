package hotelhub.booking.state;

import hotelhub.model.BookingStatus;

public class CheckedOutState extends AbstractBookingState {
    @Override
    public BookingStatus status() {
        return BookingStatus.CHECKED_OUT;
    }
}
