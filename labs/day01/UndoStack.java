import java.util.Arrays;

/**
 * Day 1 lab 5 - a stack for undo and a bounded circular queue for incoming edits.
 *
 * Stack (LIFO): the last edit a user made is the first one "undo" removes.
 * Queue (FIFO): edits must be processed in the order they arrive. The queue is
 * bounded: when it is full, new edits are refused instead of using unlimited memory.
 * This is the idea behind the ArrayBlockingQueue the real pipeline uses later.
 *
 * Both are written by hand on plain arrays so you can see how they work.
 *
 * Run: java labs\day01\UndoStack.java
 */
public class UndoStack {

    record Op(String type, int position, String content) {
        @Override
        public String toString() {
            return type + "('" + content + "' @" + position + ")";
        }
    }

    /** Array-backed stack that grows when full. push/pop/peek are O(1) (push is amortised). */
    static class OpStack {
        private Op[] items = new Op[2];
        private int size;

        void push(Op op) {
            if (size == items.length) {
                items = Arrays.copyOf(items, items.length * 2);
            }
            items[size++] = op;
        }

        Op pop() {
            if (size == 0) {
                throw new IllegalStateException("nothing to undo");
            }
            Op top = items[--size];
            items[size] = null;   // let the garbage collector reclaim it
            return top;
        }

        Op peek() {
            return size == 0 ? null : items[size - 1];
        }

        boolean isEmpty() {
            return size == 0;
        }
    }

    /**
     * Fixed-capacity FIFO queue on a circular array: head and tail wrap around,
     * so no elements are ever shifted. offer/poll are O(1).
     */
    static class BoundedOpQueue {
        private final Op[] items;
        private int head;   // next element to read
        private int tail;   // next free slot
        private int size;

        BoundedOpQueue(int capacity) {
            items = new Op[capacity];
        }

        /** Returns false instead of growing when the queue is full (back-pressure). */
        boolean offer(Op op) {
            if (size == items.length) {
                return false;
            }
            items[tail] = op;
            tail = (tail + 1) % items.length;
            size++;
            return true;
        }

        Op poll() {
            if (size == 0) {
                return null;
            }
            Op op = items[head];
            items[head] = null;
            head = (head + 1) % items.length;
            size--;
            return op;
        }

        int size() {
            return size;
        }
    }

    /** Undo an op by applying its inverse: an insert is undone by a delete, and vice versa. */
    static void applyInverse(StringBuilder text, Op op) {
        if (op.type().equals("INSERT")) {
            text.delete(op.position(), op.position() + op.content().length());
        } else {
            text.insert(op.position(), op.content());
        }
    }

    static void apply(StringBuilder text, Op op) {
        if (op.type().equals("INSERT")) {
            text.insert(op.position(), op.content());
        } else {
            text.delete(op.position(), op.position() + op.content().length());
        }
    }

    public static void main(String[] args) {
        System.out.println("=== Undo stack ===");
        StringBuilder text = new StringBuilder();
        OpStack history = new OpStack();
        Op[] typed = {
                new Op("INSERT", 0, "Meeting notes"),
                new Op("INSERT", 13, ": Monday"),
                new Op("DELETE", 0, "Meeting "),
                new Op("INSERT", 0, "Team "),
        };
        for (Op op : typed) {
            apply(text, op);
            history.push(op);
            System.out.printf("  do   %-28s -> \"%s\"%n", op, text);
        }
        for (int i = 0; i < 3; i++) {
            Op last = history.pop();
            applyInverse(text, last);
            System.out.printf("  undo %-28s -> \"%s\"%n", last, text);
        }
        System.out.println("  next undo would be: " + history.peek());

        System.out.println();
        System.out.println("=== Bounded incoming-edit queue (capacity 4) ===");
        BoundedOpQueue incoming = new BoundedOpQueue(4);
        for (int i = 1; i <= 6; i++) {
            Op op = new Op("INSERT", i, "k" + i);
            boolean accepted = incoming.offer(op);
            System.out.printf("  offer %-16s %s (size %d)%n", op, accepted ? "accepted" : "REJECTED - queue full", incoming.size());
        }
        System.out.println("  worker takes 2: " + incoming.poll() + ", " + incoming.poll());
        System.out.println("  offer again after space freed: " + incoming.offer(new Op("INSERT", 7, "k7"))
                + ", " + incoming.offer(new Op("INSERT", 8, "k8")) + " (tail wrapped around the array)");
        StringBuilder order = new StringBuilder("  drain order: ");
        Op op;
        while ((op = incoming.poll()) != null) {
            order.append(op.content()).append(' ');
        }
        System.out.println(order + "  <- first in, first out");
    }
}
