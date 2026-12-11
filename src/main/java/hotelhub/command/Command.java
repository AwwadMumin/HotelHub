package hotelhub.command;

/** A reversible application action. */
public interface Command {
    String name();
    void execute();
    void undo();
    default boolean shouldRecord() { return true; }
}
