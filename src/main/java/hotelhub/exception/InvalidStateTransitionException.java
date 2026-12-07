package hotelhub.exception;

import hotelhub.model.BookingStatus;

public class InvalidStateTransitionException extends HotelException {
    public InvalidStateTransitionException(BookingStatus status, String action) {
        super("Invalid state transition: cannot " + action + " a " + status + " booking");
    }

    public InvalidStateTransitionException(String reason) {
        super("Invalid state transition: " + reason);
    }
}
