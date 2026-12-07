package hotelhub.command;

/** A receptionist action that can be reversed. Redo is a second {@link #execute()}. */
public interface Command {
    void execute();

    void undo();

    String description();
}
