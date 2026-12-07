package hotelhub.command;

import hotelhub.exception.UndoNotAllowedException;
import hotelhub.notification.AuditLog;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Optional;

/** Invoker: multi-level undo and redo, with every action written to the audit log. */
public class CommandHistory {
    private final AuditLog audit;
    private final Deque<Command> done = new ArrayDeque<>();
    private final Deque<Command> undone = new ArrayDeque<>();

    public CommandHistory(AuditLog audit) {
        this.audit = audit;
    }

    public void execute(Command command) {
        command.execute();
        done.push(command);
        undone.clear();
        audit.record("EXECUTE " + command.description());
    }

    /** @return the undone command, or empty if there is nothing to undo */
    public Optional<Command> undo() {
        Command command = done.peek();
        if (command == null) {
            return Optional.empty();
        }
        try {
            command.undo();
        } catch (UndoNotAllowedException refused) {
            done.pop(); // it can never be undone, so it must not block earlier commands
            audit.record("UNDO REFUSED " + command.description());
            throw refused;
        }
        undone.push(done.pop());
        audit.record("UNDO " + command.description());
        return Optional.of(command);
    }

    public Optional<Command> redo() {
        Command command = undone.peek();
        if (command == null) {
            return Optional.empty();
        }
        command.execute();
        done.push(undone.pop());
        audit.record("REDO " + command.description());
        return Optional.of(command);
    }
}
