# DEPENDENCIES — tools, libraries, and what depends on what

## 1. Tools to install (you, manually — see Day 1)
| Tool | Version | Check command |
|------|---------|---------------|
| JDK | 25 LTS (Temurin or Oracle) | `java -version` → 25.x |
| Maven | 3.9.x or newer | `mvn -v` (must show Java 25) |
| MySQL Server | 8.4 LTS | `mysql --version` |
| MySQL Workbench | 8.x | open → connect to localhost:3306 |
| Git | latest | `git --version` |
| IntelliJ IDEA | Community/Ultimate, recent | Project SDK = 25 |
| JIRA (cloud, free) | — | board reachable (Day 3) |
| Docker Desktop (optional) | latest | `docker --version` (Day 23 only) |

## 2. Maven dependencies (pinned on Day 12)
Versions are resolved to the **latest stable** on Maven Central on Day 12 and written here. Do not use versions from memory.

| GroupId:ArtifactId | Scope | Purpose | Pinned version |
|---|---|---|---|
| `com.mysql:mysql-connector-j` | runtime | JDBC driver | _(Day 12)_ |
| `org.junit.jupiter:junit-jupiter` (via `junit-bom`) | test | JUnit 5 + params | _(Day 12)_ |
| `org.mockito:mockito-core` | test | mocking | _(Day 12)_ |
| `org.mockito:mockito-junit-jupiter` | test | `@ExtendWith(MockitoExtension.class)` | _(Day 12)_ |

Plugins:
| Plugin | Purpose |
|---|---|
| `maven-compiler-plugin` | `<release>25</release>` |
| `maven-surefire-plugin` | run JUnit 5; exclude `integration` tag by default; Mockito agent arg (see BUGS B-R3) |
| `jacoco-maven-plugin` | coverage report (Day 24) |
| `exec-maven-plugin` | `mvn exec:java` runs `com.collabspace.main.MainModule` |

No other libraries. No Lombok (entities must show hand-written getters/setters), no Spring, no logging framework (use `System.out` / `System.err`; keep it simple for the trainer).

## 3. Internal dependency graph (packages)
```
main ──► service ──► dao ──► util ──► entity
  │         │         │       │
  └─────────┴─────────┴───────┴──► exception
```
Forbidden: `entity → anything`, `dao → service`, `util → dao`, any SQL outside `dao`/`util`.

## 4. Build-order dependencies (what must exist before what)
| Day | Needs from earlier |
|-----|--------------------|
| 5 schema | Day 2 entity list |
| 6–10 SQL | Day 5 schema + seed |
| 12 Java skeleton | Day 1 repo |
| 13 entities | Day 5 schema (column list) |
| 15 interface + in-memory DAO | Day 13–14 entities |
| 16 analytics + OT merge | Day 15 collections layer |
| 17 exceptions | Day 15 interface |
| 18 pipeline | Day 16 merge, Day 17 exceptions |
| 18 PropertyUtil/DBConnection | Day 5 DB running |
| 19 tests | Days 13–18 |
| 20 JDBC impl | Day 18 DBConnection, Day 9 procedures (optional reuse) |
| 21 MainModule | Days 18–20 |
| 22 integration | everything |
| 23 Docker | Day 21 runnable jar |

## 5. External services
None at runtime. MySQL on localhost only.
