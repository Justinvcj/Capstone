import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Random;

/**
 * Day 1 lab 4 - the N most active documents.
 *
 * The dashboard needs the documents with the most edit operations. Two steps:
 *   1. count operations per document (HashMap)            O(m) for m operations
 *   2. pick the top N of the d documents:
 *        a) sort all d counts                              O(d log d)
 *        b) greedy: keep only the best N in a min-heap      O(d log N)
 * Ties: same count -> lower DocumentID ranks higher, so the result is deterministic.
 *
 * Run: java labs\day01\TopDocuments.java
 */
public class TopDocuments {

    record DocumentActivity(int documentId, long operationCount) { }

    /** Best first: higher count, then lower document ID. */
    static final Comparator<DocumentActivity> BEST_FIRST =
            Comparator.comparingLong(DocumentActivity::operationCount).reversed()
                    .thenComparingInt(DocumentActivity::documentId);

    static Map<Integer, Long> countByDocument(int[] operationDocumentIds) {
        Map<Integer, Long> counts = new HashMap<>();
        for (int documentId : operationDocumentIds) {
            counts.merge(documentId, 1L, Long::sum);
        }
        return counts;
    }

    static List<DocumentActivity> toActivities(Map<Integer, Long> counts) {
        List<DocumentActivity> activities = new ArrayList<>();
        for (Map.Entry<Integer, Long> entry : counts.entrySet()) {
            activities.add(new DocumentActivity(entry.getKey(), entry.getValue()));
        }
        return activities;
    }

    /** a) Sort everything, take the first N. */
    static List<DocumentActivity> topNBySorting(Map<Integer, Long> counts, int n) {
        List<DocumentActivity> all = toActivities(counts);
        all.sort(BEST_FIRST);
        return List.copyOf(all.subList(0, Math.min(n, all.size())));
    }

    /**
     * b) Greedy with a min-heap of size N. The heap's head is the WORST of the
     * current top N, so a new document only gets in if it beats that one.
     */
    static List<DocumentActivity> topNWithHeap(Map<Integer, Long> counts, int n) {
        if (n <= 0) {
            return List.of();
        }
        PriorityQueue<DocumentActivity> heap = new PriorityQueue<>(BEST_FIRST.reversed());
        for (DocumentActivity activity : toActivities(counts)) {
            if (heap.size() < n) {
                heap.offer(activity);
            } else if (BEST_FIRST.compare(activity, heap.peek()) < 0) {
                heap.poll();
                heap.offer(activity);
            }
        }
        List<DocumentActivity> result = new ArrayList<>(heap);
        result.sort(BEST_FIRST);
        return List.copyOf(result);
    }

    public static void main(String[] args) {
        System.out.println("=== Small example (each number = the DocumentID of one operation) ===");
        int[] ops = {3, 1, 3, 2, 5, 3, 1, 2, 4, 2, 5, 6};
        Map<Integer, Long> counts = countByDocument(ops);
        System.out.println("  counts : " + counts);
        System.out.println("  top 3 (sort): " + topNBySorting(counts, 3));
        System.out.println("  top 3 (heap): " + topNWithHeap(counts, 3));
        System.out.println("  -> doc 2 and doc 3 both have 3 ops; doc 2 wins the tie (lower ID).");
        System.out.println("  empty input : " + topNWithHeap(countByDocument(new int[0]), 3));
        System.out.println("  N bigger than #docs: " + topNWithHeap(counts, 10).size() + " results");

        System.out.println();
        System.out.println("=== 2,000,000 operations over 50,000 documents, top 5 ===");
        Random random = new Random(5);
        int[] many = new int[2_000_000];
        for (int i = 0; i < many.length; i++) {
            many[i] = 1 + random.nextInt(50_000);
        }
        Map<Integer, Long> bigCounts = countByDocument(many);

        long start = System.nanoTime();
        List<DocumentActivity> sorted = topNBySorting(bigCounts, 5);
        long sortMs = (System.nanoTime() - start) / 1_000_000;

        start = System.nanoTime();
        List<DocumentActivity> heaped = topNWithHeap(bigCounts, 5);
        long heapMs = (System.nanoTime() - start) / 1_000_000;

        System.out.println("  sort: " + sortMs + " ms, heap: " + heapMs + " ms, same result: " + sorted.equals(heaped));
        System.out.println("  " + heaped);
    }
}
