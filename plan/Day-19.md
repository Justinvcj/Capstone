# Day 19 — Sprint 4 · Increment 2: Test suite (JUnit 5 + Mockito)

**Course topics:** testing fundamentals, JUnit 5, Mockito.
**Excel capstone column:** unit tests for business rules, analytics, DAO/service with DAO mocked; green suite + coverage = part of DoD.
**Case-study tasks:** S4-T7 (TC01–TC09), S4-T8 (TC10 latency).

## Goal
≥ 25 tests, all green, every case-study requirement on tests met.

## Agent does (say: `execute Day 19`)
Branch `feature/test-suite`.
1. Fill gaps so these exist and pass (CHECKLIST §B maps each to a class):
   - TC01, TC02, TC06 in `MergeUtilTest` / `EditOperationPolymorphismTest`.
   - TC03 `@ParameterizedTest @ValueSource(ints = {119, 120, 121})` (or `@CsvSource` with expected closed/open) in `StaleSessionSweeperTest`.
   - TC04, TC05 (`assertThrows` + `assertEquals(message)`), TC09 in `CollabEngineTest` with `@ExtendWith(MockitoExtension.class)`, `@Mock ICollabSpaceService dao`, `verify(dao, times(1)).openSession(1, 2)`.
   - TC07 `ConvergenceTest`: fixed set of ≥ 20 concurrent ops (same baseRevision), apply in ≥ 50 seeded random orders → all final texts equal. Plus a multi-threaded variant: ops submitted from several threads, final text equals the sequential result.
   - TC08 `CollabAnalyticsTest`: normal, empty, ties.
   - TC10 `LatencyTest`: 30 editors, 10 docs (3 per doc), 1 s warm-up, 5 s measured, `assertTrue(latency.max() < 300ms)` and every op delivered to every other session (count check). `@Timeout(30)`.
   - Every exception: throws + does-not-throw.
2. Mockito/JDK 25 agent setup in surefire if needed (BUGS B-R3).
3. `@DisplayName` on each test with its TC id; `@Nested` groups where it helps.
4. Count tests; if < 25, add meaningful ones (validation edge cases, lock overlap edges, restore round-trip, throughput window).
5. Update CHECKLIST §B, DIFFS (test count).

## Verify
```powershell
mvn test
```
Paste the surefire summary: `Tests run: N, Failures: 0, Errors: 0` with N ≥ 25. Run TC10 three times in a row — must pass every time.

## YOU do manually
1. Break something on purpose (e.g. flip the tie-break) and watch TC01/TC07 fail, then revert. That's how you prove to yourself the tests test something.
2. Push. Stand-up.

## Understand it
- `@Test`, `@BeforeEach`, `@ParameterizedTest`, `@Nested`, `@Timeout`, `@Tag`.
- Mock vs stub vs spy; `when(...).thenReturn` vs `verify`.
- Why service tests must not hit the DB.
- Why the latency test uses a warm-up and `nanoTime`.
- What makes a test flaky and how you avoided it.
