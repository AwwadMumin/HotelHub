package hotelhub.model;

import hotelhub.booking.state.BookingState;
import hotelhub.model.room.Room;
import hotelhub.payment.PaymentReceipt;
import hotelhub.exception.UndoNotAvailableException;

import java.util.Objects;
import java.util.Optional;
import java.util.ArrayDeque;
import java.util.Deque;
import java.time.Clock;
import java.time.Instant;

public class Booking {
    private final String id;
    private final Guest guest;
    private final Room room;
    private final DateRange stay;
    private final Money total;
    private BookingState state;
    private final Deque<BookingState> previousStates = new ArrayDeque<>();
    private PaymentReceipt receipt;
    private Money refundAmount = Money.ZERO;
    private final String specialRequests;
    private final Instant createdAt;
    public Booking(String id, Guest guest, Room room, DateRange stay, Money total,
                   BookingState initialState, String specialRequests, Clock clock) {
        this.id = Objects.requireNonNull(id, "id");
        this.guest = Objects.requireNonNull(guest, "guest");
        this.room = Objects.requireNonNull(room, "room");
        this.stay = Objects.requireNonNull(stay, "stay");
        this.total = Objects.requireNonNull(total, "total");
        this.state = Objects.requireNonNull(initialState, "initialState");
        this.specialRequests = Objects.requireNonNullElse(specialRequests, "");
        this.createdAt = Objects.requireNonNull(clock, "clock").instant();
    }

    public void pay() { state.ensureCanPay(this); transitionTo(state.pay(this)); }
    public void checkIn() { transitionTo(state.checkIn(this)); }
    public void checkOut() { transitionTo(state.checkOut(this)); }
    public void cancel() { transitionTo(state.cancel(this)); }
    public void markNoShow() { transitionTo(state.markNoShow(this)); }

    /** Reverts the most recent lifecycle transition for an undoable command. */
    public void undoLastTransition() {
        if (previousStates.isEmpty()) {
            throw new UndoNotAvailableException("There is no booking state transition to undo");
        }
        state = previousStates.pop();
    }

    private void transitionTo(BookingState next) {
        Objects.requireNonNull(next, "next");
        previousStates.push(state);
        this.state = next;
    }

    public void recordPayment(PaymentReceipt paymentReceipt) {
        this.receipt = Objects.requireNonNull(paymentReceipt, "paymentReceipt");
    }

    public void recordRefund(Money amount) {
        this.refundAmount = Objects.requireNonNull(amount, "amount");
    }

    public String id() { return id; }
    public Guest guest() { return guest; }
    public Room room() { return room; }
    public DateRange stay() { return stay; }
    public Money total() { return total; }
    public BookingState state() { return state; }
    public BookingStatus status() { return state.status(); }
    public void ensureCanPay() { state.ensureCanPay(this); }
    public boolean blocksRoomDates() { return state.blocksRoomDates(); }
    public boolean cancellationNeedsRefund() { return state.cancellationNeedsRefund(); }
    public boolean canUndoCreation() { return state.canUndoCreation(); }
    public boolean countsTowardOccupancy() { return state.countsTowardOccupancy(); }
    public boolean needsHousekeeping() { return state.needsHousekeeping(); }
    public Money revenueContribution(Money refund) { return state.revenueContribution(total, refund); }
    public Optional<PaymentReceipt> receipt() { return Optional.ofNullable(receipt); }
    public Money refundAmount() { return refundAmount; }
    public String specialRequests() { return specialRequests; }
    public Instant createdAt() { return createdAt; }
}
