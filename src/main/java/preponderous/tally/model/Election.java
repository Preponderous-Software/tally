package preponderous.tally.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * One election: who started it, in which scope, the choices on the ballot, who has voted and the
 * votes each choice holds. Plain state with no rules: the rules live in
 * {@link preponderous.tally.core.Elections}, which is the only code that should call the
 * mutators.
 *
 * <p>The {@code scope} says whose election it is: one election runs per scope at a time. The
 * scope can be a ward, a club, a faction in a game, or a poll's channel.
 *
 * <p>The ballot is not secret yet: a vote records its voter. A model that keeps
 * who voted apart from what they voted for is planned.
 */
public final class Election {
    private final ElectionId id;
    private final String scope;
    private final LocalDateTime createdAt;
    private final VoterId createdBy;
    private final List<ChoiceId> choices = new ArrayList<>();
    private final List<VoterId> voters = new ArrayList<>();
    private final Map<ChoiceId, List<VoterId>> votes = new LinkedHashMap<>();

    public Election(ElectionId id, String scope, LocalDateTime createdAt, VoterId createdBy) {
        this.id = Objects.requireNonNull(id, "id");
        this.scope = Objects.requireNonNull(scope, "scope");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
        this.createdBy = Objects.requireNonNull(createdBy, "createdBy");
    }

    public ElectionId id() {
        return id;
    }

    public String scope() {
        return scope;
    }

    public LocalDateTime createdAt() {
        return createdAt;
    }

    public VoterId createdBy() {
        return createdBy;
    }

    /** The choices in the order they were added. */
    public List<ChoiceId> choices() {
        return Collections.unmodifiableList(choices);
    }

    /** Everyone who has voted, in the order they voted, including voters whose choice was later withdrawn. */
    public List<VoterId> voters() {
        return Collections.unmodifiableList(voters);
    }

    public boolean hasChoice(ChoiceId choice) {
        return choices.contains(choice);
    }

    public boolean hasVoted(VoterId voter) {
        return voters.contains(voter);
    }

    /** The voters whose vote this choice holds, in the order they voted. Empty for an unknown choice. */
    public List<VoterId> votesFor(ChoiceId choice) {
        List<VoterId> list = votes.get(choice);
        return list == null ? Collections.<VoterId>emptyList() : Collections.unmodifiableList(list);
    }

    /** An independent copy of this election's state. */
    public Election copy() {
        Election copy = new Election(id, scope, createdAt, createdBy);
        for (ChoiceId choice : choices) {
            copy.addChoice(choice);
        }
        for (VoterId voter : voters) {
            copy.addVoter(voter);
        }
        for (Map.Entry<ChoiceId, List<VoterId>> entry : votes.entrySet()) {
            for (VoterId voter : entry.getValue()) {
                copy.recordVote(voter, entry.getKey());
            }
        }
        return copy;
    }

    /** Adds a choice with no votes. False when it is already on the ballot. */
    public boolean addChoice(ChoiceId choice) {
        if (choices.contains(choice)) {
            return false;
        }
        choices.add(choice);
        votes.put(choice, new ArrayList<VoterId>());
        return true;
    }

    /**
     * Takes a choice off the ballot and discards the votes it held. Its voters stay recorded as
     * having voted, so they cannot vote again in this election. False when it was not on the ballot.
     */
    public boolean removeChoice(ChoiceId choice) {
        if (!choices.remove(choice)) {
            return false;
        }
        votes.remove(choice);
        return true;
    }

    /** Records that the voter has voted, without a vote. For stores rebuilding saved state. */
    public boolean addVoter(VoterId voter) {
        if (voters.contains(voter)) {
            return false;
        }
        voters.add(voter);
        return true;
    }

    /** Records the voter as having voted and adds their vote to the choice, which must be on the ballot. */
    public void recordVote(VoterId voter, ChoiceId choice) {
        if (!choices.contains(choice)) {
            throw new IllegalArgumentException("Not on the ballot: " + choice);
        }
        addVoter(voter);
        List<VoterId> list = votes.get(choice);
        if (!list.contains(voter)) {
            list.add(voter);
        }
    }
}
