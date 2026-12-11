package hotelhub.refund;

import java.math.BigDecimal;

/** Refund thresholds and factors for the standard refund policy. */
public final class RefundRates {
    private RefundRates() { }
    public static final long FULL_REFUND_DAYS = 7;
    public static final long PARTIAL_REFUND_DAYS = 2;
    public static final BigDecimal PARTIAL_REFUND_FACTOR = new BigDecimal("0.50");
}
