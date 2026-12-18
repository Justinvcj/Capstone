import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Day 1 lab 3 - find duplicate active sessions.
 *
 * A user should have at most one Active session per document. If a browser tab
 * reconnects without closing the old session we get a duplicate, which would
 * show the same person twice in the presence list.
 *
 * Run: java labs\day01\DuplicateSessions.java
 */
public class DuplicateSessions {

    record Session(int sessionId, int userId, int documentId, String status) { }

    /** Composite key. A record gives us equals() and hashCode() on both fields for free. */
    record UserDoc(int userId, int documentId) { }

    /**
     * Brute force: compare every pair. O(n^2) time, O(1) extra space.
     * Reports the later session of each duplicate pair.
     */
    static List<Session> duplicatesBruteForce(List<Session> sessions) {
        List<Session> duplicates = new ArrayList<>();
        for (int i = 0; i < sessions.size(); i++) {
            Session later = sessions.get(i);
            if (!later.status().equals("Active")) {
                continue;
            }
            for (int j = 0; j < i; j++) {
                Session earlier = sessions.get(j);
                if (earlier.status().equals("Active")
                        && earlier.userId() == later.userId()
                        && earlier.documentId() == later.documentId()) {
                    duplicates.add(later);
                    break;
                }
            }
        }
        return duplicates;
    }

    /**
     * Hashing: remember every (user, document) pair we've seen. O(n) average time,
     * O(n) extra space. Set.add returns false when the key is already there.
     */
    static List<Session> duplicatesWithHashSet(List<Session> sessions) {
        Set<UserDoc> seen = new HashSet<>();
        List<Session> duplicates = new ArrayList<>();
        for (Session session : sessions) {
            if (session.status().equals("Active")
                    && !seen.add(new UserDoc(session.userId(), session.documentId()))) {
                duplicates.add(session);
            }
        }
        return duplicates;
    }

    static List<Session> randomSessions(int n, long seed) {
        Random random = new Random(seed);
        String[] statuses = {"Active", "Active", "Active", "Closed", "Expired", "Idle"};
        List<Session> sessions = new ArrayList<>(n);
        for (int i = 1; i <= n; i++) {
            // n/20 users over 20 documents, so some users really do open the same document twice.
            sessions.add(new Session(i, 1 + random.nextInt(n / 20), 1 + random.nextInt(20),
                    statuses[random.nextInt(statuses.length)]));
        }
        return sessions;
    }

    public static void main(String[] args) {
        System.out.println("=== Small example ===");
        List<Session> sessions = List.of(
                new Session(1, 10, 1, "Active"),
                new Session(2, 11, 1, "Active"),
                new Session(3, 10, 2, "Active"),
                new Session(4, 10, 1, "Active"),    // duplicate of session 1
                new Session(5, 11, 1, "Closed"),    // closed sessions don't count
                new Session(6, 12, 3, "Active"),
                new Session(7, 11, 1, "Active")     // duplicate of session 2
        );
        System.out.println("  brute force: " + ids(duplicatesBruteForce(sessions)));
        System.out.println("  hash set   : " + ids(duplicatesWithHashSet(sessions)));
        System.out.println("  expected   : [4, 7]");

        System.out.println();
        System.out.println("=== Timing on larger inputs ===");
        for (int n : new int[] {1_000, 10_000, 40_000}) {
            List<Session> data = randomSessions(n, 3);

            long start = System.nanoTime();
            List<Session> brute = duplicatesBruteForce(data);
            long bruteMs = (System.nanoTime() - start) / 1_000_000;

            start = System.nanoTime();
            List<Session> hashed = duplicatesWithHashSet(data);
            long hashMs = (System.nanoTime() - start) / 1_000_000;

            System.out.printf("  n=%,7d  duplicates=%,6d  brute force=%,6d ms  hash set=%,4d ms  same=%b%n",
                    n, hashed.size(), bruteMs, hashMs, brute.equals(hashed));
        }
    }

    static List<Integer> ids(List<Session> sessions) {
        List<Integer> ids = new ArrayList<>();
        for (Session s : sessions) {
            ids.add(s.sessionId());
        }
        return ids;
    }
}
