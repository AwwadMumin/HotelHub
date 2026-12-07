package hotelhub.model;

public enum BookingStatus {
    PENDING(true),
    CONFIRMED(true),
    CHECKED_IN(true),
    CHECKED_OUT(true),
    CANCELLED(false),
    NO_SHOW(false);

    private final boolean holdsRoom;

    BookingStatus(boolean holdsRoom) {
        this.holdsRoom = holdsRoom;
    }

    /** Whether a booking in this status still blocks its dates for other bookings. */
    public boolean holdsRoom() {
        return holdsRoom;
    }
}
