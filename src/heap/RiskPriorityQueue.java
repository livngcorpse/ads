package heap;

import model.Transaction;
import java.util.ArrayList;
import java.util.List;

/**
 * RiskPriorityQueue wraps MaxHeap with RiskTransaction objects.
 * Provides convenient methods for risk-based transaction processing.
 *
 * Time Complexity:
 * - Add Transaction: O(log n)
 * - Get Highest Risk: O(1)
 * - Remove Highest Risk: O(log n)
 * - Space: O(n)
 *
 * @author Financial System
 * @version 1.0
 */
public class RiskPriorityQueue {
    private final MaxHeap<RiskTransaction> heap;
    private int maxSize;

    /**
     * Creates a new RiskPriorityQueue with default capacity.
     *
     * Time Complexity: O(1)
     * Space Complexity: O(1)
     */
    public RiskPriorityQueue() {
        this(100);
    }

    /**
     * Creates a new RiskPriorityQueue with specified capacity.
     *
     * Time Complexity: O(1)
     * Space Complexity: O(1)
     *
     * @param maxSize Maximum number of transactions to track
     */
    public RiskPriorityQueue(int maxSize) {
        this.heap = new MaxHeap<>(maxSize);
        this.maxSize = maxSize;
    }

    /**
     * Adds a transaction to the priority queue with calculated risk score.
     *
     * Time Complexity: O(log n)
     *
     * @param transaction Transaction to add
     * @param riskScore Risk score
     * @return true if added successfully
     */
    public boolean add(Transaction transaction, double riskScore) {
        if (transaction == null) {
            return false;
        }
        RiskTransaction riskTxn = new RiskTransaction(transaction, riskScore);
        heap.offer(riskTxn);
        return true;
    }

    /**
     * Adds a transaction with automatic risk score calculation.
     *
     * Time Complexity: O(log n)
     *
     * @param transaction Transaction to add
     * @param amount Relative amount factor
     * @param frequency Transaction frequency
     * @param pathLength Path length
     * @param suspiciousPattern True if suspicious pattern detected
     * @return true if added successfully
     */
    public boolean add(Transaction transaction, double amount, int frequency,
                       int pathLength, boolean suspiciousPattern) {
        double riskScore = RiskScoreCalculator.calculateRiskScore(
                transaction, amount, frequency, pathLength, suspiciousPattern);
        return add(transaction, riskScore);
    }

    /**
     * Gets the transaction with highest risk score.
     *
     * Time Complexity: O(1)
     *
     * @return Highest risk transaction, or null if empty
     */
    public RiskTransaction peekHighestRisk() {
        return heap.peek();
    }

    /**
     * Removes and returns the transaction with highest risk score.
     *
     * Time Complexity: O(log n)
     *
     * @return Highest risk transaction, or null if empty
     */
    public RiskTransaction pollHighestRisk() {
        return heap.poll();
    }

    /**
     * Gets all transactions sorted by risk score (highest first).
     *
     * Time Complexity: O(n log n)
     *
     * @return List of transactions sorted by risk
     */
    public List<RiskTransaction> getAllSortedByRisk() {
        List<RiskTransaction> result = new ArrayList<>();
        // Create a copy to avoid modifying the heap
        MaxHeap<RiskTransaction> copy = new MaxHeap<>(heap.toArray());
        while (!copy.isEmpty()) {
            result.add(copy.poll());
        }
        return result;
    }

    /**
     * Gets the number of transactions in the queue.
     *
     * Time Complexity: O(1)
     *
     * @return Number of transactions
     */
    public int size() {
        return heap.size();
    }

    /**
     * Returns true if the queue is empty.
     *
     * Time Complexity: O(1)
     *
     * @return true if empty
     */
    public boolean isEmpty() {
        return heap.isEmpty();
    }

    /**
     * Clears all transactions from the queue.
     *
     * Time Complexity: O(1)
     */
    public void clear() {
        heap.clear();
    }

    /**
     * Returns the maximum capacity of the queue.
     *
     * Time Complexity: O(1)
     *
     * @return Maximum capacity
     */
    public int getMaxSize() {
        return maxSize;
    }

    /**
     * Returns a string representation of the queue.
     *
     * Time Complexity: O(1)
     */
    @Override
    public String toString() {
        return String.format("RiskPriorityQueue{size=%d, maxSize=%d}", heap.size(), maxSize);
    }
}
