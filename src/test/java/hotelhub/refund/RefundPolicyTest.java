package hotelhub.refund;

import static org.junit.jupiter.api.Assertions.assertEquals;

import hotelhub.model.MembershipLevel;
import hotelhub.model.Money;
import java.time.LocalDate;
import java.util.Map;
import org.junit.jupiter.api.Test;

class RefundPolicyTest {
    private static final LocalDate CHECK_IN = LocalDate.of(2026, 3, 10);
    private final RefundPolicy policy = new MembershipRefundPolicy(new StandardRefundPolicy(),
            Map.of(MembershipLevel.GOLD, new GoldRefundPolicy()));

    @Test
    void standardRefundDependsOnDaysBeforeCheckIn() {
        Money paid = Money.of("174.00");
        assertEquals(Money.of("174.00"), policy.refundFor(paid, CHECK_IN, LocalDate.of(2026, 3, 3), MembershipLevel.REGULAR));
        assertEquals(Money.of("87.00"), policy.refundFor(paid, CHECK_IN, LocalDate.of(2026, 3, 6), MembershipLevel.SILVER));
        assertEquals(Money.of("87.00"), policy.refundFor(paid, CHECK_IN, LocalDate.of(2026, 3, 8), MembershipLevel.REGULAR));
        assertEquals(Money.of("0.00"), policy.refundFor(paid, CHECK_IN, LocalDate.of(2026, 3, 9), MembershipLevel.REGULAR));
    }

    @Test
    void goldMembersAlwaysGetFullRefund() {
        Money paid = Money.of("1702.56");
        assertEquals(paid, policy.refundFor(paid, CHECK_IN, LocalDate.of(2026, 3, 10), MembershipLevel.GOLD));
    }
}
