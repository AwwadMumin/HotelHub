package hotelhub.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import hotelhub.exception.InvalidStayException;

/** A stay as the half-open interval [checkIn, checkOut). */
public record DateRange(LocalDate checkIn, LocalDate checkOut) {
    public DateRange {
        Objects.requireNonNull(checkIn, "checkIn");
        Objects.requireNonNull(checkOut, "checkOut");
        if (!checkOut.isAfter(checkIn)) {
            throw new InvalidStayException("Check-out must be after check-in");
        }
    }

    public int nights() {
        return Math.toIntExact(ChronoUnit.DAYS.between(checkIn, checkOut));
    }

    public boolean overlaps(DateRange other) {
        return checkIn.isBefore(other.checkOut) && other.checkIn.isBefore(checkOut);
    }

    @Override
    public String toString() {
        return checkIn + " to " + checkOut;
    }
}
