package hotelhub.booking.state;
import hotelhub.model.Booking; import hotelhub.model.BookingStatus; import hotelhub.model.Money;
public final class ConfirmedState extends AbstractBookingState {
    public ConfirmedState() { super(BookingStatus.CONFIRMED); }
    @Override public BookingState checkIn(Booking booking) { return States.CHECKED_IN; }
    @Override public BookingState cancel(Booking booking) { return States.CANCELLED; }
    @Override public BookingState markNoShow(Booking booking) { return States.NO_SHOW; }
    @Override public boolean cancellationNeedsRefund() { return true; }
    @Override public boolean blocksRoomDates() { return true; }
    @Override public boolean countsTowardOccupancy() { return true; }
    @Override public Money revenueContribution(Money total, Money refund) { return total.minus(refund); }
}
