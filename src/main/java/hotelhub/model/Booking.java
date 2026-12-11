package hotelhub.model;

import hotelhub.booking.state.BookingState;
import hotelhub.model.room.Room;
import hotelhub.payment.PaymentReceipt;
import hotelhub.exception.UndoNotAvailableException;
import hotelhub.exception.RefundNotUndoableException;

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

    /** Confirms payment only alongside the provider receipt. */
    public void confirmPayment(PaymentReceipt paymentReceipt) {
        state.ensureCanPay(this);
        BookingState next = state.pay(this);
        this.receipt = Objects.requireNonNull(paymentReceipt, "paymentReceipt");
        transitionTo(next);
    }
    public void checkIn() { transitionTo(state.checkIn(this)); }
    public void checkOut() { transitionTo(state.checkOut(this)); }
    public void cancel(Money refund) {
        Objects.requireNonNull(refund, "refund");
        if (refund.amount().signum() < 0 || refund.amount().compareTo(total.amount()) > 0) {
            throw new IllegalArgumentException("Refund must be between zero and the booking total");
        }
        BookingState next = state.cancel(this);
        this.refundAmount = refund;
        transitionTo(next);
    }
    public void markNoShow() { transitionTo(state.markNoShow(this)); }

    /** Reverts a check-in only while the state pattern allows that specific undo. */
    public void undoCheckIn() {
        restorePreviousState(state.canUndoCheckIn(), "check-in");
    }

    /** Reverts a check-out only while the state pattern allows that specific undo. */
    public void undoCheckOut() {
        restorePreviousState(state.canUndoCheckOut(), "check-out");
    }

    /** Reverts a cancellation only when no money has been refunded. */
    public void undoCancellation() {
        if (refundAmount.amount().signum() > 0) {
            throw new RefundNotUndoableException("A refunded cancellation cannot be undone");
        }
        restorePreviousState(state.canUndoCancellation(), "cancellation");
    }

    /** Reverts a no-show only while the state pattern allows that specific undo. */
    public void undoNoShow() {
        restorePreviousState(state.canUndoNoShow(), "no-show");
    }

    private void restorePreviousState(boolean allowedByCurrentState, String action) {
        if (!allowedByCurrentState) {
            throw new UndoNotAvailableException("Cannot undo " + action + " while booking is " + state.status());
        }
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
    /** Gross amount successfully collected; refunds are tracked separately. */
    public Money amountPaid() { return receipt == null ? Money.ZERO : total; }
    public Money refundAmount() { return refundAmount; }
    public String specialRequests() { return specialRequests; }
    public Instant createdAt() { return createdAt; }
}
