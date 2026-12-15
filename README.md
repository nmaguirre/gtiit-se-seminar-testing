# Lab 2: Property-Based Testing and Random Test Generation

Seminar in Software Engineering

## Overview

This repository contains a new version of the 2048 game from Lab 1. All the bugs of Lab 1 have been fixed, and
the code has been changed in three ways:

- **Faster queries.** `Board` now keeps two derived values up to date: the number of empty cells
  (`emptyCount`) and the largest value on the board (`maxValue`). `hasEmptyCells()`, `isFull()`,
  `getMaxValue()`, `isWinningBoard()` and `isLosingBoard()` read them instead of scanning the grid.
- **Faster merges.** `Cell.mergeWith` creates the merged cell without validating its value again, and
  `Cell.MAX_VALUE` (2<sup>30</sup>) is the largest value a cell can hold.
- **Reproducible boards.** The new constructor `Board(int size, long seed)` builds the same board, and adds the
  same random tiles, every time it is called with the same arguments.

These changes were written in a hurry, and **the code contains new bugs**. We do not tell you how many there
are or where they are. This time you will look for them with two techniques from the lecture on random test
generation:

1. **Property-based testing** with [junit-quickcheck](https://pholser.github.io/junit-quickcheck/), the Java
   version of QuickCheck: you state general properties of the code, and the tool checks them on many generated
   inputs.
2. **Feedback-directed random test generation** with [Randoop](https://randoop.github.io/randoop/): the tool
   builds random sequences of calls to `Cell` and `Board`, and checks contracts on the objects they create,
   including the **representation invariants** (`repOK()`) that you will write.

## Learning objectives

- Write representation invariants, and use them both as runtime checks and as test oracles.
- Write properties of different kinds (invariants, postconditions, metamorphic relations, consistency between
  operations, properties of sequences of operations) and the generators that feed them.
- Measure what a generator produces, and aim it at the interesting parts of the input domain.
- Use Randoop, and interpret what it produces: error-revealing tests, regression tests, and exceptions it
  classified as expected.
- Turn the failures that the tools report into minimal regression tests, then locate and fix the faults.
- Compare the techniques: which bugs does each one find, and why?

## Getting started

You need **JDK 21 or newer**, **Maven 3.6 or newer**, and a Bash shell for the scripts (on Windows, use Git Bash,
which comes with Git for Windows, or WSL).

```bash
scripts/get-tools.sh   # once: downloads Randoop into lib/ (Maven cannot download it)
mvn test               # compiles everything and runs the sample tests and properties
```

Run `scripts/get-tools.sh` **before the first build**. The code uses Randoop's `@CheckRep` annotation, so it
does not compile until `lib/randoop-all-4.3.4.jar` is there. The jar is not committed (`.gitignore` excludes
`*.jar`), so every clone of the repository needs the script once. If GitHub is slow or blocked on your network,
download the zip whose URL the script prints with a browser, and run
`RANDOOP_ZIP=path/to/randoop-4.3.4.zip scripts/get-tools.sh`.

You may copy your Lab 1 tests (`CellTest`, `BoardTest`) into this repository: the public API is the same, plus
the new constructor and `repOK()`. Note which of them fail, if any, and why.

Commit early and often, and use the tags requested below.

## What is new in the code

| Where | What |
|---|---|
| `Board` fields `emptyCount` and `maxValue` | The derived values. Read their documentation: it says exactly what they must hold. |
| `Board(int size, long seed)` | Reproducible boards. Randoop builds its boards with it. |
| `Cell.MAX_VALUE`, `Cell.mergeWith` | Largest cell value; merging uses a private constructor that skips the checks. |
| `Cell.repOK()`, `Board.repOK()` | Stubs that always return `true`, annotated with `@CheckRep`. You write them in Phase 2. |
| `src/test/java/.../Grid.java` | An immutable description of a board, for properties (see below). |
| `src/test/java/.../CellGenerator.java`, `GridGenerator.java` | Sample junit-quickcheck generators. You improve them in Phase 3. |
| `src/test/java/.../CellProperties.java`, `BoardProperties.java` | Sample properties. You add yours in Phase 3. |
| `scripts/`, `randoop/` | Scripts that download and run Randoop, and Randoop's settings. |

## junit-quickcheck in brief

A property is a JUnit 4 test method with parameters, in a class run by `JUnitQuickcheck`:

```java
@RunWith(JUnitQuickcheck.class)
public class BoardProperties {

    @Property(trials = 200)   // default: 100 trials
    public void movesKeepTheSumOfTheTiles(@From(GridGenerator.class) Grid grid, Direction direction) {
        Board board = grid.toBoard();
        board.move(direction);
        assertEquals(sum(grid.cells()), sum(values(board)));
        assertTrue(board.repOK());
    }
}
```

- Every parameter is generated. Primitives, strings, enums (such as `Direction`) and collections have built-in
  generators; constrain them with annotations such as `@InRange(minInt = 1, maxInt = 30)` or `@Size(max = 20)`.
  For other types, write a `Generator<T>` and name it with `@From(...)`. Annotations also work inside generic
  types: `@Size(max = 30) List<@InRange(minInt = 0, maxInt = 3) Integer> moves`.
- `assumeTrue(condition)` (from `org.junit.Assume`) discards a trial whose input does not fit the property.
- Properties receive a `Grid`, not a `Board`. A board is mutable and a property usually changes it, but when a
  property fails, junit-quickcheck shrinks the input it generated, after the property has run. So the input must
  not change. `grid.toBoard()` builds a new board each time it is called.
- When a property fails, junit-quickcheck **shrinks** the input, if its generator supports it (override
  `doShrink`), and reports `With arguments: [...]` and `Seeds for reproduction: [...]`. To replay a failure,
  add `@When(seed = ...L)` to the parameter, with the seed it printed.
- junit-quickcheck shrinks **assertion failures** only. When the code under test throws an exception, it
  reports "Unexpected error" with the original, unshrunk input. To get a small counterexample, catch the
  exception in the property and call `fail(...)`.

The lecture used jqwik. The ideas are the same:

| Lecture (jqwik) | junit-quickcheck |
|---|---|
| `@Property` (1000 tries) | `@Property` (100 trials), in a class annotated `@RunWith(JUnitQuickcheck.class)` |
| `@ForAll` on each parameter | nothing: every parameter is generated |
| `@IntRange(min = 1, max = 30)` | `@InRange(minInt = 1, maxInt = 30)` |
| `Arbitraries`, `@Provide` | a class extending `Generator<T>`, used with `@From(...)` |
| `map`, `filter`, `flatMap`, `oneOf`, `frequencyOf` | `Gen.map`, `filter`, `flatMap`, `Gen.oneOf`, `Gen.frequency`, or plain Java inside `generate(...)` |
| `Assume.that(...)` | `assumeTrue(...)` |
| integrated shrinking | shrinking written in the generator (`doShrink`) |
| edge cases mixed in | none: generate them yourself |
| `Statistics.collect(...)` | none: count by hand (Phase 3.1) |

## Randoop in brief

```bash
scripts/run-randoop.sh    # generates tests in src/randoop/java/randoopTests (about 2 minutes)
mvn test -Prandoop        # runs your tests and properties, plus the generated tests
```

The script compiles the code, runs Randoop on `Cell` and `Board` (the classes listed in `randoop/classes.txt`)
until it has built 2,000 sequences, and writes two kinds of test classes:

- `ErrorTest*.java`: sequences that violate one of Randoop's contracts. For instance, `o.equals(o)` must be
  `true` and `o.equals(null)` `false`, equal objects must have equal hash codes, `toString()` must not throw, a
  `NullPointerException` must not occur when no argument is `null`, and every `@CheckRep` method (your
  `repOK()`) must return `true`. **Each error test is worth investigating.**
- `RegressionTest*.java`: the other sequences, with assertions that record what the code returned or threw.
  They pass on the code they were generated from, by construction.

The run is reproducible: the same code gives the same tests. `SEQUENCES=5000 scripts/run-randoop.sh` builds more
sequences, and `scripts/run-randoop.sh --randomseed=7` gives a different (but also reproducible) run. The files
in `randoop/` set what Randoop may call: `omit-methods.txt` keeps it away from the constructors without a seed,
whose random tiles would make the generated tests flaky, and `literals.txt` adds small board sizes to the values
it tries. You may extend `literals.txt`.

## Phase 1: Randoop out of the box

1. Run `scripts/run-randoop.sh`, then `mvn test -Prandoop`.
2. Read the generated tests. How long are they? What do the assertions in the regression tests check?
3. For each error test, if there are any: which contract does it violate? Reduce it by hand to the few
   statements that matter, and decide whether it reveals a bug. If it does, report it (see Phase 4).
4. Search the regression tests for exceptions that Randoop recorded as **expected**
   (`// Expected exception.`). Randoop treats most exceptions as the sign of an invalid input. Is every one of
   them really expected, according to the specification?
5. Record the numbers (sequences, error tests, regression tests) in `REPORT.md`.

Commit and tag your work as `randoop-v1`. Commit the generated tests that you analysed.

## Phase 2: Representation invariants

1. Implement `Cell.repOK()`. Its invariant is stated in the class documentation of `Cell`.
2. Write the representation invariant of `Board` in its class documentation, where it says `TODO (Lab 2)`, and
   implement `Board.repOK()`. Think about every field: what must always hold for `size`, `grid`, its rows and its
   cells, `random`, `score`, `emptyCount` and `maxValue`? What can you say about the score, given how it grows?
3. `repOK()` must not change the object, and must return `false` rather than throw.
4. Write a few unit tests showing that `repOK()` accepts valid boards (built in every possible way).
5. Run Randoop again (`scripts/run-randoop.sh`) and analyse the new error tests as in Phase 1.

Commit and tag your work as `randoop-v2`.

## Phase 3: Properties

### 3.1 Generators

Study the sample generators `CellGenerator` and `GridGenerator`.

1. **Measure** what they produce. Write a small JUnit test that generates 1,000 values and counts them by
   category, for instance (`SourceOfRandomness` is in `com.pholser.junit.quickcheck.random`):

   ```java
   GridGenerator generator = new GridGenerator();
   SourceOfRandomness random = new SourceOfRandomness(new Random(1));
   for (int i = 0; i < 1000; i++) {
       Grid grid = generator.generate(random, null);
       // count: sizes, full grids, grids with two equal neighbours, largest tile, ...
   }
   ```

   Which boards can the sample generators never produce? Which interesting situations do they produce rarely?
2. **Improve** them, so that every valid input can be generated and the interesting situations come up often.
   The lecture's advice applies: stack generators, aim them at what matters, and keep some uniform choices so
   that unexpected cases still appear.
3. Add **shrinking** to `GridGenerator` (override `doShrink`), so that failures come with small boards.

Record the measurements, before and after, in `REPORT.md`.

### 3.2 Properties of `Cell`

Write at least **4** properties of `Cell`, in `CellProperties`.

### 3.3 Properties of `Board`

Write at least **8** properties of `Board`, in `BoardProperties`. Include at least one of each kind:

- an **invariant**: something that holds after every operation (`repOK()` is a good start);
- a **postcondition**: what one operation guarantees;
- a **metamorphic relation**: how the results of related inputs are related (think of the four directions);
- **consistency between operations**: what the queries must answer, given the cells;
- a property of **sequences of operations**: generate a list of operations and check after each one.

Some questions to start from: What does a move never change? How is moving left related to moving right, or
moving up to moving left? What may `addRandomTile()` change, and what not? When exactly is a board lost? What
must `equals` and `hashCode` do with copies of a board, and with objects of other classes?

When a property fails, first make sure that the property itself is right: is it what the specification says?
Then reduce the counterexample (shrinking helps) to a minimal JUnit test, and report the bug (Phase 4).

Commit and tag your work as `properties`.

## Phase 4: Bug reports and fixes

For **each** bug found by Randoop, by a property or by a test:

1. Write the **smallest JUnit test** that reproduces it, in `CellTest` or `BoardTest`: a reduced Randoop error
   test or a shrunk counterexample, with an assertion that states the specified behaviour.
2. **Open an issue** with the *Bug report* template, saying which technique found the bug.
3. **Locate the fault** with the debugger, and explain how it produces a wrong state and how that state becomes
   the failure you observed.
4. **Fix** it with the smallest change that meets the specification. Commit the fix on its own, with a message
   that references the issue (`Fix #3: ...`), and close the issue.
5. Rerun your tests and properties (`mvn test`) and the generated tests (`mvn test -Prandoop`). The error tests
   of the bugs you fixed must now pass. Some regression tests may fail: keep them for Phase 5.

The bugs are in the code, not in the specifications. Do not change any Javadoc (except the representation
invariant of `Board`), and do not change the signatures of public methods.

Commit and tag your work as `fixed`.

## Phase 5: Regression

1. Run the regression tests that Randoop generated in Phase 2, on the buggy code, against your fixed code
   (`git checkout randoop-v2 -- src/randoop/java` restores them; then `mvn test -Prandoop`). How many fail?
   Group the failures by cause, and decide for each group: is it a regression, or did the recorded tests freeze
   a bug that you fixed?
2. Generate a new regression suite on the fixed code, and check that it passes.

Commit and tag your work as `final`.

## Deliverables

- Your repository, with the tags `randoop-v1`, `randoop-v2`, `properties`, `fixed` and `final`.
- Your `repOK()` implementations, generators and properties, and the generated tests you analysed.
- One issue per bug, closed by the commit that fixes it, and one regression test per bug.
- `REPORT.md` completed.

## Command summary

| Goal | Command | Output |
|---|---|---|
| Download Randoop (once per clone) | `scripts/get-tools.sh` | `lib/randoop-all-4.3.4.jar` |
| Run tests and properties | `mvn test` | console, `target/surefire-reports` |
| Generate tests with Randoop | `scripts/run-randoop.sh` | `src/randoop/java/randoopTests` |
| Also run the generated tests | `mvn test -Prandoop` | console, `target/surefire-reports` |
| Coverage (add `-Prandoop` to include Randoop's tests) | `mvn clean test -Dmaven.test.failure.ignore=true jacoco:report` | `target/site/jacoco/index.html` |
| Play | `mvn compile exec:java` | terminal |
