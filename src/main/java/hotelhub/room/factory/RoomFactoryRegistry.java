package hotelhub.room.factory;

import hotelhub.exception.UnknownRoomTypeException;
import hotelhub.model.room.DoubleRoom;
import hotelhub.model.room.Room;
import hotelhub.model.room.RoomStatus;
import hotelhub.model.room.SingleRoom;
import hotelhub.model.room.SuiteRoom;
import java.util.Locale;
import java.util.Map;
import java.util.function.BiFunction;

/** Registry-backed factory; adding a room type does not change the loader. */
public final class RoomFactoryRegistry implements RoomFactory {
    private final Map<String, BiFunction<String, RoomStatus, Room>> creators = Map.of(
            "SINGLE", SingleRoom::new,
            "DOUBLE", DoubleRoom::new,
            "SUITE", SuiteRoom::new);

    @Override
    public Room create(String type, String number, RoomStatus status) {
        String key = type.trim().toUpperCase(Locale.ROOT);
        BiFunction<String, RoomStatus, Room> creator = creators.get(key);
        if (creator == null) {
            throw new UnknownRoomTypeException("Unknown room type: " + type);
        }
        return creator.apply(number, status);
    }
}
