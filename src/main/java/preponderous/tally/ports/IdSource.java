package preponderous.tally.ports;

import preponderous.tally.model.ElectionId;

/**
 * Hands out ids for new elections.
 *
 * <p>Contract: never returns an id it has returned before, and should not return one a store
 * already holds. Never blocks for long and never throws.
 */
public interface IdSource {

    ElectionId newElectionId();
}
