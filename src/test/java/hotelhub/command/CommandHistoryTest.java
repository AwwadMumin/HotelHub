package hotelhub.command;

import hotelhub.exception.UndoNotAllowedException;
import hotelhub.model.Booking;
import hotelhub.model.BookingStatus;
import hotelhub.model.room.RoomStatus;
import hotelhub.support.Fixture;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CommandHistoryTest {
    private final List<String> audit = new ArrayList<>();
    private final List<String> removedTasks = new ArrayList<>();
    private final CommandHistory history = new CommandHistory(audit::add);

    @Test
    void undoAndRedoACheckOut() {
        Fixture f = new Fixture(LocalDate.of(2027, 3, 10));
        Booking booking = f.booking(10, 13);
        history.execute(new CreateBookingCommand(f.service, f.bookings, booking));
        f.service.pay(booking);
        history.execute(new CheckInCommand(f.service, booking));
        history.execute(new CheckOutCommand(f.service, removedTasks::add, booking));

        history.undo();
        assertEquals(BookingStatus.CHECKED_IN, booking.status());
        assertEquals(RoomStatus.OCCUPIED, f.room.status());
        assertEquals(List.of(booking.id()), removedTasks);

        history.redo();
        assertEquals(BookingStatus.CHECKED_OUT, booking.status());

        history.undo();
        history.undo();
        assertEquals(BookingStatus.CONFIRMED, booking.status());
        assertEquals(RoomStatus.AVAILABLE, f.room.status());
        assertTrue(audit.contains("REDO check out booking B1"));
    }

    @Test
    void refundedCancellationCannotBeUndone() {
        Fixture f = new Fixture(LocalDate.of(2027, 3, 1));
        Booking booking = f.booking(10, 13);
        history.execute(new CreateBookingCommand(f.service, f.bookings, booking));
        f.service.pay(booking);
        history.execute(new CancelBookingCommand(f.service, booking));

        UndoNotAllowedException refused = assertThrows(UndoNotAllowedException.class, history::undo);
        assertTrue(refused.getMessage().contains("refund of 174.00"));
        assertEquals(BookingStatus.CANCELLED, booking.status());
    }

    @Test
    void unpaidCancellationCanBeUndoneAndCreationRemoved() {
        Fixture f = new Fixture(LocalDate.of(2027, 3, 1));
        Booking booking = f.booking(10, 13);
        history.execute(new CreateBookingCommand(f.service, f.bookings, booking));
        history.execute(new CancelBookingCommand(f.service, booking));
        history.undo();
        assertEquals(BookingStatus.PENDING, booking.status());
        history.undo();
        assertTrue(f.bookings.findAll().isEmpty());
        assertTrue(history.undo().isEmpty());
    }
}
