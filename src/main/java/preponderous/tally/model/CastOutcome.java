package preponderous.tally.model;

/** What came of casting a vote. */
public enum CastOutcome {
    CAST,
    /** No election is running in this scope. */
    NO_ELECTION,
    /** The voter has already voted in this election. */
    ALREADY_VOTED,
    /** The choice is not on the ballot. */
    UNKNOWN_CHOICE,
    /** The person may not vote in this scope. */
    NOT_ELIGIBLE
}
