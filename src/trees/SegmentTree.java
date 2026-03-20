package trees;

/**
 * Segment Tree implementation for efficient range queries and updates.
 * Supports range sum queries and range maximum queries.
 *
 * Time Complexity:
 * - Build: O(n)
 * - Update: O(log n)
 * - Query: O(log n)
 * - Space: O(4n) for the tree array
 *
 * @author Financial System
 * @version 1.0
 */
public class SegmentTree {
    private final long[] tree;
    private final int[] original;
    private final int size;

    /**
     * Creates a Segment Tree from an array for range sum queries.
     *
     * Time Complexity: O(n)
     * Space Complexity: O(n)
     *
     * @param arr Input array of transaction amounts
     */
    public SegmentTree(int[] arr) {
        this.size = arr.length;
        this.original = arr.clone();
        this.tree = new long[4 * size];
        buildTree(0, 0, size - 1);
    }

    /**
     * Builds the segment tree recursively.
     *
     * Time Complexity: O(n)
     * Space Complexity: O(n) for recursion stack
     */
    private void buildTree(int node, int start, int end) {
        if (start == end) {
            // Leaf node
            tree[node] = original[start];
        } else {
            int mid = (start + end) / 2;
            int leftChild = 2 * node + 1;
            int rightChild = 2 * node + 2;

            buildTree(leftChild, start, mid);
            buildTree(rightChild, mid + 1, end);

            // Internal node stores sum of children
            tree[node] = tree[leftChild] + tree[rightChild];
        }
    }

    /**
     * Query the sum of elements in range [left, right].
     *
     * Time Complexity: O(log n)
     * Space Complexity: O(log n) for recursion stack
     *
     * @param left Left boundary (inclusive)
     * @param right Right boundary (inclusive)
     * @return Sum of elements in the range
     */
    public long querySum(int left, int right) {
        if (left < 0 || right >= size || left > right) {
            throw new IllegalArgumentException("Invalid range: [" + left + ", " + right + "]");
        }
        return querySum(0, 0, size - 1, left, right);
    }

    /**
     * Helper method for range sum query.
     */
    private long querySum(int node, int start, int end, int left, int right) {
        // No overlap
        if (right < start || end < left) {
            return 0;
        }

        // Complete overlap
        if (left <= start && end <= right) {
            return tree[node];
        }

        // Partial overlap
        int mid = (start + end) / 2;
        int leftChild = 2 * node + 1;
        int rightChild = 2 * node + 2;

        long leftSum = querySum(leftChild, start, mid, left, right);
        long rightSum = querySum(rightChild, mid + 1, end, left, right);

        return leftSum + rightSum;
    }

    /**
     * Update the value at a specific index.
     *
     * Time Complexity: O(log n)
     * Space Complexity: O(log n) for recursion stack
     *
     * @param index Index to update
     * @param newValue New value
     */
    public void update(int index, int newValue) {
        if (index < 0 || index >= size) {
            throw new IllegalArgumentException("Invalid index: " + index);
        }
        update(0, 0, size - 1, index, newValue);
        original[index] = newValue;
    }

    /**
     * Helper method for update operation.
     */
    private void update(int node, int start, int end, int index, int newValue) {
        if (start == end) {
            // Leaf node
            tree[node] = newValue;
        } else {
            int mid = (start + end) / 2;
            int leftChild = 2 * node + 1;
            int rightChild = 2 * node + 2;

            if (index <= mid) {
                update(leftChild, start, mid, index, newValue);
            } else {
                update(rightChild, mid + 1, end, index, newValue);
            }

            // Update internal node
            tree[node] = tree[leftChild] + tree[rightChild];
        }
    }

    /**
     * Get the value at a specific index.
     *
     * Time Complexity: O(1)
     *
     * @param index Index to read
     * @return Value at index
     */
    public int get(int index) {
        if (index < 0 || index >= size) {
            throw new IllegalArgumentException("Invalid index: " + index);
        }
        return original[index];
    }

    /**
     * Get the total sum of all elements.
     *
     * Time Complexity: O(1)
     *
     * @return Total sum
     */
    public long getTotalSum() {
        return tree[0];
    }

    /**
     * Returns the size of the tree.
     *
     * Time Complexity: O(1)
     *
     * @return Number of elements
     */
    public int size() {
        return size;
    }

    /**
     * Returns a string representation of the tree.
     *
     * Time Complexity: O(n)
     * Space Complexity: O(n)
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("SegmentTree{size=").append(size).append(", tree=[");
        for (int i = 0; i < Math.min(20, size); i++) {
            if (i > 0) sb.append(", ");
            sb.append(original[i]);
        }
        if (size > 20) {
            sb.append("...");
        }
        sb.append("]}");
        return sb.toString();
    }

    // ==================== Maximum Segment Tree ====================

    /**
     * Creates a Segment Tree for range maximum queries.
     *
     * Time Complexity: O(n)
     * Space Complexity: O(n)
     *
     * @param arr Input array
     * @return New SegmentTree configured for max queries
     */
    public static SegmentTree createMaxTree(int[] arr) {
        SegmentTree tree = new SegmentTree(arr);
        // Override buildTree for max instead of sum
        tree.buildMaxTree(0, 0, arr.length - 1);
        return tree;
    }

    /**
     * Builds the segment tree for max queries.
     */
    private void buildMaxTree(int node, int start, int end) {
        if (start == end) {
            tree[node] = original[start];
        } else {
            int mid = (start + end) / 2;
            int leftChild = 2 * node + 1;
            int rightChild = 2 * node + 2;

            buildMaxTree(leftChild, start, mid);
            buildMaxTree(rightChild, mid + 1, end);

            tree[node] = Math.max(tree[leftChild], tree[rightChild]);
        }
    }

    /**
     * Query the maximum in range [left, right].
     *
     * Time Complexity: O(log n)
     *
     * @param left Left boundary (inclusive)
     * @param right Right boundary (inclusive)
     * @return Maximum value in the range
     */
    public long queryMax(int left, int right) {
        if (left < 0 || right >= size) {
            throw new IllegalArgumentException("Invalid range");
        }
        return queryMax(0, 0, size - 1, left, right);
    }

    /**
     * Helper method for range max query.
     */
    private long queryMax(int node, int start, int end, int left, int right) {
        if (right < start || end < left) {
            return Long.MIN_VALUE;
        }

        if (left <= start && end <= right) {
            return tree[node];
        }

        int mid = (start + end) / 2;
        int leftChild = 2 * node + 1;
        int rightChild = 2 * node + 2;

        long leftMax = queryMax(leftChild, start, mid, left, right);
        long rightMax = queryMax(rightChild, mid + 1, end, left, right);

        return Math.max(leftMax, rightMax);
    }

    /**
     * Get the maximum value in the entire tree.
     *
     * Time Complexity: O(1)
     *
     * @return Maximum value
     */
    public long getMax() {
        return tree[0];
    }
}
