package hotelhub.command;

import hotelhub.exception.UndoNotAvailableException;
import hotelhub.exception.PaymentCommandNotExecutedException;
import hotelhub.exception.RoomNotAvailableException;
import hotelhub.model.Booking;
import hotelhub.notification.BookingEvent;
import hotelhub.notification.BookingEventPublisher;
import hotelhub.payment.PaymentResult;
import hotelhub.repository.BookingRepository;
import hotelhub.service.PaymentService;
import java.util.Objects;
import java.util.Objects;

/** Charges a pending booking. A completed provider charge is deliberately not reversible. */
public final class PayBookingCommand implements Command {
    private final Booking booking;
    private final PaymentService payments;
    private final BookingRepository bookings;
    private final BookingEventPublisher events;
    private PaymentResult result;

    public PayBookingCommand(Booking booking, PaymentService payments,
                             BookingRepository bookings, BookingEventPublisher events) {
        this.booking = Objects.requireNonNull(booking);
        this.payments = Objects.requireNonNull(payments);
        this.bookings = Objects.requireNonNull(bookings);
        this.events = Objects.requireNonNull(events);
    }

    @Override public String name() { return "Pay booking " + booking.id(); }

    @Override public void execute() {
        booking.ensureCanPay();
        boolean roomWasBookedByAnotherConfirmedReservation = bookings.findAll().stream()
                .anyMatch(existing -> !existing.id().equals(booking.id())
                        && existing.room().number().equals(booking.room().number())
                        && existing.blocksRoomDates()
                        && existing.stay().overlaps(booking.stay()));
        if (roomWasBookedByAnotherConfirmedReservation) {
            throw new RoomNotAvailableException("Room is no longer available for those dates");
        }
        result = payments.pay(booking);
        if (result.isSuccessful()) {
            booking.recordPayment(result.receipt().orElseThrow());
            booking.pay();
            events.publish(new BookingEvent(booking.id(), booking.status(), booking.guest(),
                    booking.room().number(), booking.needsHousekeeping()));
        }
    }

    @Override public boolean shouldRecord() { return result != null && result.isSuccessful(); }

    @Override public void undo() {
        throw new UndoNotAvailableException("A successful external payment cannot be undone");
    }

    public PaymentResult result() {
        if (result == null) {
            throw new PaymentCommandNotExecutedException("The payment command has not executed");
        }
        return result;
    }
}
