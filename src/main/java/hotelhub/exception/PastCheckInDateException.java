package hotelhub.exception;

public final class PastCheckInDateException extends RuntimeException {
    public PastCheckInDateException(String message) { super(message); }
}
