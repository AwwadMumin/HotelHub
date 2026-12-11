package hotelhub.refund;

import hotelhub.model.MembershipLevel;
import hotelhub.model.Money;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Strategy: refund depends on how many days remain until check-in. */
public final class StandardRefundPolicy implements RefundPolicy {
    @Override public Money refundFor(Money paid, LocalDate checkIn, LocalDate today, MembershipLevel level) {
        long days = ChronoUnit.DAYS.between(today, checkIn);
        BigDecimal factor = days >= RefundRates.FULL_REFUND_DAYS ? BigDecimal.ONE
                : days >= RefundRates.PARTIAL_REFUND_DAYS ? RefundRates.PARTIAL_REFUND_FACTOR : BigDecimal.ZERO;
        return paid.times(factor).round();
    }
}
