package hotelhub.room.factory;

import static org.junit.jupiter.api.Assertions.assertThrows;

import hotelhub.exception.InvalidRoomConfigurationException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class RoomLoaderTest {
    @TempDir
    Path temporaryDirectory;

    @Test
    void invalidRoomStatusUsesTheApplicationConfigurationException() throws IOException {
        Path roomsFile = temporaryDirectory.resolve("rooms.txt");
        Files.writeString(roomsFile, "SINGLE;101;BROKEN\n");
        RoomLoader loader = new RoomLoader(new RoomFactoryRegistry());

        assertThrows(InvalidRoomConfigurationException.class, () -> loader.load(roomsFile));
    }
}
