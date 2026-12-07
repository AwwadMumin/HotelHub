package hotelhub.booking;

import hotelhub.exception.BookingValidationException;
import hotelhub.model.*;
import hotelhub.model.room.RoomStatus;
import hotelhub.support.TestRoom;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class BookingBuilderTest {
    private final BookingBuilder builder =
            new BookingBuilder((room, stay, level, extras) -> Money.of("231.42"), () -> "B1");
    private final Guest guest = new Guest("Sara", new Email("sara@mail.com"), null, MembershipLevel.SILVER);
    private final LocalDate day = LocalDate.of(2027, 11, 5);

    @Test
    void buildsAPendingBookingWithItsExtrasAndPrice() {
        Booking booking = builder.guest(guest).room(new TestRoom("201", RoomStatus.AVAILABLE))
                .stay(day, day.plusDays(2)).extra(Extra.EXTRA_BED).specialRequests(" quiet ").build();
        assertEquals(BookingStatus.PENDING, booking.status());
        assertEquals(Set.of(Extra.EXTRA_BED), booking.extras());
        assertEquals("quiet", booking.specialRequests());
        assertEquals(Money.of("231.42"), booking.total());
    }

    @Test
    void rejectsMissingFieldsAndBadDates() {
        assertThrows(BookingValidationException.class, builder::build);
        builder.guest(guest).room(new TestRoom("201", RoomStatus.AVAILABLE)).stay(day, day);
        assertThrows(BookingValidationException.class, builder::build);
    }
}
