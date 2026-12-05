# Tally

A small Java library for running votes and elections: who may stand, who may vote, one vote each, withdrawals and cancellations. It has no runtime dependencies and targets Java 8.

Tally was extracted from [Democracy](https://github.com/Dans-Plugins/Democracy), a Minecraft plugin for faction elections, which uses it through its own storage and eligibility adapters. Nothing in Tally knows about Minecraft.

## Status

Early (0.1.0-SNAPSHOT). Today Tally runs one election per scope with single-choice ballots and reports the votes each choice holds. Counting methods and closing an election with a result are next (see [Roadmap](#roadmap)).

## What Tally is not

Tally is a rules and counting engine. **It is not a certified voting system**, and on its own it is not suitable for public elections. Those also need voter authentication, a secret ballot, coercion resistance, a paper trail and an audit process, and usually legal certification. Good uses: clubs, societies, unions, games, community polls, classroom demonstrations, and recounting published cast-vote records.

## Using it

```java
ElectionStore store = new InMemoryElectionStore();   // or your own database-backed store
Eligibility roll = new OpenEligibility();             // or your own electoral roll
Elections elections = VotingService.create(store, roll);

VoterId chair = VoterId.of("chair");
elections.start(chair, "book-club");

elections.nominate(VoterId.of("ann"), "book-club");
CastOutcome outcome = elections.cast(VoterId.of("bob"), "book-club", Elections.choiceFor(VoterId.of("ann")));
// CAST, ALREADY_VOTED, UNKNOWN_CHOICE, NOT_ELIGIBLE or NO_ELECTION: refusals are values, not exceptions
```

Add it with [JitPack](https://jitpack.io/#Preponderous-Software/tally):

```xml
<repository>
    <id>jitpack.io</id>
    <url>https://jitpack.io</url>
</repository>

<dependency>
    <groupId>com.github.Preponderous-Software</groupId>
    <artifactId>tally</artifactId>
    <version>main-SNAPSHOT</version>
</dependency>
```

## Design

Tally is a pure core behind ports. Everything outside (storage, the electoral roll, ids, time) goes through a small interface you can replace.

```
your code → VotingService → core.Elections → ports ← adapters
```

| Port | Question it answers | Included adapter |
|---|---|---|
| `ElectionStore` | Which election runs in this scope? Keep this change. | `InMemoryElectionStore` |
| `Eligibility` | May this person vote, stand or administer here? | `OpenEligibility` |
| `IdSource` | What id does a new election get? | `RandomUuidIds` |
| `java.time.Clock` | What time is it? | `Clock.systemDefaultZone()` |

- To add a store, write one class that implements `ElectionStore` and a test that extends `ElectionStoreContract`.
- `model`, `ports` and `core` import nothing outside themselves except the JDK, and each port or adapter file holds one type. `VotingArchitectureTest` enforces both.

## Roadmap

- Closing an election, with a result that explains each round
- Counting methods: plurality, approval, instant-runoff, single transferable vote under named rule sets, Borda, Condorcet (Schulze). Each will be tested against published real counts.
- A secret ballot: keeping who voted separate from what they voted for
- Auditable tie-breaking (a seeded draw, or a lot drawn by an official)

## Building

```
mvn verify
```

## License

[MIT](LICENSE)
