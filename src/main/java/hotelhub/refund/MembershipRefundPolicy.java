package hotelhub.refund;

import hotelhub.model.MembershipLevel;
import hotelhub.model.Money;
import java.time.LocalDate;
import java.util.Map;
import java.util.Objects;

/** Chooses the refund strategy configured for the guest's membership level, or the default one. */
public final class MembershipRefundPolicy implements RefundPolicy {
    private final RefundPolicy defaultPolicy;
    private final Map<MembershipLevel, RefundPolicy> policiesByLevel;

    public MembershipRefundPolicy(RefundPolicy defaultPolicy, Map<MembershipLevel, RefundPolicy> policiesByLevel) {
        this.defaultPolicy = Objects.requireNonNull(defaultPolicy);
        this.policiesByLevel = Map.copyOf(Objects.requireNonNull(policiesByLevel));
    }

    @Override public Money refundFor(Money paid, LocalDate checkIn, LocalDate today, MembershipLevel level) {
        return policiesByLevel.getOrDefault(level, defaultPolicy).refundFor(paid, checkIn, today, level);
    }
}
