package preponderous.tally;

import org.junit.jupiter.api.Test;
import preponderous.tally.adapters.InMemoryElectionStore;
import preponderous.tally.adapters.OpenEligibility;
import preponderous.tally.core.Elections;
import preponderous.tally.model.CastOutcome;
import preponderous.tally.model.VoterId;
import preponderous.tally.ports.ElectionStore;
import preponderous.tally.ports.Eligibility;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** The example in README.md, kept compiling and true. */
class ReadmeExampleTest {

    @Test
    void theReadmeExampleWorks() {
        ElectionStore store = new InMemoryElectionStore();
        Eligibility roll = new OpenEligibility();
        Elections elections = VotingService.create(store, roll);

        VoterId chair = VoterId.of("chair");
        elections.start(chair, "book-club");

        elections.nominate(VoterId.of("ann"), "book-club");
        CastOutcome outcome = elections.cast(VoterId.of("bob"), "book-club", Elections.choiceFor(VoterId.of("ann")));

        assertEquals(CastOutcome.CAST, outcome);
        assertEquals(1, elections.electionIn("book-club").get().votesFor(Elections.choiceFor(VoterId.of("ann"))).size());
    }
}
