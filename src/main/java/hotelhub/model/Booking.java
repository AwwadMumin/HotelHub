package hotelhub.model;

import hotelhub.booking.state.BookingState;
import hotelhub.model.room.Room;
import hotelhub.payment.PaymentReceipt;

import java.util.Objects;
import java.util.Optional;

public class Booking {
    private final String id;
    private final Guest guest;
    private final Room room;
    private final DateRange stay;
    private final Money total;
    private BookingState state;
    private PaymentReceipt receipt;

    public Booking(String id, Guest guest, Room room, DateRange stay, Money total, BookingState initialState) {
        this.id = Objects.requireNonNull(id, "id");
        this.guest = Objects.requireNonNull(guest, "guest");
        this.room = Objects.requireNonNull(room, "room");
        this.stay = Objects.requireNonNull(stay, "stay");
        this.total = Objects.requireNonNull(total, "total");
        this.state = Objects.requireNonNull(initialState, "initialState");
    }

    public void pay() { state.pay(this); }
    public void checkIn() { state.checkIn(this); }
    public void checkOut() { state.checkOut(this); }
    public void cancel() { state.cancel(this); }
    public void markNoShow() { state.markNoShow(this); }

    /** Used by the state classes to move to the next state, and by undo to restore one. */
    public void transitionTo(BookingState next) {
        this.state = Objects.requireNonNull(next, "next");
    }

    public void recordPayment(PaymentReceipt paymentReceipt) {
        this.receipt = Objects.requireNonNull(paymentReceipt, "paymentReceipt");
    }

    public String id() { return id; }
    public Guest guest() { return guest; }
    public Room room() { return room; }
    public DateRange stay() { return stay; }
    public Money total() { return total; }
    public BookingState state() { return state; }
    public BookingStatus status() { return state.status(); }
    public Optional<PaymentReceipt> receipt() { return Optional.ofNullable(receipt); }
}
