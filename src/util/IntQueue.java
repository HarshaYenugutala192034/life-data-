package util;

/**
 * Hand-built FIFO integer queue backed by a circular array. Zero java.util.* dependency.
 */
public class IntQueue {
    private int[] data;
    private int head;
    private int tail;
    private int size;

    public IntQueue() {
        this(16);
    }

    public IntQueue(int initialCapacity) {
        this.data = new int[initialCapacity < 4 ? 4 : initialCapacity];
        this.head = 0;
        this.tail = 0;
        this.size = 0;
    }

    public void enqueue(int value) {
        if (size == data.length) {
            int[] next = new int[data.length * 2];
            for (int i = 0; i < size; i++) {
                next[i] = data[(head + i) % data.length];
            }
            data = next;
            head = 0;
            tail = size;
        }
        data[tail] = value;
        tail = (tail + 1) % data.length;
        size++;
    }

    public int dequeue() {
        if (size == 0) {
            throw new IllegalStateException("Queue is empty");
        }
        int val = data[head];
        head = (head + 1) % data.length;
        size--;
        return val;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }
}
