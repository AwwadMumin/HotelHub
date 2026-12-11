package hotelhub.time;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;

/** Clock that keeps real time until the demo date is explicitly adjusted. */
public final class AdjustableClock extends Clock {
    private final AtomicReference<Instant> currentInstant;
    private final ZoneId zone;

    public AdjustableClock(Instant initialInstant, ZoneId zone) {
        this.currentInstant = new AtomicReference<>(Objects.requireNonNull(initialInstant));
        this.zone = Objects.requireNonNull(zone);
    }

    public void setToday(LocalDate date) {
        currentInstant.set(Objects.requireNonNull(date).atStartOfDay(zone).toInstant());
    }

    @Override public ZoneId getZone() { return zone; }
    @Override public Clock withZone(ZoneId newZone) {
        return new AdjustableClock(instant(), Objects.requireNonNull(newZone));
    }
    @Override public Instant instant() { return currentInstant.get(); }
}
