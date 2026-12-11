package hotelhub.refund;

import hotelhub.model.Money;

import java.time.LocalDate;
import hotelhub.model.MembershipLevel;

public interface RefundPolicy {
    Money refundFor(Money paid, LocalDate checkIn, LocalDate today, MembershipLevel level);
}
