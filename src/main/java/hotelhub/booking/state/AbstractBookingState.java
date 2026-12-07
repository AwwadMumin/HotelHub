package hotelhub.booking.state;

import hotelhub.exception.InvalidStateTransitionException;
import hotelhub.model.Booking;

import java.time.LocalDate;

/** Rejects every action; each state overrides only the actions it allows. */
abstract class AbstractBookingState implements BookingState {
    @Override
    public void pay(Booking booking) {
        throw rejected("pay");
    }

    @Override
    public void checkIn(Booking booking, LocalDate today) {
        throw rejected("check in");
    }

    @Override
    public void checkOut(Booking booking) {
        throw rejected("check out");
    }

    @Override
    public void cancel(Booking booking) {
        throw rejected("cancel");
    }

    @Override
    public void markNoShow(Booking booking, LocalDate today) {
        throw rejected("mark as no-show");
    }

    private InvalidStateTransitionException rejected(String action) {
        return new InvalidStateTransitionException(status(), action);
    }
}
