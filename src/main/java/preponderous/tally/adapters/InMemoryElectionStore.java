package preponderous.tally.adapters;

import preponderous.tally.model.Election;
import preponderous.tally.ports.ElectionStore;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * {@link ElectionStore} held in memory and lost when the process ends. Compares scopes exactly.
 * For tests, games and single-run tools; it is also the reference the store contract test checks.
 */
public final class InMemoryElectionStore implements ElectionStore {
    private final List<Election> elections = new ArrayList<>();

    @Override
    public Optional<Election> findIn(String scope) {
        for (Election election : elections) {
            if (election.scope().equals(scope)) {
                return Optional.of(election.copy());
            }
        }
        return Optional.empty();
    }

    @Override
    public boolean add(Election election) {
        if (indexOf(election) >= 0) {
            return false;
        }
        elections.add(election.copy());
        return true;
    }

    @Override
    public void update(Election election) {
        int index = indexOf(election);
        if (index >= 0) {
            elections.set(index, election.copy());
        }
    }

    @Override
    public void remove(Election election) {
        int index = indexOf(election);
        if (index >= 0) {
            elections.remove(index);
        }
    }

    private int indexOf(Election election) {
        for (int i = 0; i < elections.size(); i++) {
            if (elections.get(i).id().equals(election.id())) {
                return i;
            }
        }
        return -1;
    }
}
