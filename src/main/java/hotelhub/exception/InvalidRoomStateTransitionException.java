package hotelhub.exception;

public final class InvalidRoomStateTransitionException extends RuntimeException {
    public InvalidRoomStateTransitionException(String message) { super(message); }
}
