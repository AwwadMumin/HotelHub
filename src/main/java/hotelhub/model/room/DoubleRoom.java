package hotelhub.model.room;
import hotelhub.model.Money;
public final class DoubleRoom extends Room {
    public DoubleRoom(String number, RoomStatus status) { super(number, status); }
    @Override public Money charges(int nights) {
        return RoomRates.DOUBLE_PER_NIGHT.times(nights)
                .plus(RoomRates.DOUBLE_BREAKFAST_PER_NIGHT.times(nights));
    }
    @Override public String typeName() { return "Double"; }
}
