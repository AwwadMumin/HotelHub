package hotelhub.booking.state;

import hotelhub.model.BookingStatus;

public class NoShowState extends AbstractBookingState {
    @Override
    public BookingStatus status() {
        return BookingStatus.NO_SHOW;
    }
}
