package hotelhub.pricing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import hotelhub.booking.state.States;
import hotelhub.booking.BookingBuilder;
import hotelhub.exception.InvalidStateTransitionException;
import hotelhub.exception.PastCheckInDateException;
import hotelhub.model.Booking;
import hotelhub.model.BookingStatus;
import hotelhub.model.DateRange;
import hotelhub.model.Email;
import hotelhub.model.Guest;
import hotelhub.model.MembershipLevel;
import hotelhub.model.Money;
import hotelhub.payment.PaymentReceipt;
import hotelhub.model.room.RoomStatus;
import hotelhub.model.room.SingleRoom;
import hotelhub.model.room.SuiteRoom;
import hotelhub.model.room.DoubleRoom;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Clock;
import java.time.ZoneOffset;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class PricingAndStateTest {
    @Test
    void doubleRoomSeparatesRoomAndBreakfastRates() {
        Money total = new DoubleRoom("201", RoomStatus.AVAILABLE).charges(3);
        assertEquals(Money.of("270.00"), total);
    }

    @Test
    void builderRejectsCheckInBeforeItsInjectedClockDate() {
        Guest guest = new Guest("Test Guest", new Email("guest@example.com"), null, MembershipLevel.REGULAR);
        Clock clock = Clock.fixed(Instant.parse("2026-03-01T00:00:00Z"), ZoneOffset.UTC);
        BookingBuilder builder = new BookingBuilder(clock, new StandardVatPolicy())
                .guest(guest)
                .room(new SingleRoom("101", RoomStatus.AVAILABLE))
                .stay(new DateRange(LocalDate.of(2026, 2, 28), LocalDate.of(2026, 3, 1)));

        assertThrows(PastCheckInDateException.class, () -> builder.build(new StandardPricingPolicy()));
    }

    @Test
    void suitePricingMatchesSpecifiedP3Total() {
        Guest guest = new Guest("Test Guest", new Email("guest@example.com"), null, MembershipLevel.GOLD);
        Clock clock = Clock.fixed(Instant.parse("2026-06-01T00:00:00Z"), ZoneOffset.UTC);
        Booking booking = new BookingBuilder(clock, new StandardVatPolicy())
                .guest(guest)
                .room(new SuiteRoom("301", RoomStatus.AVAILABLE))
                .stay(new DateRange(LocalDate.of(2026, 7, 1), LocalDate.of(2026, 7, 9)))
                .airportPickup(true)
                .lateCheckout(true)
                .build(new StandardPricingPolicy());

        assertEquals(Money.of("1702.56"), booking.total());
    }

    @Test
    void vatIsAppliedAsItsOwnPricingStep() {
        Money result = new StandardVatPolicy().apply(Money.of("100.00"));
        assertEquals(Money.of("116.00"), result);
    }

    @Test
    void pendingBookingCannotCheckOutDirectly() {
        Guest guest = new Guest("Test Guest", new Email("guest@example.com"), null, MembershipLevel.REGULAR);
        Booking booking = new Booking("B-test", guest,
                new SingleRoom("101", RoomStatus.AVAILABLE),
                new DateRange(LocalDate.of(2026, 3, 10), LocalDate.of(2026, 3, 11)),
                Money.of("100.00"), States.PENDING, "",
                Clock.fixed(Instant.parse("2026-03-01T00:00:00Z"), ZoneOffset.UTC));

        assertThrows(InvalidStateTransitionException.class, booking::checkOut);
    }

    @Test
    void pendingBookingCanStillBePaidAfterAnOldCreationTimestamp() {
        Guest guest = new Guest("Test Guest", new Email("guest@example.com"), null, MembershipLevel.REGULAR);
        Booking booking = new Booking("B-old", guest,
                new SingleRoom("101", RoomStatus.AVAILABLE),
                new DateRange(LocalDate.of(2026, 3, 10), LocalDate.of(2026, 3, 11)),
                Money.of("100.00"), States.PENDING, "",
                Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneOffset.UTC));

        assertEquals(Money.ZERO, booking.amountPaid());
        booking.ensureCanPay();
        booking.confirmPayment(new PaymentReceipt("TEST", "state-test"));

        assertEquals(BookingStatus.CONFIRMED, booking.status());
        assertEquals(Money.of("100.00"), booking.amountPaid());
        assertThrows(hotelhub.exception.UndoNotAvailableException.class, booking::undoCheckIn);
        assertEquals(BookingStatus.CONFIRMED, booking.status());
    }
}
