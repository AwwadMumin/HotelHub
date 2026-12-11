package hotelhub.booking.state;
import hotelhub.model.BookingStatus; import hotelhub.model.Money;
public final class CancelledState extends AbstractBookingState {
    public CancelledState() { super(BookingStatus.CANCELLED); }
    @Override public boolean canUndoCancellation() { return true; }
    @Override public Money revenueContribution(Money total, Money refund) { return Money.ZERO.minus(refund); }
}
