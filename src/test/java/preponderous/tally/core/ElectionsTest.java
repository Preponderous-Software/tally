package preponderous.tally.core;

import preponderous.tally.adapters.InMemoryElectionStore;
import preponderous.tally.model.CancelOutcome;
import preponderous.tally.model.CastOutcome;
import preponderous.tally.model.ChoiceId;
import preponderous.tally.model.Election;
import preponderous.tally.model.ElectionId;
import preponderous.tally.model.NominationOutcome;
import preponderous.tally.model.StartOutcome;
import preponderous.tally.model.VoterId;
import preponderous.tally.model.WithdrawalOutcome;
import preponderous.tally.ports.Eligibility;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ElectionsTest {
    private static final String SCOPE = "Red";
    private final VoterId officer = VoterId.of("officer");
    private final VoterId ann = VoterId.of("ann");
    private final VoterId bob = VoterId.of("bob");
    private final ChoiceId annOnBallot = Elections.choiceFor(ann);
    private final ChoiceId bobOnBallot = Elections.choiceFor(bob);

    private InMemoryElectionStore store;
    private FakeEligibility eligibility;
    private Elections elections;
    private int nextId;

    /** Everyone may vote and stand; only those listed may administer; anyone can be barred. */
    private static final class FakeEligibility implements Eligibility {
        final Set<VoterId> administrators = new HashSet<>();
        final Set<VoterId> barred = new HashSet<>();

        @Override
        public boolean mayVote(VoterId voter, String scope) {
            return !barred.contains(voter);
        }

        @Override
        public boolean mayStand(VoterId candidate, String scope) {
            return !barred.contains(candidate);
        }

        @Override
        public boolean mayAdminister(VoterId person, String scope) {
            return administrators.contains(person);
        }
    }

    @BeforeEach
    void setUp() {
        store = new InMemoryElectionStore();
        eligibility = new FakeEligibility();
        eligibility.administrators.add(officer);
        Clock clock = Clock.fixed(Instant.parse("2026-12-04T22:00:00Z"), ZoneOffset.UTC);
        elections = new Elections(store, eligibility, () -> ElectionId.of("e" + (++nextId)), clock);
    }

    private Election current() {
        return elections.electionIn(SCOPE).get();
    }

    @Test
    void anAdministratorStartsAnElectionStampedWithTheClockAndANewId() {
        assertEquals(StartOutcome.STARTED, elections.start(officer, SCOPE));

        assertEquals(ElectionId.of("e1"), current().id());
        assertEquals(LocalDateTime.of(2026, 12, 4, 22, 0), current().createdAt());
        assertEquals(officer, current().createdBy());
    }

    @Test
    void onlyAnAdministratorMayStartOrCancel() {
        assertEquals(StartOutcome.NOT_AUTHORISED, elections.start(ann, SCOPE));
        elections.start(officer, SCOPE);

        assertEquals(CancelOutcome.NOT_AUTHORISED, elections.cancel(ann, SCOPE));
        assertTrue(elections.electionIn(SCOPE).isPresent());
    }

    @Test
    void oneElectionRunsPerScope() {
        elections.start(officer, SCOPE);

        assertEquals(StartOutcome.ALREADY_RUNNING, elections.start(officer, SCOPE));
        assertEquals(StartOutcome.STARTED, elections.start(officer, "Blue"));
    }

    @Test
    void aStoreThatRefusesTheNewElectionReadsAsAlreadyRunning() {
        Elections sameIdEveryTime = new Elections(store, eligibility, () -> ElectionId.of("same"), Clock.systemUTC());
        sameIdEveryTime.start(officer, "Blue");

        assertEquals(StartOutcome.ALREADY_RUNNING, sameIdEveryTime.start(officer, SCOPE));
    }

    @Test
    void cancellingDiscardsTheElectionAndFreesTheScope() {
        elections.start(officer, SCOPE);

        assertEquals(CancelOutcome.CANCELLED, elections.cancel(officer, SCOPE));
        assertFalse(elections.electionIn(SCOPE).isPresent());
        assertEquals(CancelOutcome.NO_ELECTION, elections.cancel(officer, SCOPE));
        assertEquals(StartOutcome.STARTED, elections.start(officer, SCOPE));
    }

    @Test
    void someoneStandsOnceAndOnlyWhileAnElectionRuns() {
        assertEquals(NominationOutcome.NO_ELECTION, elections.nominate(ann, SCOPE));
        elections.start(officer, SCOPE);

        assertEquals(NominationOutcome.NOMINATED, elections.nominate(ann, SCOPE));
        assertEquals(NominationOutcome.ALREADY_CANDIDATE, elections.nominate(ann, SCOPE));
        assertEquals(1, current().choices().size());
    }

    @Test
    void someoneBarredFromStandingIsRefused() {
        elections.start(officer, SCOPE);
        eligibility.barred.add(ann);

        assertEquals(NominationOutcome.NOT_ELIGIBLE, elections.nominate(ann, SCOPE));
        assertFalse(current().hasChoice(annOnBallot));
    }

    @Test
    void aVoteIsCastOnceForAChoiceOnTheBallot() {
        elections.start(officer, SCOPE);
        elections.nominate(ann, SCOPE);

        assertEquals(CastOutcome.UNKNOWN_CHOICE, elections.cast(bob, SCOPE, bobOnBallot));
        assertEquals(CastOutcome.CAST, elections.cast(bob, SCOPE, annOnBallot));
        assertEquals(CastOutcome.ALREADY_VOTED, elections.cast(bob, SCOPE, annOnBallot));
        assertEquals(1, current().votesFor(annOnBallot).size());
    }

    @Test
    void aVoteNeedsARunningElectionAndAnEligibleVoter() {
        assertEquals(CastOutcome.NO_ELECTION, elections.cast(bob, SCOPE, annOnBallot));
        elections.start(officer, SCOPE);
        elections.nominate(ann, SCOPE);
        eligibility.barred.add(bob);

        assertEquals(CastOutcome.NOT_ELIGIBLE, elections.cast(bob, SCOPE, annOnBallot));
        assertFalse(current().hasVoted(bob));
    }

    @Test
    void withdrawingDiscardsTheVotesButTheVotersStayVoted() {
        elections.start(officer, SCOPE);
        elections.nominate(ann, SCOPE);
        elections.cast(bob, SCOPE, annOnBallot);

        assertEquals(WithdrawalOutcome.WITHDRAWN, elections.withdraw(ann, SCOPE));

        assertFalse(current().hasChoice(annOnBallot));
        assertTrue(current().votesFor(annOnBallot).isEmpty());
        assertTrue(current().hasVoted(bob));
        assertEquals(WithdrawalOutcome.NOT_A_CANDIDATE, elections.withdraw(ann, SCOPE));
    }

    @Test
    void withdrawingNeedsARunningElection() {
        assertEquals(WithdrawalOutcome.NOT_A_CANDIDATE, elections.withdraw(ann, SCOPE));
    }

    @Test
    void theElectionHandedOutIsASnapshot() {
        elections.start(officer, SCOPE);

        current().addChoice(annOnBallot);

        assertTrue(current().choices().isEmpty());
    }
}
