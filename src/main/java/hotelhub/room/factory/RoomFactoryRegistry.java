package hotelhub.room.factory;

import hotelhub.exception.UnknownRoomTypeException;
import hotelhub.model.room.Room;
import hotelhub.model.room.RoomStatus;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/** Selects the type-specific factory for a room definition. */
public final class RoomFactoryRegistry {
    private final Map<String, RoomFactory> factories;

    public RoomFactoryRegistry() {
        this(Map.of(
                "SINGLE", new SingleRoomFactory(),
                "DOUBLE", new DoubleRoomFactory(),
                "SUITE", new SuiteRoomFactory()));
    }

    public RoomFactoryRegistry(Map<String, RoomFactory> factories) {
        this.factories = Map.copyOf(Objects.requireNonNull(factories));
    }

    public Room create(String type, String number, RoomStatus status) {
        String key = type.trim().toUpperCase(Locale.ROOT);
        RoomFactory factory = factories.get(key);
        if (factory == null) {
            throw new UnknownRoomTypeException("Unknown room type: " + type);
        }
        return factory.create(number, status);
    }
}
