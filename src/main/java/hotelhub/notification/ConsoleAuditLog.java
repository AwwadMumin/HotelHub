package hotelhub.notification;

import java.io.PrintStream;
import java.util.Objects;

/** AuditLog adapter that writes command history entries to the console. */
public final class ConsoleAuditLog implements AuditLog {
    private final PrintStream out;
    public ConsoleAuditLog(PrintStream out) { this.out = Objects.requireNonNull(out); }
    @Override public void record(String entry) { out.println("[Command Audit] " + entry); }
}
