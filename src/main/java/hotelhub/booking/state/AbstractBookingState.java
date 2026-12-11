package hotelhub.booking.state;

import hotelhub.exception.InvalidStateTransitionException;
import hotelhub.model.Booking;
import hotelhub.model.BookingStatus;

abstract class AbstractBookingState implements BookingState {
    private final BookingStatus status;
    AbstractBookingState(BookingStatus status) { this.status = status; }
    @Override public BookingStatus status() { return status; }
    protected final void invalid(String action) { throw new InvalidStateTransitionException("Cannot " + action + " booking while it is " + status); }
    @Override public BookingState pay(Booking booking) { invalid("pay"); return this; }
    @Override public void ensureCanPay(Booking booking) { invalid("pay"); }
    @Override public BookingState checkIn(Booking booking) { invalid("check in"); return this; }
    @Override public BookingState checkOut(Booking booking) { invalid("check out"); return this; }
    @Override public BookingState cancel(Booking booking) { invalid("cancel"); return this; }
    @Override public BookingState markNoShow(Booking booking) { invalid("mark no-show"); return this; }
}
