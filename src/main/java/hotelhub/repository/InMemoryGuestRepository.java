package hotelhub.repository;

import hotelhub.model.Email;
import hotelhub.model.Guest;

import java.util.*;

public class InMemoryGuestRepository implements GuestRepository {
    private final Map<Email, Guest> items = new LinkedHashMap<>();

    @Override
    public void save(Guest item) {
        items.put(item.email(), item);
    }

    @Override
    public Optional<Guest> findByEmail(Email key) {
        return Optional.ofNullable(items.get(key));
    }

    @Override
    public List<Guest> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(items.values()));
    }
}
