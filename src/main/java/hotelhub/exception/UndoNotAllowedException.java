package hotelhub.exception;

public class UndoNotAllowedException extends HotelException {
    public UndoNotAllowedException(String reason) {
        super("Cannot undo: " + reason);
    }
}
