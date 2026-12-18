# Day 12 — Sprint 2 · Increment 1: Java application skeleton

**Course topics:** Java intro (JDK 25), control statements.
**Excel capstone column:** project structure + compiling Java project on a feature branch; Sprint 2 planning.
**Case-study tasks:** S1-T1 (layers in the project), start of Sprint 2.

## Goal
A Maven project that compiles on JDK 25, with the required packages and a menu loop that runs (options print "coming soon").

## Before you start
- `java -version` = 25, `mvn -v` uses Java 25.
- JIRA: start Sprint 2 (goal: domain model with polymorphic edit operations, demo without DB).

## Agent does (say: `execute Day 12`)
1. Branch: `git switch -c feature/java-skeleton` (branch-per-story from now on).
2. `pom.xml`: groupId `com.collabspace`, artifactId `collabspace`, `maven.compiler.release=25`, UTF-8. Look up and pin the **latest stable** versions on Maven Central of: `mysql-connector-j`, `junit-bom`, `mockito-core`, `mockito-junit-jupiter`, surefire, compiler, exec plugin (record them in `docs/DEPENDENCIES.md` §2). Surefire excludes tag `integration` by default. exec main class `com.collabspace.main.MainModule`.
3. `main/MainModule.java`: banner, `Scanner` menu loop with a **switch expression** over the options in FLOW.md §6; invalid input (letters, out-of-range) handled with a message, loop never crashes; `0` exits. Each option prints "coming in Day N".
4. Placeholder `package-info.java` in each package with a one-line Javadoc on the layer's role.
5. `src/main/resources/db.properties.template` (placeholders only).
6. A first smoke test `src/test/java/com/collabspace/SmokeTest.java` (asserts true; proves JUnit 5 runs).
7. Commit, merge to `main` (`git switch main; git merge --no-ff feature/java-skeleton`).

## Verify
```powershell
mvn -q compile
mvn -q test
mvn -q exec:java
```
Menu shows; typing `abc`, `99`, then `0` → friendly messages, clean exit.

## YOU do manually
1. Open the project in IntelliJ (File → Open → `pom.xml` → Open as Project). Set Project SDK 25. Run `MainModule` from the IDE.
2. Read the `pom.xml` line by line — know what each dependency is for.
3. Push (`git push`); the CI workflow from Day 4 should now run green on GitHub. Stand-up.

## Understand it
- What do `groupId/artifactId/version` and `scope` mean?
- `switch` statement vs switch **expression** (arrows, `yield`, exhaustiveness).
- Why catch `NumberFormatException` around `Integer.parseInt`?
- What's the Maven lifecycle (`compile → test → package`)?
