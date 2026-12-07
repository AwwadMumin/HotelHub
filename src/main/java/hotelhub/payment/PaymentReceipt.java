package hotelhub.payment;

/** Identifies a successful charge, so that its refund goes back to the same provider. */
public record PaymentReceipt(String provider, String transactionId) {
}
