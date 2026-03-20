package engine;

import heap.MaxHeap;
import heap.RiskTransaction;
import model.Transaction;
import model.TransactionStatus;

/**
 * TransactionQueue manages pending transactions based on risk priority.
 *
 * Time Complexity:
 * - Enqueue: O(log n)
 * - Dequeue: O(log n)
 * - Peek: O(1)
 * - Space: O(n)
 *
 * @author Financial System
 * @version 1.0
 */
public class TransactionQueue {
    private final MaxHeap<RiskTransaction> priorityQueue;
    private final int maxSize;

    /**
     * Creates a new TransactionQueue.
     *
     * @param maxSize Maximum number of pending transactions
     */
    public TransactionQueue(int maxSize) {
        this.priorityQueue = new MaxHeap<>(maxSize);
        this.maxSize = maxSize;
    }

    /**
     * Creates a TransactionQueue with default size.
     */
    public TransactionQueue() {
        this(100);
    }

    /**
     * Adds a transaction to the queue.
     *
     * Time Complexity: O(log n)
     *
     * @param transaction Transaction to add
     * @param riskScore Risk score for the transaction
     * @return true if added successfully
     */
    public boolean enqueue(Transaction transaction, double riskScore) {
        if (transaction == null) {
            return false;
        }

        RiskTransaction riskTxn = new RiskTransaction(transaction, riskScore);
        priorityQueue.offer(riskTxn);
        return true;
    }

    /**
     * Adds a transaction with automatic risk calculation.
     *
     * Time Complexity: O(log n)
     *
     * @param transaction Transaction to add
     * @return true if added successfully
     */
    public boolean enqueue(Transaction transaction) {
        return enqueue(transaction, 0.0);
    }

    /**
     * Removes and returns the highest priority transaction.
     *
     * Time Complexity: O(log n)
     *
     * @return Highest priority transaction, or null if empty
     */
    public RiskTransaction dequeue() {
        return priorityQueue.poll();
    }

    /**
     * Returns the highest priority transaction without removing it.
     *
     * Time Complexity: O(1)
     *
     * @return Highest priority transaction, or null if empty
     */
    public RiskTransaction peek() {
        return priorityQueue.peek();
    }

    /**
     * Returns the number of pending transactions.
     *
     * Time Complexity: O(1)
     *
     * @return Number of pending transactions
     */
    public int size() {
        return priorityQueue.size();
    }

    /**
     * Returns true if the queue is empty.
     *
     * Time Complexity: O(1)
     *
     * @return true if empty
     */
    public boolean isEmpty() {
        return priorityQueue.isEmpty();
    }

    /**
     * Returns true if the queue is full.
     *
     * Time Complexity: O(1)
     *
     * @return true if full
     */
    public boolean isFull() {
        return priorityQueue.size() >= maxSize;
    }

    /**
     * Clears all pending transactions.
     *
     * Time Complexity: O(1)
     */
    public void clear() {
        priorityQueue.clear();
    }

    /**
     * Returns all pending transactions sorted by priority.
     *
     * Time Complexity: O(n log n)
     *
     * @return List of transactions sorted by risk (highest first)
     */
    public java.util.List<RiskTransaction> getAll() {
        java.util.List<RiskTransaction> result = new java.util.ArrayList<>();
        MaxHeap<RiskTransaction> copy = new MaxHeap<>(priorityQueue.toArray());
        while (!copy.isEmpty()) {
            result.add(copy.poll());
        }
        return result;
    }

    /**
     * Returns the maximum capacity.
     *
     * Time Complexity: O(1)
     *
     * @return Maximum capacity
     */
    public int getMaxSize() {
        return maxSize;
    }
}
