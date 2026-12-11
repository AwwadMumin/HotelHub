package hotelhub.payment;

import java.util.Optional;

public final class PaymentResult {
    private final PaymentReceipt receipt;
    private final String message;

    private PaymentResult(PaymentReceipt receipt, String message) {
        this.receipt = receipt;
        this.message = message;
    }

    public static PaymentResult success(PaymentReceipt receipt) {
        return new PaymentResult(java.util.Objects.requireNonNull(receipt), "Approved");
    }

    public static PaymentResult declined(String message) {
        return new PaymentResult(null, message);
    }

    public boolean isSuccessful() { return receipt != null; }
    public Optional<PaymentReceipt> receipt() { return Optional.ofNullable(receipt); }
    public String message() { return message; }
}
