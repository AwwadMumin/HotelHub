package hotelhub.exception;

public class InvalidEmailException extends HotelException {
    public InvalidEmailException(String value) {
        super("Invalid email: " + value);
    }
}
