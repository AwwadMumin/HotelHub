package hotelhub.notification;
import java.io.PrintStream;
import java.util.Objects;

/** Audit listener for booking lifecycle events. */
public final class ConsoleAuditListener implements BookingEventListener {
    private final PrintStream out;
    public ConsoleAuditListener(PrintStream out) { this.out = Objects.requireNonNull(out); }
    @Override public void onEvent(BookingEvent event) {
        out.println("[Audit] booking=" + event.bookingId() + " status=" + event.status());
    }
}
