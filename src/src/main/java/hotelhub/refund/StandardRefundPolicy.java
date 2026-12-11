package hotelhub.refund;
import hotelhub.model.Money;
import hotelhub.model.MembershipLevel;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.math.BigDecimal;
public final class StandardRefundPolicy implements RefundPolicy {
    @Override public Money refundFor(Money paid, LocalDate checkIn, LocalDate today, MembershipLevel level) {
        long days=ChronoUnit.DAYS.between(today,checkIn);
        BigDecimal factor=level==MembershipLevel.GOLD || days>=RefundRates.FULL_REFUND_DAYS ? BigDecimal.ONE
                : days>=RefundRates.PARTIAL_REFUND_DAYS ? RefundRates.PARTIAL_REFUND_FACTOR : BigDecimal.ZERO;
        return paid.times(factor).round();
    }
}
