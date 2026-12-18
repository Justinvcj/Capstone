# LEARNING — your CollabSpace study guide

> **Updated every day.** Whenever a day is executed, the agent adds that day's section below **before** it finishes (see `CLAUDE.md` step 7). Read the new section the same day. It's written so you can explain every part of the project in the viva without having typed all of it.

**How to use it (≈ 30 min a day)**
1. Read today's section top to bottom.
2. Open each file in "Walk through the code" and find the lines it points to.
3. Do the "Try it yourself" exercise (≈ 10 min); it locks the concept in.
4. Cover the answers and test yourself on the viva questions. Tick ☑ the ones you can answer cold.
5. Anything unclear → ask the agent: "explain <thing> from Day N like I'm new to it".

---

## Contents
- [Big picture (read first)](#big-picture-read-first)
- [Progress tracker](#progress-tracker)
- [Glossary](#glossary)
- [Day 0 — The project explained](#day-0--the-project-explained)
- Day 1 … Day 26 — added as each day is executed

---

## Big picture (read first)

**One sentence:** CollabSpace lets many people edit the same text document at the same moment, merges their edits so everyone ends up with identical text, shows who is online, and cleans up people who vanish — all inside a console program backed by MySQL.

**The story of one keystroke** (you'll understand every step by Day 22):
```
Editor types "a" at position 5
  → EditorProducer (a virtual thread) wraps it as an InsertOperation
  → puts it on a bounded queue (ArrayBlockingQueue)
  → a worker thread takes it off the queue
  → CollabEngine locks that document, transforms the op against edits
    that happened meanwhile (Operational Transformation), applies it
  → BroadcastFanOut sends the new text to every other editor at once
    (CompletableFuture.allOf) and records how long it took (< 300 ms!)
  → PersistenceFlusher saves ops to MySQL in batches (JDBC batch)
Meanwhile, every 30 s, the sweeper closes anyone silent for ≥ 2 minutes.
```

**Layers (top calls down, never up):**
| Layer | Package | Job | Think of it as |
|---|---|---|---|
| main | `main` | menu + dashboard | the reception desk |
| service | `service` | merge engine, analytics, real-time pipeline | the brain |
| dao | `dao` | talks to the database | the filing clerk |
| util | `util` | DB connection, OT maths, text tables | the toolbox |
| entity | `entity` | User, Document, Session, EditOperation… | the nouns |
| exception | `exception` | custom errors | the alarm bells |

**Course topic → where it shows up in CollabSpace**
| Topic | Used for |
|---|---|
| DSA (Days 1–2) | binary search ops, heap for top-N, interval checks for section locks, sliding window for ops/sec |
| Agile (3–4) | JIRA backlog, sprints, reviews, retros |
| SQL (5–10) | schema, reports, transactions, views, procedures, cursor sweep, triggers |
| OOP (12–14) | entities, abstract EditOperation, polymorphism |
| Collections/Lambdas/Streams (15–17) | in-memory data, analytics, exceptions |
| Threads (18) | real-time pipeline |
| JDBC (18, 20) | `CollabSpaceServiceImpl` |
| JUnit/Mockito (19) | 25+ tests incl. latency |
| Git (21) | branches, PR, conflict |
| Docker/Cloud (23) | deployment view |

---

## Progress tracker
| Day | Topic | Section added | I read it | I did "Try it" | Viva Qs solid |
|---|---|---|---|---|---|
| 0 | Project explained | ☑ | ☐ | — | ☐ |
| 1 | DSA labs + setup | ☐ | ☐ | ☐ | ☐ |
| 2 | Problem framing | ☐ | ☐ | ☐ | ☐ |
| 3 | Backlog | ☐ | ☐ | ☐ | ☐ |
| 4 | Sprint 1 plan | ☐ | ☐ | ☐ | ☐ |
| 5 | Schema + seed | ☐ | ☐ | ☐ | ☐ |
| 6 | Reports | ☐ | ☐ | ☐ | ☐ |
| 7 | Advanced reports | ☐ | ☐ | ☐ | ☐ |
| 8 | Windows + transactions | ☐ | ☐ | ☐ | ☐ |
| 9 | Views, procs, cursor | ☐ | ☐ | ☐ | ☐ |
| 10 | Triggers | ☐ | ☐ | ☐ | ☐ |
| 11 | (buffer) | ☐ | ☐ | ☐ | ☐ |
| 12 | Java skeleton | ☐ | ☐ | ☐ | ☐ |
| 13 | Domain model | ☐ | ☐ | ☐ | ☐ |
| 14 | Value objects | ☐ | ☐ | ☐ | ☐ |
| 15 | Interface + collections | ☐ | ☐ | ☐ | ☐ |
| 16 | OT merge + lambdas | ☐ | ☐ | ☐ | ☐ |
| 17 | Exceptions + streams | ☐ | ☐ | ☐ | ☐ |
| 18 | Pipeline + JDBC setup | ☐ | ☐ | ☐ | ☐ |
| 19 | Tests | ☐ | ☐ | ☐ | ☐ |
| 20 | JDBC service | ☐ | ☐ | ☐ | ☐ |
| 21 | MainModule + Git | ☐ | ☐ | ☐ | ☐ |
| 22 | Integration + demo | ☐ | ☐ | ☐ | ☐ |
| 23 | Docker + cloud | ☐ | ☐ | ☐ | ☐ |
| 24 | Coverage | ☐ | ☐ | ☐ | ☐ |
| 25 | README | ☐ | ☐ | ☐ | ☐ |
| 26 | Final | ☐ | ☐ | ☐ | ☐ |

---

## Glossary
Added to as new terms appear. Alphabetical.

| Term | Plain meaning | Where in CollabSpace |
|---|---|---|
| Broadcast fan-out | sending one update to many receivers at the same time | `BroadcastFanOut` |
| Heartbeat | a "still here" signal; here, any op updates `LastSeenAt` | `Session.touch` |
| Operational Transformation (OT) | adjusting an edit's position to account for edits that happened at the same time, so everyone converges | `MergeUtil`, `transformAgainst` |
| Presence | who is currently in a document | `PresenceAggregator`, `vw_live_presence` |
| Revision | how many ops a document has had applied; an editor's `baseRevision` is the version it last saw | `CollabEngine.DocState` |
| Snapshot | saved full copy of a document's text at a moment | `DocumentSnapshot` |
| Stale session | a session silent for ≥ 120 s | `StaleSessionSweeper` |
| Virtual thread | a very cheap Java thread (JDK 21+), good for thousands of mostly-waiting tasks | `EditorProducer` |

---

## Day 0 — The project explained

### What happened today
No code. We read the case study and the course plan, and wrote the planning docs (`docs/`), the day plans (`plan/`) and the agent rules (`CLAUDE.md`).

### The problem in plain English
A company (Inkwell) has a document editor where only one person can edit at a time; everyone else sees an old read-only copy. They want Google-Docs-style editing. You're building the **backend** of that — simulated, in a console.

### The 4 features you must deliver
1. **Concurrent editing** — two people type at once, nothing is lost, everyone ends up with the same text.
2. **Live presence** — show who is in each document.
3. **Session cleanup** — if someone's laptop dies, their session is closed automatically after 2 minutes, so they can't block a section forever.
4. **Edit history** — every single insert/delete is stored, and old versions can be restored.

### The hard part: why merging is tricky (understand this now)
Text is `"Hello"`. At the same moment:
- Asha inserts `"!"` at position 5 → she expects `"Hello!"`
- Ravi deletes 1 char at position 0 (the `H`) → he expects `"ello"`

If the server applies Ravi first, the text is `"ello"` (length 4). Now Asha's "insert at 5" is past the end — wrong! The fix: **transform** Asha's op against Ravi's: a delete *before* her position shifts her left by 1 → insert at 4 → `"ello!"`. Both orders give `"ello!"`. That adjustment is **Operational Transformation**, and it's what Day 16 builds.

### How you'll be graded
- A trainer checklist of 13 items (`docs/CHECKLIST.md` §A).
- The real bar: **every edit reaches every other editor in under 300 ms** with 30 editors on 10 documents — proven by a test (TC10).
- Two demo + review sessions (Day 22 and Day 26), 75 % to pass. They will ask you to explain your code.

### Files to know
| File | Why open it |
|---|---|
| `plan/PLAN.md` | the 26-day map |
| `docs/PRD.md` | what the product must do |
| `docs/ARCHITECTURE.md` | how the code is organised |
| `docs/MODELS.md` | tables and classes |
| `docs/HANDOVER.md` | where we are right now |

### Viva questions (answers hidden below each)
1. What problem does CollabSpace solve?
   <details><summary>answer</summary>It replaces "check-out" editing (one editor at a time) with real-time collaborative editing where concurrent edits merge automatically.</details>
2. Name the 5 tables.
   <details><summary>answer</summary>User, Document, Session, EditOperation, DocumentSnapshot.</details>
3. What is the main acceptance criterion?
   <details><summary>answer</summary>Submit→broadcast to every other session under 300 ms with 30 editors across 10 documents, asserted in a unit test.</details>
4. Why can't the server just apply edits in the order they arrive?
   <details><summary>answer</summary>Positions were chosen against an older version of the text; once someone else's edit lands first, those positions are wrong. They must be transformed.</details>

### Try it yourself
On paper: text `"abc"`. A inserts `"X"` at 1, B inserts `"Y"` at 1 at the same time. Rule: on a tie, the lower session id goes first (A=1, B=2). What's the final text? *(Answer: `"aXYbc"`.)*

---

<!--
TEMPLATE FOR EACH NEW DAY — the agent copies this, fills it, and appends it above this comment.
Keep it plain English. Quote short snippets of OUR code (not generic examples). Point to real file:line.

## Day NN — <title>

### What we built today (2–4 sentences)
### Why it matters for CollabSpace
### Concepts you learned
For each concept: what it is (1–2 lines) → a short snippet from our code → why we used it here.
### Walk through the code
| File | Lines | What to notice |
### How it connects
What earlier day this builds on, what later day uses it.
### Commands you ran and what the output means
### Mistakes people make with this (and what we did instead)
### Viva questions (with <details> answers) — 5 to 8
### Try it yourself (10 min exercise, with the expected result)
### New glossary terms (also added to the Glossary table)
-->
