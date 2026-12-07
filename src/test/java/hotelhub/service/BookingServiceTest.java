package hotelhub.service;

import hotelhub.exception.InvalidStateTransitionException;
import hotelhub.exception.RoomNotAvailableException;
import hotelhub.model.Booking;
import hotelhub.model.BookingStatus;
import hotelhub.model.Money;
import hotelhub.model.room.RoomStatus;
import hotelhub.support.Fixture;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class BookingServiceTest {
    private final Fixture f = new Fixture(LocalDate.of(2027, 3, 1));

    @Test
    void rejectsOverlapButAllowsSameDayTurnover() {
        f.service.book(f.booking(10, 13));
        assertThrows(RoomNotAvailableException.class, () -> f.service.book(f.booking(12, 14)));
        assertDoesNotThrow(() -> f.service.book(f.booking(13, 15)));
    }

    @Test
    void cancelledBookingFreesTheRoom() {
        Booking first = f.booking(10, 13);
        f.service.book(first);
        assertEquals(Money.ZERO, f.service.cancel(first));
        assertDoesNotThrow(() -> f.service.book(f.booking(10, 13)));
    }

    @Test
    void rejectsRoomUnderMaintenance() {
        f.room.changeStatus(RoomStatus.MAINTENANCE);
        assertThrows(RoomNotAvailableException.class, () -> f.service.book(f.booking(10, 13)));
    }

    @Test
    void declinedPaymentLeavesBookingPending() {
        Booking booking = f.booking(10, 13);
        f.service.book(booking);
        f.declinePayments = true;
        assertFalse(f.service.pay(booking).isSuccessful());
        assertEquals(BookingStatus.PENDING, booking.status());
        f.declinePayments = false;
        f.service.pay(booking);
        assertEquals(BookingStatus.CONFIRMED, booking.status());
        assertThrows(InvalidStateTransitionException.class, () -> f.service.pay(booking));
    }

    @Test
    void refundsAPaidBooking() {
        Booking booking = f.booking(10, 13);
        f.service.book(booking);
        f.service.pay(booking);
        assertEquals(Money.of("174.00"), f.service.cancel(booking));
        assertEquals(Money.of("174.00"), booking.refunded());
    }
}
