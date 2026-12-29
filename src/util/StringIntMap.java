package util;

/**
 * Hand-built separate-chaining String-to-Int hash map. Zero java.util.* dependency.
 */
public class StringIntMap {
    private static class Entry {
        final String key;
        int value;
        Entry next;

        Entry(String key, int value, Entry next) {
            this.key = key;
            this.value = value;
            this.next = next;
        }
    }

    private Entry[] buckets;
    private int size;

    public StringIntMap() {
        this(32);
    }

    public StringIntMap(int capacity) {
        int cap = 16;
        while (cap < capacity) cap <<= 1;
        this.buckets = new Entry[cap];
        this.size = 0;
    }

    private int index(String key) {
        int h = 17;
        for (int i = 0; i < key.length(); i++) {
            h = h * 31 + key.charAt(i);
        }
        h ^= (h >>> 16);
        return (h & 0x7fffffff) & (buckets.length - 1);
    }

    public void put(String key, int value) {
        if (size * 4 >= buckets.length * 3) {
            rehash();
        }
        int idx = index(key);
        Entry cur = buckets[idx];
        while (cur != null) {
            if (cur.key.equals(key)) {
                cur.value = value;
                return;
            }
            cur = cur.next;
        }
        buckets[idx] = new Entry(key, value, buckets[idx]);
        size++;
    }

    public boolean containsKey(String key) {
        int idx = index(key);
        Entry cur = buckets[idx];
        while (cur != null) {
            if (cur.key.equals(key)) return true;
            cur = cur.next;
        }
        return false;
    }

    public int getOrDefault(String key, int defaultValue) {
        int idx = index(key);
        Entry cur = buckets[idx];
        while (cur != null) {
            if (cur.key.equals(key)) return cur.value;
            cur = cur.next;
        }
        return defaultValue;
    }

    public int size() {
        return size;
    }

    public StringList keys() {
        StringList out = new StringList(size);
        for (Entry bucket : buckets) {
            Entry cur = bucket;
            while (cur != null) {
                out.add(cur.key);
                cur = cur.next;
            }
        }
        return out;
    }

    private void rehash() {
        Entry[] old = buckets;
        buckets = new Entry[old.length * 2];
        for (Entry bucket : old) {
            Entry cur = bucket;
            while (cur != null) {
                Entry next = cur.next;
                int idx = index(cur.key);
                cur.next = buckets[idx];
                buckets[idx] = cur;
                cur = next;
            }
        }
    }
}
