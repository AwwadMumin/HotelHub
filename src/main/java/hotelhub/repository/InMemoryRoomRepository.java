package hotelhub.repository;
import hotelhub.model.room.Room;
import java.util.*;
public final class InMemoryRoomRepository implements RoomRepository {
 private final Map<String,Room> items=new LinkedHashMap<>();
 public void save(Room r){items.put(r.number(),r);} public Optional<Room> find(String n){return Optional.ofNullable(items.get(n));}
 public List<Room> findAll(){return List.copyOf(items.values());}
}
