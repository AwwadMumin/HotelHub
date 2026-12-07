package hotelhub.model;

import hotelhub.booking.state.BookingState;
import hotelhub.booking.state.PendingState;
import hotelhub.model.room.Room;
import hotelhub.payment.PaymentReceipt;

import java.time.LocalDate;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/** A booking starts PENDING; its total is fixed at creation and never recalculated. */
public class Booking {
    private final String id;
    private final Guest guest;
    private final Room room;
    private final DateRange stay;
    private final Set<Extra> extras;
    private final String specialRequests;
    private final Money total;
    private BookingState state = new PendingState();
    private PaymentReceipt receipt;
    private Money refunded = Money.ZERO;

    public Booking(String id, Guest guest, Room room, DateRange stay,
                   Set<Extra> extras, String specialRequests, Money total) {
        this.id = Objects.requireNonNull(id, "id");
        this.guest = Objects.requireNonNull(guest, "guest");
        this.room = Objects.requireNonNull(room, "room");
        this.stay = Objects.requireNonNull(stay, "stay");
        this.extras = EnumSet.noneOf(Extra.class);
        this.extras.addAll(extras);
        this.specialRequests = Objects.requireNonNull(specialRequests, "specialRequests");
        this.total = Objects.requireNonNull(total, "total");
    }

    public void pay() { state.pay(this); }
    public void checkIn(LocalDate today) { state.checkIn(this, today); }
    public void checkOut() { state.checkOut(this); }
    public void cancel() { state.cancel(this); }
    public void markNoShow(LocalDate today) { state.markNoShow(this, today); }

    /** Used by the state classes to move to the next state, and by undo to restore one. */
    public void transitionTo(BookingState next) {
        this.state = Objects.requireNonNull(next, "next");
    }

    public void recordPayment(PaymentReceipt paymentReceipt) {
        this.receipt = Objects.requireNonNull(paymentReceipt, "paymentReceipt");
    }

    public void recordRefund(Money amount) {
        this.refunded = Objects.requireNonNull(amount, "amount");
    }

    public String id() { return id; }
    public Guest guest() { return guest; }
    public Room room() { return room; }
    public DateRange stay() { return stay; }
    public Set<Extra> extras() { return Collections.unmodifiableSet(extras); }
    public String specialRequests() { return specialRequests; }
    public Money total() { return total; }
    public Money refunded() { return refunded; }
    public BookingState state() { return state; }
    public BookingStatus status() { return state.status(); }
    public Optional<PaymentReceipt> receipt() { return Optional.ofNullable(receipt); }
}
