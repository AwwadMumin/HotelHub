package hotelhub.housekeeping;

import java.util.Objects;

/** A room-cleaning task with an explicit lifecycle. */
public final class HousekeepingTask {
    public enum Status { PENDING, COMPLETED }
    private final String roomNumber;
    private Status status = Status.PENDING;
    public HousekeepingTask(String roomNumber) { this.roomNumber = Objects.requireNonNull(roomNumber); }
    public String roomNumber() { return roomNumber; }
    public Status status() { return status; }
    public boolean isPending() { return status == Status.PENDING; }
    public void complete() { status = Status.COMPLETED; }
    @Override public String toString() { return "Room " + roomNumber + " (" + status + ")"; }
}
