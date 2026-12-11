package hotelhub.notification;

import java.io.PrintStream;
import java.util.Objects;

/** Email notification listener. */
public final class ConsoleEmailListener implements BookingEventListener {
    private final PrintStream out;

    public ConsoleEmailListener(PrintStream out) {
        this.out = Objects.requireNonNull(out);
    }

    @Override
    public void onEvent(BookingEvent event) {
        out.println("[Email] " + event.guest().email() + ": booking "
                + event.bookingId() + " is " + event.status());
    }
}
