package hotelhub.refund;

import hotelhub.model.Money;

import java.time.LocalDate;

public interface RefundPolicy {
    Money refundFor(Money paid, LocalDate checkIn, LocalDate today);
}
