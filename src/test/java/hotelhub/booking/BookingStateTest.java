package hotelhub.booking;

import hotelhub.exception.InvalidStateTransitionException;
import hotelhub.model.*;
import hotelhub.model.room.RoomStatus;
import hotelhub.support.TestRoom;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class BookingStateTest {
    private static final LocalDate CHECK_IN = LocalDate.of(2027, 3, 10);
    private final TestRoom room = new TestRoom("201", RoomStatus.AVAILABLE);
    private final Booking booking = new Booking("B1",
            new Guest("Ahmad", new Email("ahmad@mail.com"), null, MembershipLevel.REGULAR),
            room, new DateRange(CHECK_IN, CHECK_IN.plusDays(3)), Set.of(), "", Money.of("100"));

    @Test
    void followsTheLifecycle() {
        booking.pay();
        booking.checkIn(CHECK_IN);
        assertEquals(RoomStatus.OCCUPIED, room.status());
        booking.checkOut();
        assertEquals(BookingStatus.CHECKED_OUT, booking.status());
        assertThrows(InvalidStateTransitionException.class, booking::cancel);
    }

    @Test
    void pendingBookingCannotBeCheckedIn() {
        assertThrows(InvalidStateTransitionException.class, () -> booking.checkIn(CHECK_IN));
    }

    @Test
    void checkInNeedsTheRightDayAndACleanRoom() {
        booking.pay();
        assertThrows(InvalidStateTransitionException.class, () -> booking.checkIn(CHECK_IN.plusDays(1)));
        room.changeStatus(RoomStatus.DIRTY);
        assertThrows(InvalidStateTransitionException.class, () -> booking.checkIn(CHECK_IN));
        assertEquals(BookingStatus.CONFIRMED, booking.status());
    }

    @Test
    void noShowOnlyFromTheCheckInDate() {
        booking.pay();
        assertThrows(InvalidStateTransitionException.class, () -> booking.markNoShow(CHECK_IN.minusDays(1)));
        booking.markNoShow(CHECK_IN);
        assertEquals(BookingStatus.NO_SHOW, booking.status());
    }
}
