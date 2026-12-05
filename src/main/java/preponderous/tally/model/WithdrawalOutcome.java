package preponderous.tally.model;

/** What came of a candidate asking to withdraw. */
public enum WithdrawalOutcome {
    /** They are off the ballot, and the votes they held are discarded. */
    WITHDRAWN,
    /** No election is running in this scope, or they are not on its ballot. */
    NOT_A_CANDIDATE
}
