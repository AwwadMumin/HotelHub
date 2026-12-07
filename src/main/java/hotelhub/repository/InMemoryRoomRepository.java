package hotelhub.repository;

import hotelhub.model.room.Room;

import java.util.*;

public class InMemoryRoomRepository implements RoomRepository {
    private final Map<String, Room> items = new LinkedHashMap<>();

    @Override
    public void save(Room item) {
        items.put(item.number(), item);
    }

    @Override
    public Optional<Room> findByNumber(String key) {
        return Optional.ofNullable(items.get(key));
    }

    @Override
    public List<Room> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(items.values()));
    }
}
