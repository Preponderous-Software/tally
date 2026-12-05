package preponderous.tally.model;

/** What came of asking to cancel the election in a scope. A cancelled election is discarded with its votes. */
public enum CancelOutcome {
    CANCELLED,
    /** The person may not administer elections in this scope. */
    NOT_AUTHORISED,
    /** No election is running in this scope. */
    NO_ELECTION
}
