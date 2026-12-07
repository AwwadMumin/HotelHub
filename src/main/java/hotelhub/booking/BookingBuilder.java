package hotelhub.booking;

import hotelhub.exception.BookingValidationException;
import hotelhub.model.*;
import hotelhub.model.room.Room;
import hotelhub.pricing.BookingPricer;

import java.time.LocalDate;
import java.util.EnumSet;
import java.util.Set;
import java.util.function.Supplier;

/** Builds one PENDING booking; {@link #build()} validates and prices it. */
public class BookingBuilder {
    private final BookingPricer pricer;
    private final Supplier<String> ids;
    private final Set<Extra> extras = EnumSet.noneOf(Extra.class);
    private Guest guest;
    private Room room;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private String specialRequests = "";

    public BookingBuilder(BookingPricer pricer, Supplier<String> ids) {
        this.pricer = pricer;
        this.ids = ids;
    }

    public BookingBuilder guest(Guest value) {
        this.guest = value;
        return this;
    }

    public BookingBuilder room(Room value) {
        this.room = value;
        return this;
    }

    public BookingBuilder stay(LocalDate from, LocalDate to) {
        this.checkIn = from;
        this.checkOut = to;
        return this;
    }

    public BookingBuilder extra(Extra value) {
        extras.add(value);
        return this;
    }

    public BookingBuilder specialRequests(String text) {
        this.specialRequests = text == null ? "" : text.trim();
        return this;
    }

    public Booking build() {
        require(guest != null, "A booking needs a guest");
        require(room != null, "A booking needs a room");
        require(checkIn != null && checkOut != null, "A booking needs check-in and check-out dates");
        require(checkOut.isAfter(checkIn), "Check-out must be after check-in");
        DateRange stay = new DateRange(checkIn, checkOut);
        Money total = pricer.totalFor(room, stay, guest.level(), Set.copyOf(extras));
        return new Booking(ids.get(), guest, room, stay, extras, specialRequests, total);
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new BookingValidationException(message);
        }
    }
}
