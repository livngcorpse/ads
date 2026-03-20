package engine;

import model.Account;
import model.Transaction;
import model.TransactionStatus;

/**
 * TransactionProcessor handles the actual execution of transactions.
 * Decoupled from the main engine for testing purposes.
 *
 * @author Financial System
 * @version 1.0
 */
public class TransactionProcessor {

    /**
     * Processes a transaction between two accounts.
     *
     * Time Complexity: O(1)
     *
     * @param engine Transaction engine
     * @param transaction Transaction to process
     * @return true if processed successfully
     */
    public static boolean process(TransactionEngine engine, Transaction transaction) {
        String fromId = transaction.getFromAccountId();
        String toId = transaction.getToAccountId();
        double amount = transaction.getAmount();

        Account from = engine.getAccountStore().get(fromId);
        Account to = engine.getAccountStore().get(toId);

        if (from == null || to == null) {
            transaction.setStatus(TransactionStatus.BLOCKED);
            return false;
        }

        if (from.getBalance() < amount) {
            transaction.setStatus(TransactionStatus.BLOCKED);
            return false;
        }

        // Execute the transfer
        from.withdraw(amount);
        to.deposit(amount);
        transaction.setStatus(TransactionStatus.PROCESSING);

        // Record in analytics
        engine.getAnalyticsEngine().recordTransaction((int) amount);

        transaction.setStatus(TransactionStatus.ALLOWED);
        return true;
    }

    /**
     * Reverses a transaction.
     *
     * Time Complexity: O(1)
     *
     * @param engine Transaction engine
     * @param transaction Transaction to reverse
     * @return true if reversed successfully
     */
    public static boolean reverse(TransactionEngine engine, Transaction transaction) {
        if (transaction.getStatus() != TransactionStatus.ALLOWED) {
            return false;
        }

        String fromId = transaction.getFromAccountId();
        String toId = transaction.getToAccountId();
        double amount = transaction.getAmount();

        Account from = engine.getAccountStore().get(fromId);
        Account to = engine.getAccountStore().get(toId);

        if (from == null || to == null) {
            return false;
        }

        // Reverse the transfer
        to.withdraw(amount);
        from.deposit(amount);
        transaction.setStatus(TransactionStatus.PROCESSING);

        // Update analytics
        engine.getAnalyticsEngine().recordTransaction(-(int) amount);

        transaction.setStatus(TransactionStatus.BLOCKED);
        return true;
    }

    /**
     * Flags a transaction for review.
     *
     * Time Complexity: O(1)
     *
     * @param transaction Transaction to flag
     */
    public static void flagTransaction(Transaction transaction) {
        transaction.setStatus(TransactionStatus.FLAGGED);
    }

    /**
     * Blocks a transaction.
     *
     * Time Complexity: O(1)
     *
     * @param transaction Transaction to block
     */
    public static void blockTransaction(Transaction transaction) {
        transaction.setStatus(TransactionStatus.BLOCKED);
    }
}
