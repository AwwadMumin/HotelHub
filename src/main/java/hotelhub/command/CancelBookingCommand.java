package hotelhub.command;

import hotelhub.booking.state.BookingState;
import hotelhub.exception.UndoNotAllowedException;
import hotelhub.model.Booking;
import hotelhub.model.Money;
import hotelhub.service.BookingService;

public class CancelBookingCommand implements Command {
    private final BookingService service;
    private final Booking booking;
    private BookingState stateBefore;
    private Money refund = Money.ZERO;

    public CancelBookingCommand(BookingService service, Booking booking) {
        this.service = service;
        this.booking = booking;
    }

    @Override
    public void execute() {
        BookingState state = booking.state();
        refund = service.cancel(booking);
        stateBefore = state;
    }

    @Override
    public void undo() {
        if (!refund.equals(Money.ZERO)) {
            throw new UndoNotAllowedException("a refund of " + refund
                    + " has already been paid to the guest for booking " + booking.id());
        }
        service.ensureAvailable(booking); // the dates may have been taken meanwhile
        booking.transitionTo(stateBefore);
        service.publish(booking);
    }

    public Money refund() {
        return refund;
    }

    @Override
    public String description() {
        return "cancel booking " + booking.id();
    }
}
