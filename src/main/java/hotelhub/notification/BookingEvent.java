package hotelhub.notification;

import hotelhub.model.BookingStatus;
import hotelhub.model.Guest;

/** Snapshot of a booking at the moment its state changed. */
public record BookingEvent(String bookingId, BookingStatus status, Guest guest, String roomNumber, boolean housekeepingRequired) {
}
