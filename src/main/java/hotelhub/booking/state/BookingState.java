package hotelhub.booking.state;

import hotelhub.model.Booking;
import hotelhub.model.BookingStatus;
import hotelhub.model.Money;

public interface BookingState {
    BookingState pay(Booking booking);
    void ensureCanPay(Booking booking);
    BookingState checkIn(Booking booking);
    BookingState checkOut(Booking booking);
    BookingState cancel(Booking booking);
    BookingState markNoShow(Booking booking);
    BookingStatus status();

    default boolean blocksRoomDates() { return false; }
    default boolean cancellationNeedsRefund() { return false; }
    default boolean canUndoCreation() { return false; }
    default boolean countsTowardOccupancy() { return false; }
    default boolean needsHousekeeping() { return false; }
    default Money revenueContribution(Money total, Money refund) { return Money.ZERO; }
    default boolean canUndoCheckIn() { return false; }
    default boolean canUndoCheckOut() { return false; }
    default boolean canUndoCancellation() { return false; }
    default boolean canUndoNoShow() { return false; }
}
