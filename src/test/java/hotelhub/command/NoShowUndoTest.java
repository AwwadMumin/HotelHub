package hotelhub.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import hotelhub.booking.BookingBuilder;
import hotelhub.exception.UndoNotAvailableException;
import hotelhub.model.Booking;
import hotelhub.model.BookingStatus;
import hotelhub.model.DateRange;
import hotelhub.model.Email;
import hotelhub.model.Guest;
import hotelhub.model.MembershipLevel;
import hotelhub.model.room.Room;
import hotelhub.model.room.RoomStatus;
import hotelhub.model.room.SingleRoom;
import hotelhub.notification.SimpleBookingEventPublisher;
import hotelhub.payment.PaymentReceipt;
import hotelhub.pricing.StandardPricingPolicy;
import hotelhub.pricing.StandardVatPolicy;
import hotelhub.repository.InMemoryBookingRepository;
import hotelhub.service.BookingAvailability;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class NoShowUndoTest {
    private final Clock clock = Clock.fixed(LocalDate.of(2026, 3, 10).atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC);
    private final InMemoryBookingRepository bookings = new InMemoryBookingRepository();
    private final BookingAvailability availability = new BookingAvailability(bookings);
    private final SimpleBookingEventPublisher events = new SimpleBookingEventPublisher();
    private final Room room = new SingleRoom("101", RoomStatus.AVAILABLE);

    @Test
    void undoingANoShowIsRefusedWhenTheRoomWasBookedAgain() {
        Booking noShow = confirmedBooking();
        MarkNoShowCommand command = new MarkNoShowCommand(noShow, events, clock, availability);
        command.execute();
        confirmedBooking();

        assertThrows(UndoNotAvailableException.class, command::undo);
        assertEquals(BookingStatus.NO_SHOW, noShow.status());
    }

    @Test
    void undoingANoShowRestoresTheConfirmedBookingWhenTheRoomIsFree() {
        Booking noShow = confirmedBooking();
        MarkNoShowCommand command = new MarkNoShowCommand(noShow, events, clock, availability);
        command.execute();

        command.undo();

        assertEquals(BookingStatus.CONFIRMED, noShow.status());
    }

    private Booking confirmedBooking() {
        Booking booking = new BookingBuilder(clock, new StandardVatPolicy())
                .guest(new Guest("Guest", new Email("guest@example.com"), null, MembershipLevel.REGULAR))
                .room(room)
                .stay(new DateRange(LocalDate.of(2026, 3, 10), LocalDate.of(2026, 3, 12)))
                .build(new StandardPricingPolicy());
        booking.confirmPayment(new PaymentReceipt("TEST", booking.id()));
        bookings.save(booking);
        return booking;
    }
}
