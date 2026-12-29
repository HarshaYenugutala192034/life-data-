package util;

/**
 * Hand-built generic dynamic array (replacement for ArrayList). Zero java.util.* dependency.
 */
public class DynamicArray<T> {
    private Object[] data;
    private int size;

    public DynamicArray() {
        this(16);
    }

    public DynamicArray(int initialCapacity) {
        this.data = new Object[initialCapacity < 4 ? 4 : initialCapacity];
        this.size = 0;
    }

    public void add(T value) {
        if (size == data.length) {
            Object[] next = new Object[data.length * 2];
            System.arraycopy(data, 0, next, 0, size);
            data = next;
        }
        data[size++] = value;
    }

    @SuppressWarnings("unchecked")
    public T get(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index " + index + " out of bounds for size " + size);
        }
        return (T) data[index];
    }

    public void set(int index, T value) {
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

    public void clear() {
        for (int i = 0; i < size; i++) {
            data[i] = null;
        }
        size = 0;
    }
}
