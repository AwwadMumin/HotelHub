package hotelhub.booking.state;

/** Shared state instances; each transition rule lives in its own state class. */
public final class States {
    private States() { }
    public static final BookingState PENDING = new PendingState();
    public static final BookingState CONFIRMED = new ConfirmedState();
    public static final BookingState CHECKED_IN = new CheckedInState();
    public static final BookingState CHECKED_OUT = new CheckedOutState();
    public static final BookingState CANCELLED = new CancelledState();
    public static final BookingState NO_SHOW = new NoShowState();
}
