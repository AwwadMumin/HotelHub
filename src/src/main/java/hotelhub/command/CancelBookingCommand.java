package hotelhub.command;

import hotelhub.exception.RefundNotUndoableException;
import hotelhub.exception.RefundProcessingException;
import hotelhub.model.Booking;
import hotelhub.model.Money;
import hotelhub.notification.BookingEvent;
import hotelhub.notification.BookingEventPublisher;
import hotelhub.payment.PaymentReceipt;
import hotelhub.payment.PaymentResult;
import hotelhub.refund.RefundPolicy;
import hotelhub.service.PaymentService;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Map;
import java.util.Objects;

/** Executes cancellation, including its current-date refund calculation. */
public final class CancelBookingCommand implements Command {
    private final Booking booking;
    private final RefundPolicy refundPolicy;
    private final Clock clock;
    private final PaymentService payments;
    private final Map<String, Money> refundTotals;
    private final BookingEventPublisher events;
    private Money lastRefund = Money.ZERO;

    public CancelBookingCommand(Booking booking, RefundPolicy refundPolicy, Clock clock,
                                PaymentService payments, Map<String, Money> refundTotals,
                                BookingEventPublisher events) {
        this.booking = Objects.requireNonNull(booking);
        this.refundPolicy = Objects.requireNonNull(refundPolicy);
        this.clock = Objects.requireNonNull(clock);
        this.payments = Objects.requireNonNull(payments);
        this.refundTotals = Objects.requireNonNull(refundTotals);
        this.events = Objects.requireNonNull(events);
    }

    @Override public String name() { return "Cancel booking " + booking.id(); }

    @Override public void execute() {
        Money refund = Money.ZERO;
        if (booking.cancellationNeedsRefund()) {
            refund = refundPolicy.refundFor(booking.total(), booking.stay().checkIn(),
                    LocalDate.now(clock), booking.guest().level());
            if (refund.amount().signum() > 0) {
                PaymentReceipt receipt = booking.receipt().orElseThrow();
                PaymentResult result = payments.refund(receipt, refund);
                if (!result.isSuccessful()) {
                    throw new RefundProcessingException("Refund failed: " + result.message());
                }
            }
            refundTotals.merge(booking.id(), refund, Money::plus);
        }
        booking.cancel();
        lastRefund = refund;
        publish();
    }

    @Override public void undo() {
        if (lastRefund.amount().signum() > 0) {
            throw new RefundNotUndoableException("A refunded cancellation cannot be undone");
        }
        booking.undoLastTransition();
        publish();
    }

    public Money refundAmount() { return lastRefund; }

    private void publish() {
        events.publish(new BookingEvent(booking.id(), booking.status(), booking.guest(),
                booking.room().number(), booking.needsHousekeeping()));
    }
}
