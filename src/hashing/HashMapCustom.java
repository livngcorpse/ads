package hashing;

import java.util.*;

/**
 * Custom HashMap implementation using chaining for collision resolution.
 * Supports generic key-value storage with dynamic resizing.
 *
 * Time Complexity:
 * - Put: O(1) average, O(n) worst case
 * - Get: O(1) average, O(n) worst case
 * - Remove: O(1) average, O(n) worst case
 * - Space: O(n)
 *
 * @author Financial System
 * @version 1.0
 */
public class HashMapCustom<K, V> {
    private static final int DEFAULT_INITIAL_CAPACITY = 16;
    private static final float DEFAULT_LOAD_FACTOR = 0.75f;

    private Entry<K, V>[] buckets;
    private int size;
    private int capacity;
    private final float loadFactor;

    /**
     * Creates a new HashMap with default capacity and load factor.
     *
     * Time Complexity: O(1)
     * Space Complexity: O(1)
     */
    public HashMapCustom() {
        this(DEFAULT_INITIAL_CAPACITY, DEFAULT_LOAD_FACTOR);
    }

    /**
     * Creates a new HashMap with specified initial capacity.
     *
     * Time Complexity: O(1)
     * Space Complexity: O(capacity)
     *
     * @param initialCapacity Initial number of buckets
     */
    public HashMapCustom(int initialCapacity) {
        this(initialCapacity, DEFAULT_LOAD_FACTOR);
    }

    /**
     * Creates a new HashMap with specified capacity and load factor.
     *
     * Time Complexity: O(1)
     * Space Complexity: O(capacity)
     *
     * @param initialCapacity Initial number of buckets
     * @param loadFactor Load factor for resizing
     */
    @SuppressWarnings("unchecked")
    public HashMapCustom(int initialCapacity, float loadFactor) {
        if (initialCapacity < 1) {
            initialCapacity = 1;
        }
        if (loadFactor <= 0 || Float.isNaN(loadFactor)) {
            loadFactor = DEFAULT_LOAD_FACTOR;
        }

        this.capacity = tableSizeFor(initialCapacity);
        this.loadFactor = loadFactor;
        this.buckets = new Entry[this.capacity];
        this.size = 0;
    }

    /**
     * Returns the smallest power of 2 >= the given capacity.
     */
    private int tableSizeFor(int cap) {
        int n = cap - 1;
        n |= n >>> 1;
        n |= n >>> 2;
        n |= n >>> 4;
        n |= n >>> 8;
        n |= n >>> 16;
        return (n < 0) ? 1 : (n >= (1 << 30)) ? (1 << 30) : n + 1;
    }

    /**
     * Computes hash code for the key.
     *
     * Time Complexity: O(1)
     * Space Complexity: O(1)
     */
    private int hash(K key) {
        if (key == null) {
            return 0;
        }
        return hash(key.hashCode());
    }

    /**
     * Spreads higher bits of hash to lower bits for better distribution.
     */
    private int hash(int h) {
        return (h ^ (h >>> 16)) & (capacity - 1);
    }

    /**
     * Inserts or updates a key-value pair.
     *
     * Time Complexity: O(1) average
     * Space Complexity: O(1)
     *
     * @param key The key
     * @param value The value
     * @return previous value if key existed, null otherwise
     */
    public V put(K key, V value) {
        if (key == null) {
            return putForNullKey(value);
        }

        int index = hash(key);
        Entry<K, V> head = buckets[index];

        // Check if key already exists
        Entry<K, V> current = head;
        while (current != null) {
            if (current.key.equals(key)) {
                V oldValue = current.value;
                current.value = value;
                return oldValue;
            }
            current = current.next;
        }

        // Insert new entry at head of list
        Entry<K, V> newEntry = new Entry<>(key, value, head);
        buckets[index] = newEntry;
        size++;

        // Check if resize is needed
        if (size > capacity * loadFactor) {
            resize(capacity * 2);
        }

        return null;
    }

    /**
     * Handles null key insertion (stored at index 0).
     */
    private V putForNullKey(V value) {
        Entry<K, V> head = buckets[0];
        Entry<K, V> current = head;

        while (current != null) {
            if (current.key == null) {
                V oldValue = current.value;
                current.value = value;
                return oldValue;
            }
            current = current.next;
        }

        Entry<K, V> newEntry = new Entry<>(null, value, head);
        buckets[0] = newEntry;
        size++;

        if (size > capacity * loadFactor) {
            resize(capacity * 2);
        }

        return null;
    }

    /**
     * Retrieves value for the given key.
     *
     * Time Complexity: O(1) average
     * Space Complexity: O(1)
     *
     * @param key The key to look up
     * @return value if found, null otherwise
     */
    public V get(K key) {
        if (key == null) {
            return getForNullKey();
        }

        int index = hash(key);
        Entry<K, V> entry = buckets[index];

        while (entry != null) {
            if (entry.key.equals(key)) {
                return entry.value;
            }
            entry = entry.next;
        }

        return null;
    }

    /**
     * Handles null key retrieval.
     */
    private V getForNullKey() {
        Entry<K, V> entry = buckets[0];
        while (entry != null) {
            if (entry.key == null) {
                return entry.value;
            }
            entry = entry.next;
        }
        return null;
    }

    /**
     * Removes the mapping for the given key.
     *
     * Time Complexity: O(1) average
     * Space Complexity: O(1)
     *
     * @param key The key to remove
     * @return previous value if key existed, null otherwise
     */
    public V remove(K key) {
        if (key == null) {
            return removeForNullKey();
        }

        int index = hash(key);
        Entry<K, V> head = buckets[index];
        Entry<K, V> prev = null;

        while (head != null) {
            if (head.key.equals(key)) {
                V oldValue = head.value;
                if (prev == null) {
                    buckets[index] = head.next;
                } else {
                    prev.next = head.next;
                }
                size--;
                return oldValue;
            }
            prev = head;
            head = head.next;
        }

        return null;
    }

    /**
     * Handles null key removal.
     */
    private V removeForNullKey() {
        Entry<K, V> head = buckets[0];
        Entry<K, V> prev = null;

        while (head != null) {
            if (head.key == null) {
                V oldValue = head.value;
                if (prev == null) {
                    buckets[0] = head.next;
                } else {
                    prev.next = head.next;
                }
                size--;
                return oldValue;
            }
            prev = head;
            head = head.next;
        }

        return null;
    }

    /**
     * Checks if the map contains the given key.
     *
     * Time Complexity: O(1) average
     * Space Complexity: O(1)
     *
     * @param key The key to check
     * @return true if key exists, false otherwise
     */
    public boolean containsKey(K key) {
        return get(key) != null;
    }

    /**
     * Checks if the map contains the given value.
     *
     * Time Complexity: O(n)
     * Space Complexity: O(1)
     *
     * @param value The value to check
     * @return true if value exists, false otherwise
     */
    public boolean containsValue(V value) {
        if (value == null) {
            for (Entry<K, V> bucket : buckets) {
                Entry<K, V> entry = bucket;
                while (entry != null) {
                    if (entry.value == null) {
                        return true;
                    }
                    entry = entry.next;
                }
            }
        } else {
            for (Entry<K, V> bucket : buckets) {
                Entry<K, V> entry = bucket;
                while (entry != null) {
                    if (value.equals(entry.value)) {
                        return true;
                    }
                    entry = entry.next;
                }
            }
        }
        return false;
    }

    /**
     * Resizes the hash table when load factor is exceeded.
     *
     * Time Complexity: O(n)
     * Space Complexity: O(n)
     *
     * @param newCapacity New capacity for the hash table
     */
    @SuppressWarnings("unchecked")
    private void resize(int newCapacity) {
        Entry<K, V>[] oldBuckets = buckets;
        buckets = new Entry[newCapacity];
        capacity = newCapacity;
        size = 0;

        for (Entry<K, V> entry : oldBuckets) {
            while (entry != null) {
                put(entry.key, entry.value);
                entry = entry.next;
            }
        }
    }

    /**
     * Clears all entries from the map.
     *
     * Time Complexity: O(1)
     * Space Complexity: O(1)
     */
    public void clear() {
        Arrays.fill(buckets, null);
        size = 0;
    }

    /**
     * Returns the number of key-value pairs in the map.
     *
     * Time Complexity: O(1)
     *
     * @return Number of entries
     */
    public int size() {
        return size;
    }

    /**
     * Returns true if the map is empty.
     *
     * Time Complexity: O(1)
     *
     * @return true if empty
     */
    public boolean isEmpty() {
        return size == 0;
    }

    /**
     * Returns a set of all keys in the map.
     *
     * Time Complexity: O(n)
     * Space Complexity: O(n)
     *
     * @return Set of keys
     */
    public Set<K> keySet() {
        Set<K> keys = new HashSet<>();
        for (Entry<K, V> bucket : buckets) {
            Entry<K, V> entry = bucket;
            while (entry != null) {
                keys.add(entry.key);
                entry = entry.next;
            }
        }
        return keys;
    }

    /**
     * Returns a collection of all values in the map.
     *
     * Time Complexity: O(n)
     * Space Complexity: O(n)
     *
     * @return Collection of values
     */
    public Collection<V> values() {
        Collection<V> values = new ArrayList<>();
        for (Entry<K, V> bucket : buckets) {
            Entry<K, V> entry = bucket;
            while (entry != null) {
                values.add(entry.value);
                entry = entry.next;
            }
        }
        return values;
    }

    /**
     * Entry class representing a key-value pair in the hash table.
     */
    private static class Entry<K, V> {
        K key;
        V value;
        Entry<K, V> next;

        Entry(K key, V value, Entry<K, V> next) {
            this.key = key;
            this.value = value;
            this.next = next;
        }
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("HashMapCustom{size=").append(size).append(", capacity=").append(capacity).append(", loadFactor=").append(loadFactor).append("}");
        return sb.toString();
    }
}
