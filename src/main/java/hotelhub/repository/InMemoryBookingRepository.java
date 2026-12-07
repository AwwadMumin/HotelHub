package hotelhub.repository;

import hotelhub.model.Booking;

import java.util.*;

public class InMemoryBookingRepository implements BookingRepository {
    private final Map<String, Booking> items = new LinkedHashMap<>();
    private int sequence;

    @Override
    public String nextId() {
        return "B" + (++sequence);
    }

    @Override
    public void remove(String id) {
        items.remove(id);
    }

    @Override
    public void save(Booking item) {
        items.put(item.id(), item);
    }

    @Override
    public Optional<Booking> findById(String key) {
        return Optional.ofNullable(items.get(key));
    }

    @Override
    public List<Booking> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(items.values()));
    }
}
