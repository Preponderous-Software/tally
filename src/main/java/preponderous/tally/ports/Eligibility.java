package preponderous.tally.ports;

import preponderous.tally.model.VoterId;

/**
 * Who may do what in a scope: the electoral roll, the candidate rules and the returning officer.
 *
 * <p>Contract: answers from the current state of the world, without side effects. Never throws for
 * an unknown person or scope; the answer is then false. May be called on every command, so it
 * should not block for long.
 */
public interface Eligibility {

    /** Whether the person may vote in the scope's election. */
    boolean mayVote(VoterId voter, String scope);

    /** Whether the person may stand as a candidate in the scope's election. */
    boolean mayStand(VoterId candidate, String scope);

    /** Whether the person may start and cancel elections in the scope. */
    boolean mayAdminister(VoterId person, String scope);
}
