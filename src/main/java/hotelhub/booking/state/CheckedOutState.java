package hotelhub.booking.state;
import hotelhub.model.BookingStatus; import hotelhub.model.Money;
public final class CheckedOutState extends AbstractBookingState {
    public CheckedOutState() { super(BookingStatus.CHECKED_OUT); }
    @Override public boolean blocksRoomDates() { return true; }
    @Override public boolean countsTowardOccupancy() { return true; }
    @Override public boolean needsHousekeeping() { return true; }
    @Override public boolean canUndoCheckOut() { return true; }
    @Override public Money revenueContribution(Money total, Money refund) { return total.minus(refund); }
}
