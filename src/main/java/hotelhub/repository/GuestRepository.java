package hotelhub.repository;

import hotelhub.model.Email;
import hotelhub.model.Guest;

import java.util.List;
import java.util.Optional;

public interface GuestRepository {
    void save(Guest guest);
    Optional<Guest> findByEmail(Email email);
    List<Guest> findAll();
}
