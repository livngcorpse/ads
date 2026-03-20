package hashing;

import model.Account;

/**
 * FraudRepository combines HashMap and Bloom Filter for efficient
 * account storage and fast fraud pre-checking.
 *
 * Time Complexity:
 * - Store Account: O(1) average
 * - Get Account: O(1) average
 * - Check Fraud Pattern: O(k) where k is number of hash functions
 * - Space: O(n + m) where n is accounts, m is Bloom filter size
 *
 * @author Financial System
 * @version 1.0
 */
public class FraudRepository {
    private final HashMapCustom<String, Account> accountStore;
    private final BloomFilter fraudPatternFilter;
    private final BloomFilter suspiciousAccountFilter;

    /**
     * Creates a new FraudRepository with default settings.
     */
    public FraudRepository() {
        this(1000, 1000, 0.01);
    }

    /**
     * Creates a new FraudRepository with custom capacity.
     */
    public FraudRepository(int expectedAccounts, int expectedPatterns, double falsePositiveRate) {
        this.accountStore = new HashMapCustom<>(expectedAccounts);
        this.fraudPatternFilter = new BloomFilter(expectedPatterns, falsePositiveRate);
        this.suspiciousAccountFilter = new BloomFilter(expectedAccounts, falsePositiveRate);
    }

    /**
     * Stores an account in the repository.
     *
     * Time Complexity: O(1) average
     * Space Complexity: O(1)
     *
     * @param account Account to store
     */
    public void storeAccount(Account account) {
        if (account != null) {
            accountStore.put(account.getAccountId(), account);
        }
    }

    /**
     * Retrieves an account by ID.
     *
     * Time Complexity: O(1) average
     * Space Complexity: O(1)
     *
     * @param accountId Account ID to look up
     * @return Account if found, null otherwise
     */
    public Account getAccount(String accountId) {
        return accountStore.get(accountId);
    }

    /**
     * Checks if an account might be flagged as suspicious.
     *
     * Time Complexity: O(k) where k is number of hash functions
     * Space Complexity: O(1)
     *
     * @param accountId Account ID to check
     * @return true if account might be flagged, false if definitely not
     */
    public boolean mightBeSuspicious(String accountId) {
        return suspiciousAccountFilter.mightContain(accountId);
    }

    /**
     * Marks an account as suspicious.
     *
     * Time Complexity: O(k) where k is number of hash functions
     * Space Complexity: O(1)
     *
     * @param accountId Account ID to flag
     */
    public void flagAccount(String accountId) {
        suspiciousAccountFilter.insert(accountId);
    }

    /**
     * Checks if a transaction pattern might be fraudulent.
     *
     * Time Complexity: O(k) where k is number of hash functions
     * Space Complexity: O(1)
     *
     * @param pattern Transaction pattern description
     * @return true if pattern might be fraudulent
     */
    public boolean mightBeFraudPattern(String pattern) {
        return fraudPatternFilter.mightContain(pattern);
    }

    /**
     * Marks a transaction pattern as fraudulent.
     *
     * Time Complexity: O(k) where k is number of hash functions
     * Space Complexity: O(1)
     *
     * @param pattern Fraud pattern description
     */
    public void addFraudPattern(String pattern) {
        fraudPatternFilter.insert(pattern);
    }

    /**
     * Returns the number of stored accounts.
     *
     * Time Complexity: O(1)
     *
     * @return Number of accounts
     */
    public int getAccountCount() {
        return accountStore.size();
    }

    /**
     * Returns true if the repository is empty.
     *
     * Time Complexity: O(1)
     *
     * @return true if empty
     */
    public boolean isEmpty() {
        return accountStore.isEmpty();
    }

    /**
     * Clears all data from the repository.
     *
     * Time Complexity: O(1)
     * Space Complexity: O(1)
     */
    public void clear() {
        accountStore.clear();
        fraudPatternFilter.clear();
        suspiciousAccountFilter.clear();
    }

    /**
     * Returns a string representation of the repository.
     *
     * Time Complexity: O(1)
     */
    @Override
    public String toString() {
        return String.format("FraudRepository{accounts=%d, fraudPatterns=%d, suspiciousAccounts=%d}",
                accountStore.size(),
                fraudPatternFilter.getBitCount(),
                suspiciousAccountFilter.getBitCount());
    }
}
