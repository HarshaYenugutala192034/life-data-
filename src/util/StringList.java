package util;

/**
 * Hand-built growable String array. Zero java.util.* dependency.
 */
public class StringList {
    private String[] data;
    private int size;

    public StringList() {
        this(16);
    }

    public StringList(int initialCapacity) {
        this.data = new String[initialCapacity < 4 ? 4 : initialCapacity];
        this.size = 0;
    }

    public void add(String value) {
        if (size == data.length) {
            String[] next = new String[data.length * 2];
            System.arraycopy(data, 0, next, 0, size);
            data = next;
        }
        data[size++] = value;
    }

    public String get(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index " + index + " out of bounds for size " + size);
        }
        return data[index];
    }

    public void set(int index, String value) {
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

    public boolean contains(String value) {
        for (int i = 0; i < size; i++) {
            if (value == null ? data[i] == null : value.equals(data[i])) return true;
        }
        return false;
    }

    public String[] toArray() {
        String[] out = new String[size];
        System.arraycopy(data, 0, out, 0, size);
        return out;
    }
}
