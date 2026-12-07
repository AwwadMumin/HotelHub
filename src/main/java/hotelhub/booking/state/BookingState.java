package hotelhub.booking.state;

import hotelhub.model.Booking;
import hotelhub.model.BookingStatus;

public interface BookingState {
    void pay(Booking booking);
    void checkIn(Booking booking);
    void checkOut(Booking booking);
    void cancel(Booking booking);
    void markNoShow(Booking booking);
    BookingStatus status();
}
