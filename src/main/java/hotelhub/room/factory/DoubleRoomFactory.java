package hotelhub.room.factory;

import hotelhub.model.room.DoubleRoom;
import hotelhub.model.room.Room;
import hotelhub.model.room.RoomStatus;

/** Factory Method for double rooms. */
public final class DoubleRoomFactory implements RoomFactory {
    @Override public Room create(String number, RoomStatus status) {
        return new DoubleRoom(number, status);
    }
}
