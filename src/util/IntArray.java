package util;

/**
 * Hand-built growable int array. Zero java.util.* dependency.
 */
public class IntArray {
    private int[] data;
    private int size;

    public IntArray() {
        this(16);
    }

    public IntArray(int initialCapacity) {
        this.data = new int[initialCapacity < 4 ? 4 : initialCapacity];
        this.size = 0;
    }

    public void add(int value) {
        if (size == data.length) {
            int[] next = new int[data.length * 2];
            System.arraycopy(data, 0, next, 0, size);
            data = next;
        }
        data[size++] = value;
    }

    public int get(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index " + index + " out of bounds for size " + size);
        }
        return data[index];
    }

    public void set(int index, int value) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index " + index + " out of bounds for size " + size);
        }
        data[index] = value;
    }

    public int pop() {
        if (size == 0) {
            throw new IllegalStateException("IntArray is empty");
        }
        return data[--size];
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public void clear() {
        size = 0;
    }

    public void reverse() {
        int i = 0, j = size - 1;
        while (i < j) {
            int tmp = data[i];
            data[i] = data[j];
            data[j] = tmp;
            i++;
            j--;
        }
    }

    public boolean contains(int value) {
        for (int i = 0; i < size; i++) {
            if (data[i] == value) return true;
        }
        return false;
    }

    public int[] toArray() {
        int[] out = new int[size];
        System.arraycopy(data, 0, out, 0, size);
        return out;
    }
}
