package hotelhub.booking.state;
import hotelhub.model.BookingStatus;
public final class NoShowState extends AbstractBookingState {
    public NoShowState() { super(BookingStatus.NO_SHOW); }
    @Override public boolean canUndoNoShow() { return true; }
}
