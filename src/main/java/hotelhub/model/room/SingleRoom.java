package hotelhub.model.room;
import hotelhub.model.Money;
public final class SingleRoom extends Room {
    public SingleRoom(String number, RoomStatus status) { super(number, status); }
    @Override public Money charges(int nights) { return RoomRates.SINGLE_PER_NIGHT.times(nights); }
    @Override public String typeName() { return "Single"; }
}
