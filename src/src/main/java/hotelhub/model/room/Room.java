package hotelhub.model.room;

import hotelhub.model.Money;

import java.util.Objects;

public abstract class Room {
    private final String number;
    private RoomStatus status;

    protected Room(String number, RoomStatus status) {
        this.number = Objects.requireNonNull(number, "number");
        this.status = Objects.requireNonNull(status, "status");
    }

    /** Room charges for a whole stay, including the services of this room type; no extras. */
    public abstract Money charges(int nights);
    public abstract String typeName();

    public String number() { return number; }
    public RoomStatus status() { return status; }

    public void changeStatus(RoomStatus newStatus) {
        Objects.requireNonNull(newStatus, "status");
        if (!isAllowedStatusChange(status, newStatus)) {
            throw new hotelhub.exception.InvalidRoomStateTransitionException(
                    "Cannot change room " + number + " from " + status + " to " + newStatus);
        }
        this.status = newStatus;
    }

    private static boolean isAllowedStatusChange(RoomStatus from, RoomStatus to) {
        if (from == to) return true;
        return switch (from) {
            case AVAILABLE -> to == RoomStatus.OCCUPIED || to == RoomStatus.MAINTENANCE;
            case OCCUPIED -> to == RoomStatus.DIRTY || to == RoomStatus.AVAILABLE;
            case DIRTY -> to == RoomStatus.AVAILABLE || to == RoomStatus.OCCUPIED;
            case MAINTENANCE -> to == RoomStatus.AVAILABLE;
        };
    }
}
