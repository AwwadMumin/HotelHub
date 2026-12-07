package hotelhub.exception;

/** Base class of every business rule violation; its message is shown to the user. */
public abstract class HotelException extends RuntimeException {
    protected HotelException(String message) {
        super(message);
    }
}
