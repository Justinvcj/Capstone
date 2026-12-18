# MODELS — data model, domain model, value objects

## 1. Database (CollabSpaceDB, MySQL 8.4, InnoDB, utf8mb4)

### ER diagram
```mermaid
erDiagram
    User ||--o{ Document : owns
    User ||--o{ Session : opens
    Document ||--o{ Session : "edited in"
    Document ||--o{ EditOperation : has
    Session ||--o{ EditOperation : produces
    Document ||--o{ DocumentSnapshot : "versioned by"

    User {
        INT UserID PK
        VARCHAR50 FirstName
        VARCHAR50 LastName
        VARCHAR100 Email UK
    }
    Document {
        INT DocumentID PK
        VARCHAR150 Title
        INT OwnerID FK
        DATE CreatedAt
    }
    Session {
        INT SessionID PK
        INT DocumentID FK
        INT UserID FK
        DATETIME6 ConnectedAt
        DATETIME6 LastSeenAt
        VARCHAR20 Status "default Active"
    }
    EditOperation {
        BIGINT OperationID PK
        INT DocumentID FK
        INT SessionID FK
        VARCHAR10 OpType
        INT PositionIndex
        VARCHAR500 Content
        DATETIME6 AppliedAt
    }
    DocumentSnapshot {
        INT SnapshotID PK
        INT DocumentID FK
        MEDIUMTEXT SnapshotContent
        DATETIME TakenAt
    }
```

### Column definitions (exact)

| Table | Column | MySQL type | Constraint |
|-------|--------|-----------|------------|
| `User` | UserID | INT AUTO_INCREMENT | PK |
| | FirstName | VARCHAR(50) | NOT NULL |
| | LastName | VARCHAR(50) | NOT NULL |
| | Email | VARCHAR(100) | NOT NULL, UNIQUE, CHECK (Email LIKE '%_@_%._%') |
| `Document` | DocumentID | INT AUTO_INCREMENT | PK |
| | Title | VARCHAR(150) | NOT NULL, CHECK (CHAR_LENGTH(TRIM(Title)) > 0) |
| | OwnerID | INT | NOT NULL, FK → User(UserID) |
| | CreatedAt | DATE | NOT NULL, DEFAULT (CURRENT_DATE) |
| `Session` | SessionID | INT AUTO_INCREMENT | PK |
| | DocumentID | INT | NOT NULL, FK → Document |
| | UserID | INT | NOT NULL, FK → User |
| | ConnectedAt | DATETIME(6) | NOT NULL, DEFAULT CURRENT_TIMESTAMP(6) |
| | LastSeenAt | DATETIME(6) | NOT NULL, DEFAULT CURRENT_TIMESTAMP(6), CHECK (LastSeenAt >= ConnectedAt) |
| | Status | VARCHAR(20) | NOT NULL, DEFAULT 'Active', CHECK IN ('Active','Idle','Closed','Expired') |
| `EditOperation` | OperationID | BIGINT AUTO_INCREMENT | PK |
| | DocumentID | INT | NOT NULL, FK → Document |
| | SessionID | INT | NOT NULL, FK → Session |
| | OpType | VARCHAR(10) | NOT NULL, CHECK IN ('INSERT','DELETE') |
| | PositionIndex | INT | NOT NULL, CHECK (PositionIndex >= 0) |
| | Content | VARCHAR(500) | NOT NULL, CHECK (CHAR_LENGTH(Content) > 0) |
| | AppliedAt | DATETIME(6) | NOT NULL, DEFAULT CURRENT_TIMESTAMP(6) |
| | — | INDEX | `idx_editop_doc_applied (DocumentID, AppliedAt)` |
| `DocumentSnapshot` | SnapshotID | INT AUTO_INCREMENT | PK |
| | DocumentID | INT | NOT NULL, FK → Document |
| | SnapshotContent | MEDIUMTEXT | NOT NULL |
| | TakenAt | DATETIME(6)* | NOT NULL, DEFAULT CURRENT_TIMESTAMP(6) |

\* Spec says "timestamp". We use `DATETIME(6)` (no 2038 limit, no timezone conversion, µs needed so restore's two snapshots order correctly). Logged in `DIFFS.md`.

FK actions: `ON DELETE RESTRICT ON UPDATE CASCADE` everywhere (history must never silently vanish).

### Course-plan extras (Day 9–10, documented, optional for the case study)
- `SessionAudit(AuditID BIGINT PK, SessionID FK, OldStatus, NewStatus, ChangedAt DATETIME(6))` — filled by trigger.
- Views: `vw_live_presence`, `vw_document_activity`, `vw_session_summary`.
- Procedures: `sp_open_session`, `sp_submit_operation`, `sp_restore_version`, `sp_sweep_stale_sessions` (cursor). Function: `fn_document_op_count(docId)`.

### Seed data volumes
| Table | Rows |
|-------|------|
| User | 12 |
| Document | 10 |
| Session | 30 (mix of Active / Idle / Closed / Expired; some LastSeenAt older than 2 min) |
| EditOperation | 240 (~70 % INSERT / 30 % DELETE, spread over all docs, timestamps increasing) |
| DocumentSnapshot | 15 (≥ 1 per doc, a few docs with 2–3 versions) |

## 2. Java domain model

```mermaid
classDiagram
    class EditOperation {
        <<abstract>>
        -long operationId
        -int documentId
        -int sessionId
        -int positionIndex
        -String content
        -LocalDateTime appliedAt
        -int baseRevision  «transient»
        +getOpType() OpType*
        +applyTo(StringBuilder text)*
        +transformAgainst(EditOperation prior) List~EditOperation~*
        +length() int
    }
    class InsertOperation
    class DeleteOperation
    EditOperation <|-- InsertOperation
    EditOperation <|-- DeleteOperation

    class User { -int userId -String firstName -String lastName -String email +fullName() }
    class Document { -int documentId -String title -int ownerId -LocalDate createdAt }
    class Session { -int sessionId -int documentId -int userId -LocalDateTime connectedAt -LocalDateTime lastSeenAt -SessionStatus status +isOpen() +touch(Clock) +idleFor(Clock) Duration }
    class DocumentSnapshot { -int snapshotId -int documentId -String snapshotContent -LocalDateTime takenAt }
```

Double dispatch for transform (no `instanceof` in callers):
```java
// in InsertOperation
public List<EditOperation> transformAgainst(EditOperation prior) { return prior.transformInsert(this); }
// prior decides how to shift an insert / a delete:
abstract List<EditOperation> transformInsert(InsertOperation other);
abstract List<EditOperation> transformDelete(DeleteOperation other);
```

### Validation rules (in constructors/setters → `IllegalArgumentException`)
| Class | Rule |
|-------|------|
| User | names 1–50 chars non-blank; email ≤ 100, matches simple pattern |
| Document | title 1–150 non-blank; ownerId > 0 |
| Session | ids > 0; lastSeenAt ≥ connectedAt; status non-null |
| EditOperation | positionIndex ≥ 0; content 1–500 chars; documentId/sessionId > 0 |
| DocumentSnapshot | content non-null; documentId > 0 |

### Value objects (records — immutable)
```java
public record DocumentActivity(int documentId, String title, long operationCount) {}
public record PresenceEntry(int documentId, String title, List<String> editors) {
    public PresenceEntry { editors = List.copyOf(editors); }
}
public record SectionLock(int documentId, int start, int end, int sessionId) {
    public boolean overlaps(int s, int e) { return s < end && start < e; }
}
```

## 3. Java ↔ SQL type mapping
| SQL | Java | JDBC |
|-----|------|------|
| INT | int / Integer | `getInt` / `setInt` |
| BIGINT | long | `getLong` |
| VARCHAR / MEDIUMTEXT | String | `getString` |
| DATE | LocalDate | `getObject(col, LocalDate.class)` |
| DATETIME(6) | LocalDateTime | `getObject(col, LocalDateTime.class)` / `setObject` |
| Status VARCHAR | SessionStatus | `SessionStatus.fromDb(rs.getString(...))` |

## 4. AI models / tools used to build this (for your notes)
| Task | Tool |
|------|------|
| Day-plan execution, code generation, reviews | Claude Code (this repo's `CLAUDE.md`), or Codex / Antigravity via `AGENTS.md` |
| You must still do yourself | install tools, run MySQL scripts, JIRA, demos, MCQs, understanding every line for the viva |
