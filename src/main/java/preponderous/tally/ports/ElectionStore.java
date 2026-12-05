package preponderous.tally.ports;

import preponderous.tally.model.Election;

import java.util.Optional;

/**
 * Where elections are kept.
 *
 * <p>Contract:
 * <ul>
 *   <li>{@link #findIn} returns a copy: changing it changes nothing in the store until it is passed
 *       to {@link #update}. How scopes are compared (exactly, ignoring case, ...) is the store's
 *       choice and must be the same in every method.</li>
 *   <li>{@link #add}, {@link #update} and {@link #remove} persist the change before returning. A
 *       failure to persist is the store's to report (for example to a log); the change still holds
 *       in memory, so the caller carries on. They may block on I/O.</li>
 *   <li>Not thread-safe: call from one thread, or synchronise around the store.</li>
 * </ul>
 */
public interface ElectionStore {

    /** The election running in the scope, if there is one. */
    Optional<Election> findIn(String scope);

    /** Adds a new election. False, and nothing stored, when one with the same id is already stored. */
    boolean add(Election election);

    /** Replaces the stored election that has this election's id with this state. */
    void update(Election election);

    /** Discards the election with this election's id, with all its votes. */
    void remove(Election election);
}
