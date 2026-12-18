# ENV.template — environment and configuration

## 1. `db.properties` (template)
Copy to `src/main/resources/db.properties` and fill in **your** password. This file is git-ignored — never commit it.

```properties
# src/main/resources/db.properties  (DO NOT COMMIT)
db.host=localhost
db.port=3306
db.name=CollabSpaceDB
db.username=collab_app
db.password=CHANGE_ME
db.params=useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&rewriteBatchedStatements=true
```

`PropertyUtil.getPropertyString()` returns:
```
jdbc:mysql://localhost:3306/CollabSpaceDB?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&rewriteBatchedStatements=true
```
(user and password are passed separately to `DriverManager.getConnection(url, user, password)` so they never appear in logs.)

> `rewriteBatchedStatements=true` makes Connector/J send `executeBatch()` as multi-row inserts — big speed-up for the persistence flusher.

A committed copy with placeholder values lives at `src/main/resources/db.properties.template`.

## 2. Test database
```properties
# src/test/resources/db-test.properties  (DO NOT COMMIT)
db.name=CollabSpaceDB_test
# other keys same as above
```
Only used by `@Tag("integration")` tests.

## 3. MySQL user (run once as root in Workbench — Day 5)
```sql
CREATE USER IF NOT EXISTS 'collab_app'@'localhost' IDENTIFIED BY '<your password>';
GRANT SELECT, INSERT, UPDATE, DELETE, EXECUTE ON CollabSpaceDB.*      TO 'collab_app'@'localhost';
GRANT ALL PRIVILEGES                         ON CollabSpaceDB_test.* TO 'collab_app'@'localhost';
FLUSH PRIVILEGES;
```
Using a non-root app user is a nice talking point in the demo.

## 4. App tunables (JVM system properties, all optional)
| Property | Default | Meaning |
|---|---|---|
| `collab.editors` | 30 | simulated editors |
| `collab.documents` | 10 | documents used by the simulation |
| `collab.sweepSeconds` | 30 | sweep period |
| `collab.timeoutSeconds` | 120 | session expiry |
| `collab.refreshSeconds` | 2 | dashboard refresh |
| `collab.flushMillis` | 500 | persistence batch interval |
| `collab.inMemory` | false | run without MySQL |

Example: `mvn -q exec:java -Dcollab.editors=12 -Dcollab.inMemory=true`

## 5. `.gitignore` (created Day 1)
```
target/
*.class
.idea/
*.iml
out/
src/main/resources/db.properties
src/test/resources/db-test.properties
*.log
.DS_Store
```

## 6. Machine notes (Windows)
- `JAVA_HOME` → JDK 25 folder; `%JAVA_HOME%\bin` and Maven `bin` on `PATH`.
- MySQL service set to start automatically (Services → MySQL84).
- Use Windows Terminal (not IntelliJ console) to see the live dashboard with ANSI clear-screen.
