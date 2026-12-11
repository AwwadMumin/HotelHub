package hotelhub.model.room;

import java.util.Set;

public enum RoomStatus {
    AVAILABLE(true, true, "OCCUPIED", "MAINTENANCE"),
    OCCUPIED(true, false, "DIRTY", "AVAILABLE"),
    DIRTY(true, false, "AVAILABLE", "OCCUPIED"),
    MAINTENANCE(false, false, "AVAILABLE");

    private final boolean bookable;
    private final boolean readyForCheckIn;
    private final Set<String> allowedNext;

    RoomStatus(boolean bookable, boolean readyForCheckIn, String... allowedNext) {
        this.bookable = bookable;
        this.readyForCheckIn = readyForCheckIn;
        this.allowedNext = Set.of(allowedNext);
    }

    public boolean isBookable() { return bookable; }
    public boolean isReadyForCheckIn() { return readyForCheckIn; }
    public boolean allowsTransitionTo(RoomStatus next) {
        return this == next || allowedNext.contains(next.name());
    }
}
