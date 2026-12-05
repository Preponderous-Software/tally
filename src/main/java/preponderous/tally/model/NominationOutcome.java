package preponderous.tally.model;

/** What came of someone asking to stand as a candidate. */
public enum NominationOutcome {
    NOMINATED,
    /** No election is running in this scope. */
    NO_ELECTION,
    /** They are already on the ballot. */
    ALREADY_CANDIDATE,
    /** The person may not stand in this scope. */
    NOT_ELIGIBLE
}
