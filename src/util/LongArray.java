package util;

/**
 * Hand-built growable long array. Zero java.util.* dependency.
 */
public class LongArray {
    private long[] data;
    private int size;

    public LongArray() {
        this(16);
    }

    public LongArray(int initialCapacity) {
        this.data = new long[initialCapacity < 4 ? 4 : initialCapacity];
        this.size = 0;
    }

    public void add(long value) {
        if (size == data.length) {
            long[] next = new long[data.length * 2];
            System.arraycopy(data, 0, next, 0, size);
            data = next;
        }
        data[size++] = value;
    }

    public long get(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index " + index + " out of bounds for size " + size);
        }
        return data[index];
    }

    public void set(int index, long value) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index " + index + " out of bounds for size " + size);
        }
        data[index] = value;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public long[] toArray() {
        long[] out = new long[size];
        System.arraycopy(data, 0, out, 0, size);
        return out;
    }
}
