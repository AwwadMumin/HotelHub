package hotelhub.booking.state;
import hotelhub.model.Booking; import hotelhub.model.BookingStatus; import hotelhub.model.Money;
public final class CheckedInState extends AbstractBookingState {
    public CheckedInState() { super(BookingStatus.CHECKED_IN); }
    @Override public BookingState checkOut(Booking booking) { return States.CHECKED_OUT; }
    @Override public boolean blocksRoomDates() { return true; }
    @Override public boolean countsTowardOccupancy() { return true; }
    @Override public boolean canUndoCheckIn() { return true; }
    @Override public Money revenueContribution(Money total, Money refund) { return total.minus(refund); }
}
