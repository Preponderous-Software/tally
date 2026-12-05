package preponderous.tally.adapters;

import preponderous.tally.ElectionStoreContract;
import preponderous.tally.ports.ElectionStore;

class InMemoryElectionStoreTest extends ElectionStoreContract {

    @Override
    protected ElectionStore newStore() {
        return new InMemoryElectionStore();
    }
}
