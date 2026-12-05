package preponderous.tally;

import preponderous.tally.adapters.RandomUuidIds;
import preponderous.tally.core.Elections;
import preponderous.tally.ports.ElectionStore;
import preponderous.tally.ports.Eligibility;

import java.time.Clock;

/**
 * Composition root of Tally: builds {@link Elections} with the production defaults
 * for the ports a caller rarely chooses (random UUID ids, the system clock). The store and the
 * eligibility rules are always the caller's choice.
 *
 * <pre>
 * callers (commands) → VotingService → core.Elections → ports ← adapters
 * </pre>
 *
 * <table>
 *   <caption>Ports and adapters</caption>
 *   <tr><th>Port</th><th>Adapters included</th></tr>
 *   <tr><td>{@code ElectionStore}</td><td>{@code InMemoryElectionStore}</td></tr>
 *   <tr><td>{@code Eligibility}</td><td>{@code OpenEligibility}</td></tr>
 *   <tr><td>{@code IdSource}</td><td>{@code RandomUuidIds}</td></tr>
 *   <tr><td>{@code java.time.Clock} (JDK)</td><td>{@code Clock.systemDefaultZone()}</td></tr>
 * </table>
 *
 * <p>To add a new kind of store (or roll): write one class implementing the port in
 * {@code adapters/}, make it pass the port's contract test, and pass it in here.
 *
 * <p>Nothing in {@code model}, {@code core} or {@code ports} may depend on {@code adapters} or on
 * anything outside the JDK; {@code VotingArchitectureTest} enforces it.
 */
public final class VotingService {

    private VotingService() {
    }

    public static Elections create(ElectionStore store, Eligibility eligibility) {
        return new Elections(store, eligibility, new RandomUuidIds(), Clock.systemDefaultZone());
    }
}
