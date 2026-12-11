package hotelhub.command;

import hotelhub.exception.RefundNotUndoableException;
import hotelhub.exception.RefundProcessingException;
import hotelhub.exception.RoomNotAvailableException;
import hotelhub.exception.UndoNotAvailableException;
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
import java.util.Objects;
import hotelhub.repository.BookingRepository;
import hotelhub.service.BookingAvailability;

/** Executes cancellation, including its current-date refund calculation. */
public final class CancelBookingCommand implements Command {
    private final Booking booking;
    private final RefundPolicy refundPolicy;
    private final Clock clock;
    private final PaymentService payments;
    private final BookingAvailability availability;
    private final BookingRepository bookings;
    private final BookingEventPublisher events;
    private Money lastRefund = Money.ZERO;

    public CancelBookingCommand(Booking booking, RefundPolicy refundPolicy, Clock clock,
                                PaymentService payments, BookingAvailability availability,
                                BookingRepository bookings,
                                BookingEventPublisher events) {
        this.booking = Objects.requireNonNull(booking);
        this.refundPolicy = Objects.requireNonNull(refundPolicy);
        this.clock = Objects.requireNonNull(clock);
        this.payments = Objects.requireNonNull(payments);
        this.availability = Objects.requireNonNull(availability);
        this.bookings = Objects.requireNonNull(bookings);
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
            booking.recordRefund(refund);
        }
        booking.cancel();
        lastRefund = refund;
        publish();
    }

    @Override public void undo() {
        if (lastRefund.amount().signum() > 0) {
            throw new RefundNotUndoableException("A refunded cancellation cannot be undone");
        }
        try {
            availability.ensureAvailable(booking.room(), booking.stay(), booking.id());
        } catch (RoomNotAvailableException exception) {
            throw new UndoNotAvailableException(
                    "Cannot undo cancellation because the room was booked for those dates");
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
