package heap;

/**
 * Max Heap implementation for priority-based transaction processing.
 * Used for risk detection where highest risk transactions are processed first.
 *
 * Time Complexity:
 * - Insert (offer): O(log n)
 * - Extract Max (poll): O(log n)
 * - Peek: O(1)
 * - Space: O(n)
 *
 * @author Financial System
 * @version 1.0
 */
public class MaxHeap<T extends Comparable<T>> {
    private T[] heap;
    private int size;
    private static final int DEFAULT_CAPACITY = 16;

    /**
     * Creates a new MaxHeap with default capacity.
     *
     * Time Complexity: O(1)
     * Space Complexity: O(1)
     */
    @SuppressWarnings("unchecked")
    public MaxHeap() {
        heap = (T[]) new Comparable[DEFAULT_CAPACITY];
        size = 0;
    }

    /**
     * Creates a new MaxHeap with specified capacity.
     *
     * Time Complexity: O(1)
     * Space Complexity: O(capacity)
     *
     * @param capacity Initial capacity
     */
    @SuppressWarnings("unchecked")
    public MaxHeap(int capacity) {
        if (capacity < 1) {
            capacity = DEFAULT_CAPACITY;
        }
        heap = (T[]) new Comparable[capacity];
        size = 0;
    }

    /**
     * Creates a MaxHeap from an existing array.
     *
     * Time Complexity: O(n)
     * Space Complexity: O(n)
     *
     * @param items Array of items
     */
    @SuppressWarnings("unchecked")
    public MaxHeap(T[] items) {
        heap = (T[]) new Comparable[items.length * 2];
        System.arraycopy(items, 0, heap, 0, items.length);
        size = items.length;
        buildHeap();
    }

    /**
     * Builds a heap from an unsorted array in O(n) time.
     */
    private void buildHeap() {
        for (int i = (size / 2) - 1; i >= 0; i--) {
            heapifyDown(i);
        }
    }

    /**
     * Inserts an item into the heap.
     *
     * Time Complexity: O(log n)
     * Space Complexity: O(1)
     *
     * @param item Item to insert
     * @return true if successful
     */
    public boolean offer(T item) {
        if (size >= heap.length) {
            resize(heap.length * 2);
        }

        heap[size] = item;
        heapifyUp(size);
        size++;
        return true;
    }

    /**
     * Inserts an item without checking capacity (internal use).
     */
    private void ensureCapacity(int minCapacity) {
        if (minCapacity > heap.length) {
            int newCapacity = Math.max(heap.length * 2, minCapacity);
            @SuppressWarnings("unchecked")
            T[] newHeap = (T[]) new Comparable[newCapacity];
            System.arraycopy(heap, 0, newHeap, 0, size);
            heap = newHeap;
        }
    }

    /**
     * Moves an item up to maintain heap property.
     *
     * Time Complexity: O(log n)
     */
    private void heapifyUp(int index) {
        while (index > 0) {
            int parent = (index - 1) / 2;
            if (heap[index].compareTo(heap[parent]) <= 0) {
                break;
            }
            swap(index, parent);
            index = parent;
        }
    }

    /**
     * Extracts and returns the maximum item.
     *
     * Time Complexity: O(log n)
     * Space Complexity: O(1)
     *
     * @return Maximum item, or null if heap is empty
     */
    public T poll() {
        if (size == 0) {
            return null;
        }

        T max = heap[0];
        heap[0] = heap[--size];
        heap[size] = null; // Avoid memory leak

        if (size > 0) {
            heapifyDown(0);
        }

        // Shrink array if too large
        if (size > 0 && size < heap.length / 4) {
            resize(heap.length / 2);
        }

        return max;
    }

    /**
     * Returns the maximum item without removing it.
     *
     * Time Complexity: O(1)
     *
     * @return Maximum item, or null if heap is empty
     */
    public T peek() {
        if (size == 0) {
            return null;
        }
        return heap[0];
    }

    /**
     * Moves an item down to maintain heap property.
     *
     * Time Complexity: O(log n)
     */
    private void heapifyDown(int index) {
        while (true) {
            int largest = index;
            int left = 2 * index + 1;
            int right = 2 * index + 2;

            if (left < size && heap[left].compareTo(heap[largest]) > 0) {
                largest = left;
            }

            if (right < size && heap[right].compareTo(heap[largest]) > 0) {
                largest = right;
            }

            if (largest == index) {
                break;
            }

            swap(index, largest);
            index = largest;
        }
    }

    /**
     * Swaps two items in the heap.
     */
    private void swap(int i, int j) {
        T temp = heap[i];
        heap[i] = heap[j];
        heap[j] = temp;
    }

    /**
     * Resizes the internal array.
     *
     * Time Complexity: O(n)
     * Space Complexity: O(n)
     */
    @SuppressWarnings("unchecked")
    private void resize(int newCapacity) {
        T[] newHeap = (T[]) new Comparable[newCapacity];
        System.arraycopy(heap, 0, newHeap, 0, size);
        heap = newHeap;
    }

    /**
     * Removes a specific item from the heap.
     *
     * Time Complexity: O(n) for search + O(log n) for removal
     *
     * @param item Item to remove
     * @return true if item was found and removed
     */
    public boolean remove(T item) {
        for (int i = 0; i < size; i++) {
            if (heap[i].equals(item)) {
                heap[i] = heap[--size];
                heap[size] = null;

                // Re-heapify from this position
                if (i > 0 && heap[i].compareTo(heap[(i - 1) / 2]) > 0) {
                    heapifyUp(i);
                } else {
                    heapifyDown(i);
                }

                return true;
            }
        }
        return false;
    }

    /**
     * Checks if an item exists in the heap.
     *
     * Time Complexity: O(n)
     *
     * @param item Item to check
     * @return true if item exists
     */
    public boolean contains(T item) {
        for (int i = 0; i < size; i++) {
            if (heap[i].equals(item)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns the number of items in the heap.
     *
     * Time Complexity: O(1)
     *
     * @return Number of items
     */
    public int size() {
        return size;
    }

    /**
     * Returns true if the heap is empty.
     *
     * Time Complexity: O(1)
     *
     * @return true if empty
     */
    public boolean isEmpty() {
        return size == 0;
    }

    /**
     * Clears all items from the heap.
     *
     * Time Complexity: O(1)
     * Space Complexity: O(1)
     */
    public void clear() {
        for (int i = 0; i < size; i++) {
            heap[i] = null;
        }
        size = 0;
    }

    /**
     * Returns a copy of the heap array (unsorted).
     *
     * Time Complexity: O(n)
     * Space Complexity: O(n)
     *
     * @return Copy of internal array
     */
    public T[] toArray() {
        @SuppressWarnings("unchecked")
        T[] result = (T[]) new Comparable[size];
        System.arraycopy(heap, 0, result, 0, size);
        return result;
    }

    /**
     * Returns a string representation of the heap.
     *
     * Time Complexity: O(n)
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("MaxHeap{size=").append(size).append(", [");
        for (int i = 0; i < size; i++) {
            if (i > 0) sb.append(", ");
            sb.append(heap[i]);
        }
        sb.append("]}");
        return sb.toString();
    }

    /**
     * Builds a max heap from an array (static method).
     *
     * Time Complexity: O(n)
     *
     * @param array Input array
     */
    public static <T extends Comparable<T>> void heapify(T[] array) {
        int n = array.length;
        for (int i = (n / 2) - 1; i >= 0; i--) {
            heapifyDownStatic(array, i, n);
        }
    }

    /**
     * Heapify down for static array operations.
     */
    private static <T extends Comparable<T>> void heapifyDownStatic(T[] array, int index, int size) {
        while (true) {
            int largest = index;
            int left = 2 * index + 1;
            int right = 2 * index + 2;

            if (left < size && array[left].compareTo(array[largest]) > 0) {
                largest = left;
            }

            if (right < size && array[right].compareTo(array[largest]) > 0) {
                largest = right;
            }

            if (largest == index) {
                break;
            }

            T temp = array[index];
            array[index] = array[largest];
            array[largest] = temp;

            index = largest;
        }
    }
}
