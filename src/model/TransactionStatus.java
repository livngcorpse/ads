package model;

/**
 * Enum representing the status of a transaction.
 * Used to track the current state of a transaction throughout its lifecycle.
 *
 * @author Financial System
 * @version 1.0
 */
public enum TransactionStatus {
    PENDING,      // Transaction pending processing
    PROCESSING,   // Transaction currently being processed
    ALLOWED,      // Transaction approved and completed
    FLAGGED,      // Transaction flagged for review
    BLOCKED       // Transaction blocked due to high risk
}
