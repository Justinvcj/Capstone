import java.time.LocalDateTime;
import java.util.NavigableMap;
import java.util.TreeMap;

/**
 * Find the document snapshot in effect at a given time T.
 *
 * CollabSpace stores periodic snapshots of each document's text.  To show
 * the document as it was at time T we need the latest snapshot taken at or
 * before T.  A TreeMap<LocalDateTime, String> makes this a single
 * floorEntry(T) call — O(log n) because TreeMap is a red-black BST.
 *
 * Compare: a plain ArrayList would need O(n) scan or a manual binary search.
 */
public class SnapshotLookup {

    private final TreeMap<LocalDateTime, String> snapshots = new TreeMap<>();

    /** Store a snapshot. */
    void addSnapshot(LocalDateTime takenAt, String content) {
        snapshots.put(takenAt, content);
    }

    /**
     * Find the snapshot in effect at time T.
     * Returns null if no snapshot exists at or before T.
     */
    String lookupAt(LocalDateTime time) {
        var entry = snapshots.floorEntry(time);
        return entry != null ? entry.getValue() : null;
    }

    /** All snapshots (read-only view). */
    NavigableMap<LocalDateTime, String> all() {
        return java.util.Collections.unmodifiableNavigableMap(snapshots);
    }

    // ── Main: self-checking demo ────────────────────────────────────
    public static void main(String[] args) {
        System.out.println("=== SnapshotLookup: TreeMap.floorEntry for versioned text ===\n");

        var lookup = new SnapshotLookup();

        var t1 = LocalDateTime.of(2025, 1, 1, 10, 0);
        var t2 = LocalDateTime.of(2025, 1, 1, 11, 0);
        var t3 = LocalDateTime.of(2025, 1, 1, 12, 0);

        lookup.addSnapshot(t1, "Hello");
        lookup.addSnapshot(t2, "Hello World");
        lookup.addSnapshot(t3, "Hello World!");

        // Before any snapshot
        var before = LocalDateTime.of(2025, 1, 1, 9, 0);
        check(lookup.lookupAt(before), null, "before first snapshot → null");

        // Exactly at t1
        check(lookup.lookupAt(t1), "Hello", "at t1 → 'Hello'");

        // Between t1 and t2 → still t1's snapshot
        var mid = LocalDateTime.of(2025, 1, 1, 10, 30);
        check(lookup.lookupAt(mid), "Hello", "between t1 and t2 → 'Hello'");

        // Exactly at t2
        check(lookup.lookupAt(t2), "Hello World", "at t2 → 'Hello World'");

        // Between t2 and t3
        var mid2 = LocalDateTime.of(2025, 1, 1, 11, 30);
        check(lookup.lookupAt(mid2), "Hello World", "between t2 and t3 → 'Hello World'");

        // At t3
        check(lookup.lookupAt(t3), "Hello World!", "at t3 → 'Hello World!'");

        // Well after t3
        var after = LocalDateTime.of(2025, 6, 1, 0, 0);
        check(lookup.lookupAt(after), "Hello World!", "after t3 → latest");

        System.out.println("\nAll snapshots: " + lookup.all());
        System.out.println("\nAll checks passed.");
    }

    private static void check(String actual, String expected, String label) {
        boolean pass = (actual == null && expected == null) ||
                       (actual != null && actual.equals(expected));
        System.out.printf("  [%s] %s (got %s)%n", pass ? "PASS" : "FAIL", label, actual);
        if (!pass) throw new AssertionError(label + ": expected '" + expected + "' got '" + actual + "'");
    }
}
