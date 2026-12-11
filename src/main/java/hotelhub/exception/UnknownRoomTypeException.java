package hotelhub.exception;

public final class UnknownRoomTypeException extends IllegalArgumentException {
    public UnknownRoomTypeException(String message) { super(message); }
}
