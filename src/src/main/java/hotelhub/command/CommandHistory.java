package hotelhub.command;

import hotelhub.exception.NothingToRedoException;
import hotelhub.exception.NothingToUndoException;
import hotelhub.exception.UndoNotAvailableException;
import hotelhub.notification.AuditLog;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;

/** Executes commands and records each forward, undo, and redo action. */
public final class CommandHistory {
    private final Deque<Command> undo = new ArrayDeque<>();
    private final Deque<Command> redo = new ArrayDeque<>();
    private final AuditLog auditLog;

    public CommandHistory(AuditLog auditLog) { this.auditLog = Objects.requireNonNull(auditLog); }

    public void execute(Command command) {
        Objects.requireNonNull(command).execute();
        if (command.shouldRecord()) {
            undo.push(command);
            redo.clear();
        }
        auditLog.record("EXECUTE " + command.name());
    }

    public void undo() {
        while (!undo.isEmpty()) {
            Command command = undo.peek();
            try {
                command.undo();
                undo.pop();
                redo.push(command);
                auditLog.record("UNDO " + command.name());
                return;
            } catch (UndoNotAvailableException exception) {
                undo.pop();
                auditLog.record("UNDO_SKIPPED " + command.name() + ": " + exception.getMessage());
            }
        }
        throw new NothingToUndoException("No undoable command remains");
    }

    public void redo() {
        if (redo.isEmpty()) throw new NothingToRedoException("Nothing to redo");
        Command command = redo.peek();
        command.execute();
        redo.pop();
        undo.push(command);
        auditLog.record("REDO " + command.name());
    }
}
