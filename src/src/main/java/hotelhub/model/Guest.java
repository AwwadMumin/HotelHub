package hotelhub.model;

import java.util.Objects;
import java.util.Optional;
import hotelhub.exception.InvalidGuestException;

public final class Guest {
    private final String name;
    private final Email email;
    private final String phone;
    private final MembershipLevel level;

    /** @param phone may be null or blank when the guest has none */
    public Guest(String name, Email email, String phone, MembershipLevel level) {
        if (name == null || name.isBlank()) {
            throw new InvalidGuestException("Guest name is required");
        }
        this.name = name;
        this.email = Objects.requireNonNull(email, "email");
        this.phone = phone == null || phone.isBlank() ? null : phone;
        this.level = Objects.requireNonNull(level, "level");
    }

    public String name() { return name; }
    public Email email() { return email; }
    public Optional<String> phone() { return Optional.ofNullable(phone); }
    public MembershipLevel level() { return level; }
}
