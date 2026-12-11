package hotelhub.booking.state;
import hotelhub.model.Booking;
import hotelhub.model.BookingStatus;
public final class PendingState extends AbstractBookingState {
    public PendingState() { super(BookingStatus.PENDING); }
    @Override public BookingState pay(Booking booking) { return States.CONFIRMED; }
    @Override public void ensureCanPay(Booking booking) { }
    @Override public BookingState cancel(Booking booking) { return States.CANCELLED; }
    @Override public boolean blocksRoomDates() { return false; }
    @Override public boolean canUndoCreation() { return true; }
    @Override public boolean countsTowardOccupancy() { return false; }
}
