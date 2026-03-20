package model;

/**
 * Utility class for generating unique identifiers for accounts and transactions.
 *
 * @author Financial System
 * @version 1.0
 */
public class IdGenerator {
    private static long accountCounter = 1000;
    private static long transactionCounter = 1000000;
    private static final String ACCOUNT_PREFIX = "ACC";
    private static final String TRANSACTION_PREFIX = "TXN";

    /**
     * Generates a unique account ID.
     *
     * Time Complexity: O(1)
     * Space Complexity: O(1)
     *
     * @return Unique account ID in format ACC-XXXX
     */
    public static String generateAccountId() {
        return ACCOUNT_PREFIX + "-" + accountCounter++;
    }

    /**
     * Generates a unique transaction ID.
     *
     * Time Complexity: O(1)
     * Space Complexity: O(1)
     *
     * @return Unique transaction ID in format TXN-XXXXXX
     */
    public static String generateTransactionId() {
        return TRANSACTION_PREFIX + "-" + transactionCounter++;
    }

    /**
     * Resets the counters (useful for testing).
     */
    public static void resetCounters() {
        accountCounter = 1000;
        transactionCounter = 1000000;
    }
}
