package preponderous.tally;

import preponderous.tally.model.ChoiceId;
import preponderous.tally.model.Election;
import preponderous.tally.model.ElectionId;
import preponderous.tally.model.VoterId;
import preponderous.tally.ports.ElectionStore;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The {@link ElectionStore} contract. Every store implementation extends this with its own
 * {@link #newStore()}. Ids are UUIDs so that stores keyed by UUID can pass too.
 */
public abstract class ElectionStoreContract {

    protected abstract ElectionStore newStore();

    private static Election election(String scope) {
        return new Election(ElectionId.of(UUID.randomUUID().toString()), scope,
                LocalDateTime.of(2026, 12, 4, 22, 0), VoterId.of(UUID.randomUUID().toString()));
    }

    private static String person() {
        return UUID.randomUUID().toString();
    }

    @Test
    void anEmptyStoreHasNoElectionInAnyScope() {
        assertFalse(newStore().findIn("Red").isPresent());
    }

    @Test
    void anAddedElectionIsFoundInItsScopeWithItsIdentity() {
        ElectionStore store = newStore();
        Election election = election("Red");

        assertTrue(store.add(election));

        Election found = store.findIn("Red").get();
        assertEquals(election.id(), found.id());
        assertEquals(election.createdAt(), found.createdAt());
        assertEquals(election.createdBy(), found.createdBy());
        assertFalse(store.findIn("Blue").isPresent());
    }

    @Test
    void anElectionWithAnIdAlreadyStoredIsRefused() {
        ElectionStore store = newStore();
        Election election = election("Red");
        store.add(election);

        assertFalse(store.add(new Election(election.id(), "Blue", election.createdAt(), election.createdBy())));
        assertFalse(store.findIn("Blue").isPresent());
    }

    @Test
    void whatFindReturnsIsACopyUntilItIsUpdated() {
        ElectionStore store = newStore();
        store.add(election("Red"));

        Election copy = store.findIn("Red").get();
        copy.addChoice(ChoiceId.of(person()));

        assertTrue(store.findIn("Red").get().choices().isEmpty());
        store.update(copy);
        assertEquals(1, store.findIn("Red").get().choices().size());
    }

    @Test
    void anUpdateKeepsChoicesVotersAndVotesInOrder() {
        ElectionStore store = newStore();
        store.add(election("Red"));
        Election election = store.findIn("Red").get();
        ChoiceId first = ChoiceId.of(person());
        ChoiceId second = ChoiceId.of(person());
        VoterId a = VoterId.of(person());
        VoterId b = VoterId.of(person());
        election.addChoice(first);
        election.addChoice(second);
        election.recordVote(a, second);
        election.recordVote(b, first);

        store.update(election);

        Election found = store.findIn("Red").get();
        assertEquals(election.choices(), found.choices());
        assertEquals(election.voters(), found.voters());
        assertEquals(election.votesFor(first), found.votesFor(first));
        assertEquals(election.votesFor(second), found.votesFor(second));
    }

    @Test
    void aWithdrawnChoiceLosesItsVotesButItsVotersStayRecorded() {
        ElectionStore store = newStore();
        store.add(election("Red"));
        Election election = store.findIn("Red").get();
        ChoiceId choice = ChoiceId.of(person());
        VoterId voter = VoterId.of(person());
        election.addChoice(choice);
        election.recordVote(voter, choice);
        store.update(election);

        election.removeChoice(choice);
        store.update(election);

        Election found = store.findIn("Red").get();
        assertFalse(found.hasChoice(choice));
        assertTrue(found.votesFor(choice).isEmpty());
        assertTrue(found.hasVoted(voter));
    }

    @Test
    void aRemovedElectionIsGoneAndItsScopeIsFree() {
        ElectionStore store = newStore();
        Election election = election("Red");
        store.add(election);

        store.remove(election);

        assertFalse(store.findIn("Red").isPresent());
        assertTrue(store.add(election("Red")));
    }
}
