package hotelhub.refund;

import hotelhub.model.MembershipLevel;
import hotelhub.model.Money;
import java.time.LocalDate;

/** Strategy: GOLD members always get the full amount back. */
public final class GoldRefundPolicy implements RefundPolicy {
    @Override public Money refundFor(Money paid, LocalDate checkIn, LocalDate today, MembershipLevel level) {
        return paid.round();
    }
}
