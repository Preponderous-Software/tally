package preponderous.tally.model;

import java.util.Objects;

/**
 * An election, unique among all elections a store holds.
 * Compared by value.
 */
public final class ElectionId {
    private final String value;

    private ElectionId(String value) {
        this.value = Objects.requireNonNull(value, "value");
    }

    public static ElectionId of(String value) {
        return new ElectionId(value);
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof ElectionId && value.equals(((ElectionId) other).value);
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
