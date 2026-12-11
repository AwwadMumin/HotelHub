package hotelhub.repository;
import hotelhub.model.Booking;
import java.util.*;
public final class InMemoryBookingRepository implements BookingRepository {
 private final Map<String,Booking> items=new LinkedHashMap<>();
 public void save(Booking b){items.put(b.id(),b);} public Optional<Booking> find(String id){return Optional.ofNullable(items.get(id));}
 public List<Booking> findAll(){return List.copyOf(items.values());}
 public void remove(String id){items.remove(id);}
}
