package utils;

import model.Account;
import model.Transaction;

/**
 * TransactionValidator validates transactions before processing.
 * Checks for basic validity like sufficient funds and account status.
 *
 * @author Financial System
 * @version 1.0
 */
public class TransactionValidator {

    /**
     * Validates a transaction for basic requirements.
     *
     * Time Complexity: O(1)
     * Space Complexity: O(1)
     *
     * @param transaction Transaction to validate
     * @param sender Sender account
     * @param receiver Receiver account
     * @return ValidationResult with validity and messages
     */
    public static ValidationResult validateTransaction(Transaction transaction,
                                                       Account sender,
                                                       Account receiver) {
        if (transaction == null) {
            return new ValidationResult(false, "Transaction is null");
        }

        if (sender == null) {
            return new ValidationResult(false, "Sender account not found");
        }

        if (receiver == null) {
            return new ValidationResult(false, "Receiver account not found");
        }

        // Check if sender account is active
        if (!sender.isActive()) {
            return new ValidationResult(false, "Sender account is inactive");
        }

        // Check if receiver account is active
        if (!receiver.isActive()) {
            return new ValidationResult(false, "Receiver account is inactive");
        }

        // Check transaction amount
        double amount = transaction.getAmount();
        if (amount <= 0) {
            return new ValidationResult(false, "Transaction amount must be positive");
        }

        // Check sufficient funds
        if (sender.getBalance() < amount) {
            return new ValidationResult(false, "Insufficient balance");
        }

        // Check for zero-amount transactions (potential testing)
        if (amount < 1) {
            return new ValidationResult(false, "Transaction amount too small");
        }

        // Check for same account transfer
        if (transaction.getFromAccountId().equals(transaction.getToAccountId())) {
            return new ValidationResult(false, "Cannot transfer to same account");
        }

        return new ValidationResult(true, "Valid transaction");
    }

    /**
     * Validates if a transaction amount is within acceptable limits.
     *
     * Time Complexity: O(1)
     *
     * @param amount Transaction amount
     * @param minAmount Minimum allowed amount
     * @param maxAmount Maximum allowed amount
     * @return true if amount is within limits
     */
    public static boolean isValidAmount(double amount, double minAmount, double maxAmount) {
        return amount >= minAmount && amount <= maxAmount;
    }

    /**
     * Validates account status before processing.
     *
     * Time Complexity: O(1)
     *
     * @param account Account to validate
     * @return true if account is valid for transactions
     */
    public static boolean isValidAccount(Account account) {
        return account != null && account.isActive() && account.getBalance() >= 0;
    }

    /**
     * Result class for validation.
     */
    public static class ValidationResult {
        private final boolean valid;
        private final String message;

        public ValidationResult(boolean valid, String message) {
            this.valid = valid;
            this.message = message;
        }

        public boolean isValid() {
            return valid;
        }

        public String getMessage() {
            return message;
        }

        @Override
        public String toString() {
            return String.format("ValidationResult{valid=%s, message='%s'}", valid, message);
        }
    }
}
