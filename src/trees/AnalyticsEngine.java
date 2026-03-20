package trees;

import java.util.ArrayList;
import java.util.List;

/**
 * Analytics Engine using Segment Tree for real-time transaction analysis.
 * Tracks transaction amounts and provides pattern analysis.
 *
 * Time Complexity:
 * - Record Transaction: O(log n)
 * - Get Total Volume: O(1)
 * - Get Max in Range: O(log n)
 * - Get Recent Pattern: O(n) to build tree
 * - Space: O(n)
 *
 * @author Financial System
 * @version 1.0
 */
public class AnalyticsEngine {
    private SegmentTree sumTree;
    private SegmentTree maxTree;
    private final int maxSize;
    private final List<Integer> transactionHistory;
    private int currentIndex;

    /**
     * Creates an Analytics Engine with specified capacity.
     *
     * Time Complexity: O(1)
     * Space Complexity: O(n)
     *
     * @param capacity Maximum number of transactions to track
     */
    public AnalyticsEngine(int capacity) {
        this.maxSize = capacity;
        this.transactionHistory = new ArrayList<>(capacity);
        this.currentIndex = 0;

        // Initialize with zeros
        int[] initialData = new int[capacity];
        for (int i = 0; i < capacity; i++) {
            initialData[i] = 0;
        }

        this.sumTree = new SegmentTree(initialData);
        this.maxTree = SegmentTree.createMaxTree(initialData);
    }

    /**
     * Records a new transaction.
     *
     * Time Complexity: O(log n)
     * Space Complexity: O(1)
     *
     * @param amount Transaction amount
     */
    public void recordTransaction(int amount) {
        if (transactionHistory.size() < maxSize) {
            transactionHistory.add(amount);
        } else {
            // Overwrite oldest transaction (circular buffer)
            transactionHistory.set(currentIndex, amount);
        }

        // Update segment trees
        sumTree.update(currentIndex, amount);
        maxTree.update(currentIndex, amount);

        // Move to next position (circular)
        currentIndex = (currentIndex + 1) % maxSize;
    }

    /**
     * Records multiple transactions.
     *
     * Time Complexity: O(n log n)
     *
     * @param amounts Array of transaction amounts
     */
    public void recordTransactions(int[] amounts) {
        for (int amount : amounts) {
            recordTransaction(amount);
        }
    }

    /**
     * Gets the total transaction volume in the last N transactions.
     *
     * Time Complexity: O(log n)
     *
     * @param count Number of recent transactions to sum
     * @return Total transaction volume
     */
    public long getTotalVolume(int count) {
        int validCount = Math.min(count, getSize());
        if (validCount == 0) {
            return 0;
        }

        int start = Math.max(0, currentIndex - validCount);
        int end = currentIndex - 1;

        if (start <= end) {
            return sumTree.querySum(start, end);
        } else {
            // Wrap around case
            long part1 = sumTree.querySum(start, maxSize - 1);
            long part2 = sumTree.querySum(0, end);
            return part1 + part2;
        }
    }

    /**
     * Gets the maximum transaction amount in the last N transactions.
     *
     * Time Complexity: O(log n)
     *
     * @param count Number of recent transactions to check
     * @return Maximum transaction amount
     */
    public int getMaxTransaction(int count) {
        int validCount = Math.min(count, getSize());
        if (validCount == 0) {
            return 0;
        }

        int start = Math.max(0, currentIndex - validCount);
        int end = currentIndex - 1;

        if (start <= end) {
            return (int) maxTree.queryMax(start, end);
        } else {
            // Wrap around case
            long part1 = maxTree.queryMax(start, maxSize - 1);
            long part2 = maxTree.queryMax(0, end);
            return (int) Math.max(part1, part2);
        }
    }

    /**
     * Gets the average transaction amount in the last N transactions.
     *
     * Time Complexity: O(log n)
     *
     * @param count Number of recent transactions
     * @return Average transaction amount
     */
    public double getAverageTransaction(int count) {
        int validCount = Math.min(count, getSize());
        if (validCount == 0) {
            return 0.0;
        }
        return (double) getTotalVolume(validCount) / validCount;
    }

    /**
     * Gets the number of transactions recorded.
     *
     * Time Complexity: O(1)
     *
     * @return Number of transactions
     */
    public int getSize() {
        return Math.min(transactionHistory.size(), maxSize);
    }

    /**
     * Gets recent transaction amounts.
     *
     * Time Complexity: O(n)
     * Space Complexity: O(n)
     *
     * @param count Number of transactions to retrieve
     * @return List of recent transaction amounts
     */
    public List<Integer> getRecentTransactions(int count) {
        int validCount = Math.min(count, getSize());
        List<Integer> result = new ArrayList<>(validCount);

        if (validCount == 0) {
            return result;
        }

        int start = Math.max(0, currentIndex - validCount);

        if (start <= currentIndex - 1) {
            for (int i = start; i < currentIndex; i++) {
                result.add(transactionHistory.get(i));
            }
        } else {
            // Wrap around case
            for (int i = start; i < maxSize; i++) {
                result.add(transactionHistory.get(i));
            }
            for (int i = 0; i < currentIndex; i++) {
                result.add(transactionHistory.get(i));
            }
        }

        return result;
    }

    /**
     * Detects if there's a pattern of large transactions.
     *
     * Time Complexity: O(n)
     *
     * @param threshold Minimum amount to consider as "large"
     * @param count Number of recent transactions to check
     * @return true if multiple large transactions detected
     */
    public boolean hasLargeTransactionPattern(int threshold, int count) {
        int validCount = Math.min(count, getSize());
        if (validCount == 0) {
            return false;
        }

        int largeCount = 0;
        for (int i = 0; i < validCount; i++) {
            int amount = getRecentTransactions(validCount).get(i);
            if (amount >= threshold) {
                largeCount++;
            }
        }

        return largeCount >= 3; // Flag if 3 or more large transactions
    }

    /**
     * Resets the analytics engine.
     *
     * Time Complexity: O(n)
     * Space Complexity: O(1)
     */
    public void reset() {
        transactionHistory.clear();
        currentIndex = 0;
        int[] initialData = new int[maxSize];
        for (int i = 0; i < maxSize; i++) {
            initialData[i] = 0;
        }
        // Rebuild trees by creating new SegmentTree instances
        this.sumTree = new SegmentTree(initialData);
        this.maxTree = SegmentTree.createMaxTree(initialData);
    }

    /**
     * Returns a string representation of the analytics.
     *
     * Time Complexity: O(n)
     */
    @Override
    public String toString() {
        return String.format("AnalyticsEngine{size=%d, totalVolume=%d, maxTransaction=%d}",
                getSize(), getTotalVolume(getSize()), getMaxTransaction(getSize()));
    }
}
