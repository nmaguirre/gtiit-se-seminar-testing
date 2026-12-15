# Lab 2 report: Property-Based Testing and Random Test Generation

Team members: Ranze Feng(999025166)<feng25285@gtiit.edu.cn>, Hongchen Zhao(999025752)<zhao25320@gtiit.edu.cn>

## 1. Randoop runs

| Run (tag) | repOK written? | Sequences | Error tests | Regression tests | Distinct problems revealed by the error tests |
|---|---|---|---|---|---|
| Baseline (`tests-v1`) |83/91 |100%/100% |99%/97% | n/a | n/a |
| After improving coverage (`tests-v2`) |88/95 |100%/100% |99%/99% | n/a | n/a |
| After fixing bugs (`fixed`) |97/97 |100%/100% |99%/99% |96% |91% |
| Final (`final`) |100/100 |100%/100% |99%/99% |96% |97% |
| `randoop-v1` | no | | | | |
| `randoop-v2` | yes | | | | |
| After the fixes (`final`) | yes | | | | |

Exceptions that Randoop recorded as expected in `randoop-v1`, and whether the specification really allows them:

| Exception | Method | Expected, according to the specification? |
|---|---|---|
| | | |

## 2. Representation invariants

The invariant of `Board`, one clause per line, with the reason each clause must hold:

-

## 3. Generators

What the generators produce, measured on 1,000 values (add the categories you counted):

| Generator | Version | Sizes | Full grids | Grids with two equal neighbours | Largest tile seen | ... |
|---|---|---|---|---|---|---|
| `GridGenerator` | sample | | | | | |
| `GridGenerator` | yours | | | | | |
| `CellGenerator` | sample | n/a | n/a | n/a | | |
| `CellGenerator` | yours | n/a | n/a | n/a | | |

## 4. Properties

| Class | Property | Kind (invariant, postcondition, metamorphic, consistency, sequences, ...) | Bugs it revealed |
|---|---|---|---|
| | | | |

## 5. Bugs found

| Issue | Summary | Class and method | Found by (Randoop, property, unit test) | Regression test |
|---|---|---|---|---|
| #1 | `isLosingBoard()` does not correctly check the last column. | `Board.isLosingBoard()` | `losingBoardDetectsVerticalMergeInLastColumn` | Identifying that the loop stopped at `c < size - 1`, so it never checked the last column. |
| #2 |Board constructor should not accept zero-sized board |`Board` constructor with `size` |`BoardTest.constructorRejectsZeroSize` |Find the specification. |
| #3 |Moving cells without merge does not treat as a successful move |All `move*` methods in `Board` |`BoardTest.minimumBoardWithoutMerge` and `moveLeftNotMerge` and other non-merge directions |Find the root cause since it is a reference issue between boards, this behavior is not the root cause. |
| #4 |Copy constructor does not copy every cell in the grid of the board |Copy constructor of `Board` |`TestBoard.copyConstructor` |Find out why the cells are identical between previous and current board. |
| #5 |`moveRight()` adds only one source tile's value to the score when two tiles merge. |`Board.moveRight()` |`BoardTest.CheckValueAfterMove` |The merged tile was correct, but the score was `2` instead of `4`; comparing the score update with the other movement methods revealed that it added the original tile value rather than the merged value. |
| #6 |`addRandomTile()` never generates a tile with value 4 because `nextInt(10)` cannot return a value greater than 9. |`Board.addRandomTile()` |`BoardTest.addRandomTileCanAddA4ToAnEmptyCell` |The test's fake `Random` returned 10, outside the contract of `nextInt(10)`, which masked the bug. Using the valid boundary value 9 exposed it. |

## 6. Which technique found which bug

Mark each cell with "yes", "no", or "only after ..." (for instance, "only after improving the generator").

| Bug (issue) | Your Lab 1 tests | Randoop without repOK | Randoop with repOK | Your properties |
|---|---|---|---|---|
| `Cell` | 39 | Changed conditional boundary: `value > 0` to `value >= 0` | Equivalent | When `value == 0`, the subsequent modulo check is false, so this mutation does not change observable behavior and cannot be killed by a test. |
| `Board` | 252 | Changed conditional boundary: `row >= size` to `row > size` | Killed by a new test | `setCellAtPositiveOutboundedPosition` checks `row == board.getSize()` and requires the exact `IndexOutOfBoundsException`; the mutation instead causes an `ArrayIndexOutOfBoundsException`. |
| `Board` | 425 ，471，510，556 | Changed conditional boundary: `merged.size() < size` to `merged.size() <= size` | Equivalent | The mutation adds one extra empty cell when the list is already full, but only the first `size` elements are written back, so observable behavior is unchanged. |
| `Board` | 225 | Removed call | Equivalent | Access to element out of bound throws `ArrayIndexOutOfBoundsException`, which is the same as in `validatePosition` since the size of grid and the size recorded in `Board` are equal. |
| `Board` | 582 | Removed call | Killed by a new test | Conversion between `HashSet` and `ArrayList` is not consistent between different modification operation and order, so sorting into a deterministic order is necessary to keep consistency between different board of the same random generator. We use a managed random generator to observe that the order is sorted and the order of tile is picked in a consistent way in `addRandomTile`. |

The `moveRight()` scoring bug in Issue #5 was exposed by a direct score assertion in `CheckValueAfterMove` and has been fixed. It is separate from the surviving mutants listed above.
| #1 | | | | |

## 7. Regression (Phase 5)

How many of the regression tests generated in `randoop-v2` failed on your fixed code? Group the failures by
cause, and say for each group whether it is a regression or a frozen bug.

| Cause | Failing tests | Regression or frozen bug? |
|---|---|---|
| | | |

## 8. Reflection

Answer briefly.

1. Which bugs did your first test suite (`tests-v1`) find, and which ones did you find only later? What made
   the difference?

Bugs recorded in issues #1 to #4 are all found in `test-v1`. The random-tile probability bug was identified later while reviewing the deterministic test: its fake `Random` returned 10 for `nextInt(10)`, even though the valid range is 0 through 9. Correcting the test to use 9 exposed the faulty boundary condition.

2. Did any bug survive a test suite with high coverage? Why could the suite execute the faulty code without
   failing?

Yes. The random-tile bug survived because the test used an invalid `nextInt(10)` result, 10, so it did not test the actual upper boundary of the valid range. This shows that deterministic test doubles must respect the API contract.

3. Which bug was hardest to debug? How did the debugger help (or not)?

The one with the copy constructor and clone of objects (issue #4). The debugger helps tracing shared references between objects.

4. Which kinds of tests or test-design techniques would you use first next time?

I would use boundary-value tests with valid inputs at the edges of an API's range. For `nextInt(10)`, the boundary values are 0 and 9, not 10. I would also check the resulting tile values directly and use repeated trials only when validating probability distributions.
1. Which bugs did Randoop find without `repOK()`? Which ones only with it? Why could the others escape it?
2. Which bugs did only your properties find? What did the property, or the generator, need for that?
3. Did a generator change make a property fail that had passed before? What did your measurements show?
4. Did one of your properties turn out to be wrong? How did you notice?
5. Which technique would you use first on similar code, and why?
