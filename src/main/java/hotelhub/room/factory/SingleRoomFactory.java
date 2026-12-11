package hotelhub.room.factory;

import hotelhub.model.room.Room;
import hotelhub.model.room.RoomStatus;
import hotelhub.model.room.SingleRoom;

/** Factory Method for single rooms. */
public final class SingleRoomFactory implements RoomFactory {
    @Override public Room create(String number, RoomStatus status) {
        return new SingleRoom(number, status);
    }
}
