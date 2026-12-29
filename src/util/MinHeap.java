package util;

/**
 * Hand-built binary min-heap for (nodeId, priority) pairs. Zero java.util.* dependency.
 */
public class MinHeap {
    private int[] nodes;
    private long[] keys;
    private int size;

    public MinHeap() {
        this(32);
    }

    public MinHeap(int initialCapacity) {
        int cap = initialCapacity < 8 ? 8 : initialCapacity;
        this.nodes = new int[cap];
        this.keys = new long[cap];
        this.size = 0;
    }

    public void push(int node, long key) {
        if (size == nodes.length) {
            int[] nextN = new int[nodes.length * 2];
            long[] nextK = new long[keys.length * 2];
            System.arraycopy(nodes, 0, nextN, 0, size);
            System.arraycopy(keys, 0, nextK, 0, size);
            nodes = nextN;
            keys = nextK;
        }
        int i = size++;
        nodes[i] = node;
        keys[i] = key;
        siftUp(i);
    }

    public int popNode() {
        int top = nodes[0];
        size--;
        if (size > 0) {
            nodes[0] = nodes[size];
            keys[0] = keys[size];
            siftDown(0);
        }
        return top;
    }

    public long peekKey() {
        return keys[0];
    }

    public int peekNode() {
        return nodes[0];
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    private void siftUp(int i) {
        while (i > 0) {
            int parent = (i - 1) >>> 1;
            if (keys[i] < keys[parent]) {
                swap(i, parent);
                i = parent;
            } else {
                break;
            }
        }
    }

    private void siftDown(int i) {
        while (true) {
            int left = (i << 1) + 1;
            int right = left + 1;
            int smallest = i;
            if (left < size && keys[left] < keys[smallest]) smallest = left;
            if (right < size && keys[right] < keys[smallest]) smallest = right;
            if (smallest != i) {
                swap(i, smallest);
                i = smallest;
            } else {
                break;
            }
        }
    }

    private void swap(int a, int b) {
        int tn = nodes[a];
        nodes[a] = nodes[b];
        nodes[b] = tn;
        long tk = keys[a];
        keys[a] = keys[b];
        keys[b] = tk;
    }
}
