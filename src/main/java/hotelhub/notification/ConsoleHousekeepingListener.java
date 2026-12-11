package hotelhub.notification;
import java.io.PrintStream;
import java.util.Objects;

/** Announces housekeeping work when a room is checked out. */
public final class ConsoleHousekeepingListener implements BookingEventListener {
    private final PrintStream out;
    public ConsoleHousekeepingListener(PrintStream out) { this.out = Objects.requireNonNull(out); }
    @Override public void onEvent(BookingEvent event) {
        if (event.housekeepingRequired()) out.println("[Housekeeping] Clean room " + event.roomNumber());
    }
}
