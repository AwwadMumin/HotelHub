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

    public String number() { return number; }
    public RoomStatus status() { return status; }

    public void changeStatus(RoomStatus newStatus) {
        this.status = Objects.requireNonNull(newStatus, "status");
    }
}
