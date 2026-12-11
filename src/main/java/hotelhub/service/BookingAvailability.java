package hotelhub.service;

import hotelhub.exception.RoomNotAvailableException;
import hotelhub.model.DateRange;
import hotelhub.model.room.Room;
import hotelhub.repository.BookingRepository;
import java.util.Objects;

/** Central room-date availability rule shared by creation, payment, and undo. */
public final class BookingAvailability {
    private final BookingRepository bookings;

    public BookingAvailability(BookingRepository bookings) {
        this.bookings = Objects.requireNonNull(bookings);
    }

    public void ensureAvailable(Room room, DateRange stay, String exceptBookingId) {
        boolean conflict = bookings.findAll().stream()
                .filter(existing -> !existing.id().equals(exceptBookingId))
                .anyMatch(existing -> existing.room().number().equals(room.number())
                        && existing.blocksRoomDates()
                        && existing.stay().overlaps(stay));
        if (conflict) {
            throw new RoomNotAvailableException("Room is not available for those dates");
        }
    }
}
