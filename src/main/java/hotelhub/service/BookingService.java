package hotelhub.service;

import hotelhub.booking.BookingBuilder;
import hotelhub.command.CancelBookingCommand;
import hotelhub.command.CheckInCommand;
import hotelhub.command.CheckOutCommand;
import hotelhub.command.CommandHistory;
import hotelhub.command.CreateBookingCommand;
import hotelhub.command.PayBookingCommand;
import hotelhub.command.MarkNoShowCommand;
import hotelhub.exception.BookingNotFoundException;
import hotelhub.exception.PastCheckInDateException;
import hotelhub.exception.RoomNotAvailableException;
import hotelhub.exception.RoomNotFoundException;
import hotelhub.model.Booking;
import hotelhub.model.BookingStatus;
import hotelhub.model.DateRange;
import hotelhub.model.Guest;
import hotelhub.model.Money;
import hotelhub.model.room.Room;
import hotelhub.notification.BookingEventPublisher;
import hotelhub.payment.PaymentResult;
import hotelhub.pricing.PricingPolicy;
import hotelhub.pricing.VatPolicy;
import hotelhub.refund.RefundPolicy;
import hotelhub.repository.BookingRepository;
import hotelhub.repository.RoomRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Owns booking creation and lifecycle use cases. */
public final class BookingService {
    private final RoomRepository rooms;
    private final BookingRepository bookings;
    private final PaymentService payments;
    private final HousekeepingService housekeeping;
    private final CommandHistory history;
    private final Clock clock;
    private final BookingEventPublisher events;
    private final VatPolicy vatPolicy;
    private final Map<String, Money> refundTotals = new HashMap<>();
    private PricingPolicy pricing;
    private RefundPolicy refunds;

    public BookingService(RoomRepository rooms, BookingRepository bookings,
                          PaymentService payments, HousekeepingService housekeeping,
                          CommandHistory history, PricingPolicy pricing, RefundPolicy refunds,
                          VatPolicy vatPolicy, Clock clock, BookingEventPublisher events) {
        this.rooms = Objects.requireNonNull(rooms);
        this.bookings = Objects.requireNonNull(bookings);
        this.payments = Objects.requireNonNull(payments);
        this.housekeeping = Objects.requireNonNull(housekeeping);
        this.history = Objects.requireNonNull(history);
        this.pricing = Objects.requireNonNull(pricing);
        this.refunds = Objects.requireNonNull(refunds);
        this.vatPolicy = Objects.requireNonNull(vatPolicy);
        this.clock = Objects.requireNonNull(clock);
        this.events = Objects.requireNonNull(events);
    }

    public void setPricing(PricingPolicy pricing) { this.pricing = Objects.requireNonNull(pricing); }
    public void setRefundPolicy(RefundPolicy refunds) { this.refunds = Objects.requireNonNull(refunds); }

    public Booking create(Guest guest, String roomNumber, DateRange stay,
                          boolean extraBed, boolean airportPickup,
                          boolean lateCheckout, String specialRequests) {
        if (stay.checkIn().isBefore(LocalDate.now(clock))) {
            throw new PastCheckInDateException("Check-in date cannot be in the past");
        }
        Room room = rooms.find(roomNumber)
                .orElseThrow(() -> new RoomNotFoundException("Room not found: " + roomNumber));
        if (!room.status().isBookable()) {
            throw new RoomNotAvailableException("Room " + roomNumber + " is under maintenance");
        }
        boolean overlapsExistingStay = bookings.findAll().stream()
                .anyMatch(existing -> existing.room().number().equals(room.number())
                        && existing.blocksRoomDates() && existing.stay().overlaps(stay));
        if (overlapsExistingStay) {
            throw new RoomNotAvailableException("Room is not available for those dates");
        }

        Booking booking = new BookingBuilder(clock).guest(guest).room(room).stay(stay)
                .extraBed(extraBed).airportPickup(airportPickup).lateCheckout(lateCheckout)
                .specialRequests(specialRequests).build(pricing, vatPolicy);
        history.execute(new CreateBookingCommand(booking, bookings, events));
        return booking;
    }

    public PaymentResult pay(String id) {
        Booking booking = booking(id);
        PayBookingCommand command = new PayBookingCommand(booking, payments, bookings, events);
        history.execute(command);
        return command.result();
    }

    public Money cancel(String id) {
        Booking booking = booking(id);
        CancelBookingCommand command = new CancelBookingCommand(
                booking, refunds, clock, payments, refundTotals, events);
        history.execute(command);
        return command.refundAmount();
    }

    public void checkIn(String id) {
        history.execute(new CheckInCommand(booking(id), events, clock));
    }

    public void checkOut(String id) {
        history.execute(new CheckOutCommand(booking(id), housekeeping, events));
    }

    public void markNoShow(String id) {
        history.execute(new MarkNoShowCommand(booking(id), events, clock));
    }

    public List<Booking> allBookings() { return bookings.findAll(); }
    public List<Room> allRooms() { return rooms.findAll(); }
    public Money refundAmount(String bookingId) {
        return refundTotals.getOrDefault(bookingId, Money.ZERO);
    }
    public void undo() { history.undo(); }
    public void redo() { history.redo(); }

    private Booking booking(String id) {
        return bookings.find(id).orElseThrow(() -> new BookingNotFoundException("Booking not found: " + id));
    }

}
