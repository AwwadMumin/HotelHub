package hotelhub.exception;

public final class PaymentCommandNotExecutedException extends IllegalStateException {
    public PaymentCommandNotExecutedException(String message) { super(message); }
}
