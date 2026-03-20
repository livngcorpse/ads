package model;

import java.util.Objects;

/**
 * Account model representing a financial account in the system.
 * Each account has a unique identifier, name, and balance.
 *
 * @author Financial System
 * @version 1.0
 */
public class Account {
    private final String accountId;
    private String accountName;
    private double balance;
    private boolean isActive;
    private int transactionCount;
    private double totalInFlow;
    private double totalOutFlow;

    /**
     * Creates a new account with the specified ID, name, and initial balance.
     *
     * Time Complexity: O(1)
     * Space Complexity: O(1)
     *
     * @param accountId Unique identifier for the account
     * @param accountName Name of the account holder
     * @param initialBalance Initial balance for the account
     */
    public Account(String accountId, String accountName, double initialBalance) {
        this.accountId = accountId;
        this.accountName = accountName;
        this.balance = initialBalance >= 0 ? initialBalance : 0;
        this.isActive = true;
        this.transactionCount = 0;
        this.totalInFlow = 0;
        this.totalOutFlow = 0;
    }

    // Getters
    public String getAccountId() {
        return accountId;
    }

    public String getAccountName() {
        return accountName;
    }

    public double getBalance() {
        return balance;
    }

    public boolean isActive() {
        return isActive;
    }

    public int getTransactionCount() {
        return transactionCount;
    }

    public double getTotalInFlow() {
        return totalInFlow;
    }

    public double getTotalOutFlow() {
        return totalOutFlow;
    }

    // Setters
    public void setAccountName(String accountName) {
        this.accountName = accountName;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    /**
     * Deposit amount into the account.
     *
     * Time Complexity: O(1)
     * Space Complexity: O(1)
     *
     * @param amount Amount to deposit
     * @return true if deposit successful, false otherwise
     */
    public boolean deposit(double amount) {
        if (amount <= 0 || !isActive) {
            return false;
        }
        this.balance += amount;
        this.totalInFlow += amount;
        this.transactionCount++;
        return true;
    }

    /**
     * Withdraw amount from the account.
     *
     * Time Complexity: O(1)
     * Space Complexity: O(1)
     *
     * @param amount Amount to withdraw
     * @return true if withdrawal successful, false otherwise (insufficient funds)
     */
    public boolean withdraw(double amount) {
        if (amount <= 0 || !isActive || balance < amount) {
            return false;
        }
        this.balance -= amount;
        this.totalOutFlow += amount;
        this.transactionCount++;
        return true;
    }

    /**
     * Update account balance directly (used for transfers).
     *
     * Time Complexity: O(1)
     * Space Complexity: O(1)
     *
     * @param newBalance New balance value
     * @return true if update successful
     */
    public boolean updateBalance(double newBalance) {
        if (newBalance < 0 || !isActive) {
            return false;
        }
        this.balance = newBalance;
        this.transactionCount++;
        return true;
    }

    /**
     * Deactivate the account.
     *
     * Time Complexity: O(1)
     * Space Complexity: O(1)
     */
    public void deactivate() {
        this.isActive = false;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Account account = (Account) o;
        return accountId != null ? accountId.equals(account.accountId) : account.accountId == null;
    }

    @Override
    public int hashCode() {
        return accountId != null ? accountId.hashCode() : 0;
    }

    @Override
    public String toString() {
        return String.format("Account{id='%s', name='%s', balance=%.2f, active=%s, txns=%d}",
                accountId, accountName, balance, isActive, transactionCount);
    }
}
