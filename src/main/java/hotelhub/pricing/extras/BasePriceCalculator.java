package hotelhub.pricing.extras;
import hotelhub.model.Money;
import hotelhub.model.room.Room;
public final class BasePriceCalculator implements PriceCalculator {
    private final Room room; private final int nights;
    public BasePriceCalculator(Room room, int nights) { this.room=room; this.nights=nights; }
    @Override public Money calculate() { return room.charges(nights); }
}
