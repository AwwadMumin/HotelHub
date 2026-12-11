package hotelhub.command;

import static org.junit.jupiter.api.Assertions.assertEquals;

import hotelhub.exception.UndoNotAvailableException;
import hotelhub.notification.InMemoryAuditLog;
import org.junit.jupiter.api.Test;

class CommandHistoryTest {
    @Test
    void blockedPaymentUndoDoesNotBlockEarlierUndoableCommand() {
        InMemoryAuditLog audit = new InMemoryAuditLog();
        CommandHistory history = new CommandHistory(audit);
        int[] value = {0};
        history.execute(new ReversibleCommand(value));
        history.execute(new IrreversibleCommand());

        history.undo();

        assertEquals(0, value[0]);
        assertEquals("UNDO_SKIPPED External payment: external charge cannot be reversed", audit.entries().get(2));
        assertEquals("UNDO Reversible operation", audit.entries().get(3));
    }

    private record ReversibleCommand(int[] value) implements Command {
        @Override public String name() { return "Reversible operation"; }
        @Override public void execute() { value[0]++; }
        @Override public void undo() { value[0]--; }
    }

    private static final class IrreversibleCommand implements Command {
        @Override public String name() { return "External payment"; }
        @Override public void execute() { }
        @Override public void undo() { throw new UndoNotAvailableException("external charge cannot be reversed"); }
    }
}
