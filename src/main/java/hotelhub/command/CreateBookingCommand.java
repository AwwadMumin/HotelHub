package hotelhub.command;

import hotelhub.exception.UndoNotAllowedException;
import hotelhub.model.Booking;
import hotelhub.model.BookingStatus;
import hotelhub.repository.BookingRepository;
import hotelhub.service.BookingService;

public class CreateBookingCommand implements Command {
    private final BookingService service;
    private final BookingRepository bookings;
    private final Booking booking;

    public CreateBookingCommand(BookingService service, BookingRepository bookings, Booking booking) {
        this.service = service;
        this.bookings = bookings;
        this.booking = booking;
    }

    @Override
    public void execute() {
        service.book(booking);
    }

    @Override
    public void undo() {
        if (booking.status() != BookingStatus.PENDING) {
            throw new UndoNotAllowedException("booking " + booking.id() + " is already " + booking.status());
        }
        bookings.remove(booking.id());
    }

    @Override
    public String description() {
        return "create booking " + booking.id();
    }
}
