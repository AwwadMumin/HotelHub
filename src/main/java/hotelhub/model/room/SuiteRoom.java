package hotelhub.model.room;
import hotelhub.model.Money;
public final class SuiteRoom extends Room {
    public SuiteRoom(String number, RoomStatus status) { super(number, status); }
    @Override public Money charges(int nights) {
        Money roomRate = RoomRates.SUITE_PER_NIGHT.times(nights);
        Money butlerService = RoomRates.SUITE_BUTLER_SERVICE.times(nights);
        return roomRate.plus(butlerService).plus(RoomRates.SUITE_WELCOME_BASKET);
    }
    @Override public String typeName() { return "Suite"; }
}
