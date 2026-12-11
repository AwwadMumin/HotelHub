package hotelhub.room.factory;
import hotelhub.model.room.*;
import java.util.Map;
import java.util.function.BiFunction;
import hotelhub.exception.UnknownRoomTypeException;
public final class DefaultRoomFactory implements RoomFactory {
    private final Map<String, BiFunction<String, RoomStatus, Room>> creators = Map.of(
        "SINGLE", SingleRoom::new, "DOUBLE", DoubleRoom::new, "SUITE", SuiteRoom::new);
    @Override public Room create(String type, String number, RoomStatus status) {
        var creator = creators.get(type.trim().toUpperCase());
        if (creator == null) throw new UnknownRoomTypeException("Unknown room type: " + type);
        return creator.apply(number, status);
    }
}
