import java.util.*;

/**
 * Bipartite user↔document presence graph with BFS "who shares a document
 * with user X".
 *
 * CollabSpace's presence data is naturally a bipartite graph:
 *   - Left nodes  = users
 *   - Right nodes = documents
 *   - An edge means "user U has an active session on document D"
 *
 * We store it as two adjacency HashMaps (user→docs, doc→users).
 * BFS from a user finds every other user who shares at least one document,
 * which is useful for the dashboard's "collaborating with" display.
 */
public class PresenceGraph {

    // Adjacency lists for the bipartite graph
    private final Map<String, Set<String>> userToDocs = new HashMap<>();
    private final Map<String, Set<String>> docToUsers = new HashMap<>();

    /** User U opens (or is editing) document D. */
    void connect(String user, String doc) {
        userToDocs.computeIfAbsent(user, k -> new LinkedHashSet<>()).add(doc);
        docToUsers.computeIfAbsent(doc, k -> new LinkedHashSet<>()).add(user);
    }

    /** User U closes their session on document D. */
    void disconnect(String user, String doc) {
        Set<String> docs = userToDocs.get(user);
        if (docs != null) { docs.remove(doc); if (docs.isEmpty()) userToDocs.remove(user); }
        Set<String> users = docToUsers.get(doc);
        if (users != null) { users.remove(user); if (users.isEmpty()) docToUsers.remove(doc); }
    }

    /** Which users are currently editing document D? */
    Set<String> usersOn(String doc) {
        return docToUsers.getOrDefault(doc, Set.of());
    }

    /** Which documents is user U currently editing? */
    Set<String> docsOf(String user) {
        return userToDocs.getOrDefault(user, Set.of());
    }

    /**
     * BFS: find all users who share at least one document with `startUser`.
     *
     * Walk: startUser → their docs → other users on those docs.
     * This is a 2-hop BFS in the bipartite graph.
     */
    Set<String> collaboratorsBFS(String startUser) {
        Set<String> visited = new LinkedHashSet<>();
        Queue<String> queue = new ArrayDeque<>();

        // Seed: documents the start user is editing
        Set<String> startDocs = userToDocs.getOrDefault(startUser, Set.of());
        for (String doc : startDocs) {
            queue.add(doc);
        }

        // BFS over documents → users (one hop only: direct collaborators)
        Set<String> visitedDocs = new HashSet<>(startDocs);
        while (!queue.isEmpty()) {
            String doc = queue.poll();
            for (String user : docToUsers.getOrDefault(doc, Set.of())) {
                if (!user.equals(startUser) && visited.add(user)) {
                    // We could extend to 2nd-degree collaborators by adding
                    // their docs to the queue, but for the dashboard we only
                    // want direct co-editors.
                }
            }
        }

        return Collections.unmodifiableSet(visited);
    }

    // ── Main: self-checking demo ────────────────────────────────────
    public static void main(String[] args) {
        System.out.println("=== PresenceGraph: bipartite user↔doc graph + BFS ===\n");

        var graph = new PresenceGraph();

        // Build presence: Alice and Bob on doc1, Bob and Carol on doc2, Dave alone on doc3
        graph.connect("Alice", "doc1");
        graph.connect("Bob",   "doc1");
        graph.connect("Bob",   "doc2");
        graph.connect("Carol", "doc2");
        graph.connect("Dave",  "doc3");

        // Who is on doc1?
        check(graph.usersOn("doc1"), Set.of("Alice", "Bob"), "users on doc1");

        // Which docs does Bob edit?
        check(graph.docsOf("Bob"), Set.of("doc1", "doc2"), "docs of Bob");

        // BFS from Alice: shares doc1 with Bob → collaborators = {Bob}
        check(graph.collaboratorsBFS("Alice"), Set.of("Bob"), "Alice's collaborators");

        // BFS from Bob: shares doc1 with Alice, doc2 with Carol → {Alice, Carol}
        check(graph.collaboratorsBFS("Bob"), Set.of("Alice", "Carol"), "Bob's collaborators");

        // BFS from Dave: alone on doc3 → empty
        check(graph.collaboratorsBFS("Dave"), Set.of(), "Dave's collaborators (alone)");

        // BFS from unknown user → empty
        check(graph.collaboratorsBFS("Eve"), Set.of(), "Eve's collaborators (not present)");

        // Disconnect Bob from doc1 → Alice's collaborators now empty
        graph.disconnect("Bob", "doc1");
        check(graph.collaboratorsBFS("Alice"), Set.of(), "Alice after Bob disconnects from doc1");
        check(graph.usersOn("doc1"), Set.of("Alice"), "doc1 after Bob leaves");

        System.out.println("\nAll checks passed.");
    }

    private static void check(Set<String> actual, Set<String> expected, String label) {
        boolean pass = actual.equals(expected);
        System.out.printf("  [%s] %s (got %s)%n", pass ? "PASS" : "FAIL", label, actual);
        if (!pass) throw new AssertionError(label + ": expected " + expected + " got " + actual);
    }
}
