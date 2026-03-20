package model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Transaction model representing a financial transaction between accounts.
 * Includes metadata for fraud detection and risk analysis.
 *
 * @author Financial System
 * @version 1.0
 */
public class Transaction {
    private final String transactionId;
    private final String fromAccountId;
    private final String toAccountId;
    private final double amount;
    private final LocalDateTime timestamp;
    private TransactionStatus status;
    private String routingPath;
    private double riskScore;
    private String riskFactors;
    private String description;

    /**
     * Creates a new transaction.
     *
     * Time Complexity: O(1)
     * Space Complexity: O(1)
     *
     * @param transactionId Unique transaction identifier
     * @param fromAccountId Source account ID
     * @param toAccountId Destination account ID
     * @param amount Transaction amount
     */
    public Transaction(String transactionId, String fromAccountId, String toAccountId, double amount) {
        this.transactionId = transactionId;
        this.fromAccountId = fromAccountId;
        this.toAccountId = toAccountId;
        this.amount = amount;
        this.timestamp = LocalDateTime.now();
        this.status = TransactionStatus.PENDING;
        this.routingPath = "";
        this.riskScore = 0.0;
        this.riskFactors = "";
        this.description = "";
    }

    // Getters
    public String getTransactionId() {
        return transactionId;
    }

    public String getFromAccountId() {
        return fromAccountId;
    }

    public String getToAccountId() {
        return toAccountId;
    }

    public double getAmount() {
        return amount;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public TransactionStatus getStatus() {
        return status;
    }

    public String getRoutingPath() {
        return routingPath;
    }

    public double getRiskScore() {
        return riskScore;
    }

    public String getRiskFactors() {
        return riskFactors;
    }

    public String getDescription() {
        return description;
    }

    // Setters
    public void setStatus(TransactionStatus status) {
        this.status = status;
    }

    public void setRoutingPath(String routingPath) {
        this.routingPath = routingPath;
    }

    public void setRiskScore(double riskScore) {
        this.riskScore = riskScore;
    }

    public void setRiskFactors(String riskFactors) {
        this.riskFactors = riskFactors;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Transaction that = (Transaction) o;
        return transactionId != null ? transactionId.equals(that.transactionId) : that.transactionId == null;
    }

    @Override
    public int hashCode() {
        return transactionId != null ? transactionId.hashCode() : 0;
    }

    @Override
    public String toString() {
        return String.format("Transaction{id='%s', from='%s', to='%s', amount=%.2f, status=%s, risk=%.1f}",
                transactionId, fromAccountId, toAccountId, amount, status, riskScore);
    }
}
