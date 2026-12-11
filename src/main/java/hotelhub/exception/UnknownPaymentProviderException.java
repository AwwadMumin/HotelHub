package hotelhub.exception;

public final class UnknownPaymentProviderException extends IllegalArgumentException {
    public UnknownPaymentProviderException(String message) { super(message); }
}
