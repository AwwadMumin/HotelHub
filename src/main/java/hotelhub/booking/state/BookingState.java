package hotelhub.booking.state;

import hotelhub.model.Booking;
import hotelhub.model.BookingStatus;

import java.time.LocalDate;

public interface BookingState {
    void pay(Booking booking);
    void checkIn(Booking booking, LocalDate today);
    void checkOut(Booking booking);
    void cancel(Booking booking);
    void markNoShow(Booking booking, LocalDate today);
    BookingStatus status();
}
