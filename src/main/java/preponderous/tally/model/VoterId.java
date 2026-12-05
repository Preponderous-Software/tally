package preponderous.tally.model;

import java.util.Objects;

/**
 * A person who can vote, stand or administer. Opaque: a player's UUID, a membership number, an electoral-roll number.
 * Compared by value.
 */
public final class VoterId {
    private final String value;

    private VoterId(String value) {
        this.value = Objects.requireNonNull(value, "value");
    }

    public static VoterId of(String value) {
        return new VoterId(value);
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof VoterId && value.equals(((VoterId) other).value);
    }

    @Override
    public int hashCode() {
        return value.hashCode();
    }

    @Override
    public String toString() {
        return value;
    }
}
