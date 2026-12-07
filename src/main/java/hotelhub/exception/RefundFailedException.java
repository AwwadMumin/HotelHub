package hotelhub.exception;

public class RefundFailedException extends HotelException {
    public RefundFailedException(String reason) {
        super("Refund failed, the booking was not cancelled: " + reason);
    }
}
