package hotelhub.notification;

import java.io.PrintStream;
import java.util.Objects;

/** SMS notification listener, independent from email delivery. */
public final class ConsoleSmsListener implements BookingEventListener {
    private final PrintStream out;
    public ConsoleSmsListener(PrintStream out) { this.out = Objects.requireNonNull(out); }
    @Override public void onEvent(BookingEvent event) {
        event.guest().phone().ifPresent(phone -> out.println("[SMS] " + phone + ": booking " + event.bookingId() + " is " + event.status()));
    }
}
