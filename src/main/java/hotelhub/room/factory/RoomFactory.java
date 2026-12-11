package hotelhub.room.factory;

import hotelhub.model.room.Room;
import hotelhub.model.room.RoomStatus;

public interface RoomFactory {
    Room create(String number, RoomStatus status);
}
