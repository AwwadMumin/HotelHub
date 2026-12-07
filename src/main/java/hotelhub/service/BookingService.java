package hotelhub.service;

import hotelhub.booking.state.BookingState;
import hotelhub.exception.RefundFailedException;
import hotelhub.exception.RoomNotAvailableException;
import hotelhub.model.Booking;
import hotelhub.model.MembershipLevel;
import hotelhub.model.Money;
import hotelhub.model.room.Room;
import hotelhub.notification.BookingEvent;
import hotelhub.notification.BookingEventPublisher;
import hotelhub.payment.PaymentGateway;
import hotelhub.payment.PaymentReceipt;
import hotelhub.payment.PaymentResult;
import hotelhub.refund.RefundPolicy;
import hotelhub.repository.BookingRepository;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Map;

/** Coordinates the booking flow: availability, payment, refunds and events. */
public class BookingService {
    private final BookingRepository bookings;
    private final PaymentGateway payments;
    private final Map<MembershipLevel, RefundPolicy> refundPolicies;
    private final BookingEventPublisher events;
    private final Clock clock;

    public BookingService(BookingRepository bookings, PaymentGateway payments,
                          Map<MembershipLevel, RefundPolicy> refundPolicies,
                          BookingEventPublisher events, Clock clock) {
        this.bookings = bookings;
        this.payments = payments;
        this.refundPolicies = Map.copyOf(refundPolicies);
        this.events = events;
        this.clock = clock;
    }

    /** Stores a new booking if its room can be booked for those dates. */
    public void book(Booking booking) {
        ensureAvailable(booking);
        bookings.save(booking);
        publish(booking);
    }

    public void ensureAvailable(Booking booking) {
        Room room = booking.room();
        if (!room.status().isBookable()) {
            throw new RoomNotAvailableException("room " + room.number() + " is under " + room.status());
        }
        boolean taken = bookings.findAll().stream()
                .filter(other -> !other.id().equals(booking.id()))
                .filter(other -> other.status().holdsRoom())
                .filter(other -> other.room().number().equals(room.number()))
                .anyMatch(other -> other.stay().overlaps(booking.stay()));
        if (taken) {
            throw new RoomNotAvailableException("room " + room.number() + " is already booked for those dates");
        }
    }

    /** A declined payment leaves the booking PENDING. */
    public PaymentResult pay(Booking booking) {
        BookingState before = booking.state();
        booking.pay(); // rejects an illegal payment before any money moves
        PaymentResult result = payments.charge(booking.total(), booking.id());
        if (!result.isSuccessful()) {
            booking.transitionTo(before);
            return result;
        }
        booking.recordPayment(result.receipt().orElseThrow());
        publish(booking);
        return result;
    }

    public void checkIn(Booking booking) {
        booking.checkIn(today());
        publish(booking);
    }

    public void checkOut(Booking booking) {
        booking.checkOut();
        publish(booking);
    }

    public void markNoShow(Booking booking) {
        booking.markNoShow(today());
        publish(booking);
    }

    /** @return the amount refunded, zero if nothing was paid or nothing is due */
    public Money cancel(Booking booking) {
        BookingState before = booking.state();
        booking.cancel();
        Money refund = booking.receipt().map(receipt -> refund(booking, receipt, before)).orElse(Money.ZERO);
        publish(booking);
        return refund;
    }

    private Money refund(Booking booking, PaymentReceipt receipt, BookingState before) {
        Money amount = refundPolicies.get(booking.guest().level())
                .refundFor(booking.total(), booking.stay().checkIn(), today())
                .round();
        if (amount.equals(Money.ZERO)) {
            return amount;
        }
        PaymentResult result = payments.refund(receipt, amount);
        if (!result.isSuccessful()) {
            booking.transitionTo(before);
            throw new RefundFailedException(result.message());
        }
        booking.recordRefund(amount);
        return amount;
    }

    /** Announces the booking's current state to all listeners. */
    public void publish(Booking booking) {
        events.publish(new BookingEvent(booking.id(), booking.status(), booking.guest(), booking.room().number()));
    }

    private LocalDate today() {
        return LocalDate.now(clock);
    }
}
