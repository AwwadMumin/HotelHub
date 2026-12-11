package hotelhub.exception;

public final class IncompleteBookingException extends IllegalStateException {
    public IncompleteBookingException(String message) { super(message); }
}
