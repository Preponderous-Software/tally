package preponderous.tally.model;

/** What came of asking to start an election. */
public enum StartOutcome {
    STARTED,
    /** The person may not administer elections in this scope. */
    NOT_AUTHORISED,
    /** An election is already running in this scope. */
    ALREADY_RUNNING
}
