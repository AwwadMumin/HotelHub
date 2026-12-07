package hotelhub.pricing;

import hotelhub.model.DateRange;
import hotelhub.model.Extra;
import hotelhub.model.MembershipLevel;
import hotelhub.model.Money;
import hotelhub.model.room.Room;

import java.util.Set;

/** Final price of a stay under the active policy: extras, adjustments, VAT, rounding. */
public interface BookingPricer {
    Money totalFor(Room room, DateRange stay, MembershipLevel level, Set<Extra> extras);
}
