package hotelhub.housekeeping;

/** What undoing a check-out needs from housekeeping. */
public interface HousekeepingTasks {
    void removeTaskFor(String bookingId);
}
