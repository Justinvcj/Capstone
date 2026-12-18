# CollabSpace

A real-time collaborative document editing backend, built as a console application in **Java 25** with **MySQL 8.4**, JDBC and JUnit 5.

Several simulated editors type into the same documents at the same time. CollabSpace merges their edits so everyone ends up with the same text, shows who is currently in each document, cleans up sessions that drop off, and keeps an operation-level edit history with restorable snapshots.

> Status: in progress. Setup and run instructions will be added as the project is built.

## Repository layout
| Folder | Contents |
|---|---|
| `src/` | Java sources (Maven layout) |
| `sql/` | Database scripts |
| `labs/` | Data-structure and algorithm labs (Day 1–2) |
| `docs/` | Requirements, architecture, decisions, checklists |
| `plan/` | Day-by-day build plan |
| `LEARNING.md` | Daily study notes |
