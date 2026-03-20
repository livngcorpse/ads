package heap;

import model.Transaction;

/**
 * RiskTransaction wrapper for transactions with risk scores.
 * Implements Comparable for use in MaxHeap.
 *
 * @author Financial System
 * @version 1.0
 */
public class RiskTransaction implements Comparable<RiskTransaction> {
    private final Transaction transaction;
    private double riskScore;
    private final long timestamp;

    /**
     * Creates a new RiskTransaction wrapper.
     *
     * @param transaction Original transaction
     * @param riskScore Risk score for the transaction
     */
    public RiskTransaction(Transaction transaction, double riskScore) {
        this.transaction = transaction;
        this.riskScore = riskScore;
        this.timestamp = System.currentTimeMillis();
    }

    /**
     * Creates a new RiskTransaction with default risk score of 0.
     *
     * @param transaction Original transaction
     */
    public RiskTransaction(Transaction transaction) {
        this(transaction, 0.0);
    }

    // Getters
    public Transaction getTransaction() {
        return transaction;
    }

    public double getRiskScore() {
        return riskScore;
    }

    public long getTimestamp() {
        return timestamp;
    }

    /**
     * Updates the risk score.
     *
     * @param newRiskScore New risk score
     */
    public void updateRiskScore(double newRiskScore) {
        this.riskScore = newRiskScore;
    }

    @Override
    public int compareTo(RiskTransaction other) {
        // For max heap, compare in reverse order
        return Double.compare(other.riskScore, this.riskScore);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        RiskTransaction that = (RiskTransaction) o;
        return transaction != null && transaction.equals(that.transaction);
    }

    @Override
    public int hashCode() {
        return transaction != null ? transaction.hashCode() : 0;
    }

    @Override
    public String toString() {
        return String.format("RiskTransaction{txnId='%s', amount=%.2f, riskScore=%.1f, time=%d}",
                transaction.getTransactionId(),
                transaction.getAmount(),
                riskScore,
                timestamp);
    }
}
