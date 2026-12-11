package hotelhub.room.factory;
import hotelhub.model.room.Room;
import hotelhub.model.room.RoomStatus;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import hotelhub.exception.InvalidRoomConfigurationException;
public final class RoomLoader {
    private final RoomFactoryRegistry factory;
    public RoomLoader(RoomFactoryRegistry factory) { this.factory = factory; }
    public List<Room> load(Path path) throws IOException {
        try (var lines = Files.lines(path)) {
            return lines.map(String::trim).filter(s -> !s.isEmpty() && !s.startsWith("#")).map(line -> {
                String[] p = line.split(";");
                if (p.length < 2 || p.length > 3) {
                    throw new InvalidRoomConfigurationException("Invalid room row: " + line);
                }
                RoomStatus status;
                try {
                    status = p.length == 3
                            ? RoomStatus.valueOf(p[2].trim().toUpperCase(Locale.ROOT))
                            : RoomStatus.AVAILABLE;
                } catch (IllegalArgumentException exception) {
                    throw new InvalidRoomConfigurationException("Invalid room status in row: " + line);
                }
                return factory.create(p[0], p[1].trim(), status);
            }).toList();
        }
    }
}
