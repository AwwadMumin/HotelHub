package hotelhub.model;

import hotelhub.exception.InvalidEmailException;

import java.util.regex.Pattern;

public record Email(String value) {
    private static final Pattern FORMAT = Pattern.compile("[^@\\s]+@[^@\\s]+\\.[^@\\s]+");

    public Email {
        if (value == null || !FORMAT.matcher(value).matches()) {
            throw new InvalidEmailException(value);
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
