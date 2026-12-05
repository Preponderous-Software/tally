package preponderous.tally.adapters;

import preponderous.tally.model.ElectionId;
import preponderous.tally.ports.IdSource;

import java.util.UUID;

/** {@link IdSource} that uses a random (version 4) UUID for each election. */
public final class RandomUuidIds implements IdSource {

    @Override
    public ElectionId newElectionId() {
        return ElectionId.of(UUID.randomUUID().toString());
    }
}
