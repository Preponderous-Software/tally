package preponderous.tally.model;

import java.util.Objects;

/**
 * Something a ballot can choose: a candidate, or an option on a question. Opaque, like {@link VoterId}.
 * Compared by value.
 */
public final class ChoiceId {
    private final String value;

    private ChoiceId(String value) {
        this.value = Objects.requireNonNull(value, "value");
    }

    public static ChoiceId of(String value) {
        return new ChoiceId(value);
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof ChoiceId && value.equals(((ChoiceId) other).value);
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
