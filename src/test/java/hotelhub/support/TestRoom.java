package hotelhub.support;

import hotelhub.model.Money;
import hotelhub.model.room.Room;
import hotelhub.model.room.RoomStatus;

public class TestRoom extends Room {
    public TestRoom(String number, RoomStatus status) {
        super(number, status);
    }

    @Override
    public Money charges(int nights) {
        return Money.of("80").times(nights);
    }
}
