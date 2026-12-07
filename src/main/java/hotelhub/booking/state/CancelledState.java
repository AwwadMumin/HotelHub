package hotelhub.booking.state;

import hotelhub.model.BookingStatus;

public class CancelledState extends AbstractBookingState {
    @Override
    public BookingStatus status() {
        return BookingStatus.CANCELLED;
    }
}
