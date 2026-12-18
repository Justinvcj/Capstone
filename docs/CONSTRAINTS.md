# CONSTRAINTS — what we may and may not do

Hard constraints come straight from the case study and are checked by the trainer. **Never break a hard constraint without writing it in `DIFFS.md` and asking the trainer.**

## 1. Hard constraints (case study)

### Product
- H1 Console-based, menu-driven. **No** web page, REST API, GUI.
- H2 Submission: single zip **or** GitHub link shared with trainer and Hexavarsity.
- H3 Follow OOP principles throughout.

### Technology
- H4 Java **JDK 21 or later** → we use **JDK 25 LTS** (course baseline).
- H5 Database **MySQL** (8.4 LTS per course) named exactly **`CollabSpaceDB`**.
- H6 Connectivity via **JDBC** (`java.sql.Connection`, `DriverManager`, `PreparedStatement`).
- H7 Settings file **`db.properties`** (host, db name, user, password, port).
- H8 Unit tests: **JUnit 5**; mocking: **Mockito**.
- H9 Method naming camelCase: `openSession()`, `getDocumentSnapshot()`…

### Structure (packages)
| Layer | Package | Contents |
|-------|---------|----------|
| entity | `com.collabspace.entity` | one class per table, no DB code |
| dao | `com.collabspace.dao` | `ICollabSpaceService` + `CollabSpaceServiceImpl` |
| exception | `com.collabspace.exception` | user-defined exceptions |
| util | `com.collabspace.util` | `PropertyUtil`, `DBConnection` |
| main | `com.collabspace.main` | `MainModule` (console app) |
| tests | `src/test/java` | unit tests |

### Database
- H10 Exactly the 5 tables and columns in `MODELS.md` §1 (we may add extra tables/columns only as documented extras).
- H11 PKs, FKs, constraints as specified; index on `EditOperation(DocumentID, AppliedAt)`.
- H12 ≥ 10 rows per table, ≥ 200 rows in `EditOperation`, every FK valid.

### Code rules
- H13 Entity classes: private fields, default + parameterised constructors, getters/setters, validation in setters/constructors.
- H14 `EditOperation` abstract with `InsertOperation` / `DeleteOperation`; polymorphic merge of a mixed list.
- H15 `ICollabSpaceService` has the **8** methods; `CollabSpaceServiceImpl` implements all with **parameterised queries**.
- H16 `CollabSpaceServiceImpl` has a **static** `connection` assigned in its constructor from `DBConnection.getConnection()`.
- H17 `PropertyUtil.getPropertyString()` static; `DBConnection` has static `connection` + static `getConnection()`.
- H18 Exceptions: `DocumentNotFoundException`, `SessionExpiredException` — `extends Exception`, suffix `Exception`, thrown from service/domain, **never from the menu**, all handled in `main`.
- H19 Wrapping a lower-level error keeps the cause: `super(message, cause)`.
- H20 Event recording uses a **parameterised JDBC batch**.
- H21 Multi-row atomic changes run in a **transaction**.
- H22 No hard-coded credentials; close resources when finished (try-with-resources for statements/result sets).

### Real-time
- H23 One **virtual thread** per simulated editor; bounded queue; worker pool.
- H24 Sweep every **30 s**; close sessions with no heartbeat for **≥ 2 min** (120 s closes, 119 s does not).
- H25 Presence aggregation and broadcast fan-out with **`CompletableFuture`** (`allOf`).
- H26 Latency submit→broadcast-to-all-others **< 300 ms** with **30 editors / 10 documents**, asserted in a unit test.

### Testing
- H27 ≥ 25 tests; TC01–TC10 present; service tests use a mocked DAO; ≥ 1 parameterised test; ≥ 1 test asserting type + message; per exception a "throws" and a "does not throw" test.

### Process
- H28 4 sprints; demo at end of each; Git tags `sprint-1`…`sprint-4`.
- H29 README with setup, DB scripts, run app & tests, screenshots.

## 2. Soft constraints (course plan / good practice)
- S1 Use Git from Day 1; branch per story from Day 12; PR review + one resolved merge conflict by Day 21 (course Git deliverable).
- S2 JIRA board with backlog, stories, story points (Days 3–4).
- S3 SQL deliverables for course days 5–10: reports, advanced reports, window functions, transactions, views, procedures, functions, cursor, triggers.
- S4 JaCoCo coverage report (course baseline mentions coverage awareness).
- S5 Dockerfile + deployment sketch (Day 23).
- S6 Keep each day's work committed the same day.

## 3. Environment constraints
- Windows 11, PowerShell; IntelliJ IDEA (or Eclipse); MySQL Workbench.
- Console ANSI clear-screen may not work in IntelliJ's run console → dashboard falls back to printing a separator (see `DECISIONS.md` D-14).
- Tests must not need a running MySQL, **except** integration tests tagged `@Tag("integration")` (excluded from the default `mvn test`).

## 4. Things the AI agent must never do
- Commit `db.properties` or any password.
- Change table/column names from the spec.
- Rename the 8 interface methods or the 2 required exceptions.
- Put SQL in entity classes or `MainModule`.
- Throw custom exceptions from the menu code.
- Mark a day done without running the day's verification steps.
