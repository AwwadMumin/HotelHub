package hotelhub.room.factory;

import hotelhub.model.room.Room;
import hotelhub.model.room.RoomStatus;
import hotelhub.model.room.SuiteRoom;

/** Factory Method for suites. */
public final class SuiteRoomFactory implements RoomFactory {
    @Override public Room create(String number, RoomStatus status) {
        return new SuiteRoom(number, status);
    }
}
