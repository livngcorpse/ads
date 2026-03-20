package engine;

import graph.Graph;
import hashing.HashMapCustom;
import hashing.BloomFilter;
import trees.SegmentTree;
import trees.AnalyticsEngine;
import heap.MaxHeap;
import heap.RiskScoreCalculator;
import heap.RiskTransaction;
import disjointset.FraudNetworkDetector;
import model.Account;
import model.Transaction;
import model.TransactionStatus;
import model.IdGenerator;
import model.SystemConstants;

/**
 * TransactionEngine - Main business logic engine that orchestrates all modules.
 * Handles transaction processing, routing, risk analysis, and decision making.
 *
 * Module Dependencies:
 * - HashMapCustom: Account storage and lookup
 * - Graph: Transaction routing
 * - SegmentTree/AnalyticsEngine: Pattern analysis
 * - FraudNetworkDetector: Fraud detection
 *
 * Time Complexity per transaction:
 * - Full processing: O((V + E) log V + k * log n) where k is path length
 * - Space: O(V + E + n)
 *
 * @author Financial System
 * @version 1.0
 */
public class TransactionEngine {
    private final HashMapCustom<String, Account> accountStore;
    private final Graph routingGraph;
    private final AnalyticsEngine analyticsEngine;
    private final FraudNetworkDetector fraudDetector;
    private final BloomFilter fraudPatternFilter;

    // Transaction history for analytics
    private final int[] transactionHistory;
    private int historyIndex;

    // Logging
    private final utils.LoggingService loggingService;

    /**
     * Creates a new TransactionEngine with default configuration.
     */
    public TransactionEngine() {
        this(1000, 1000, 100);
    }

    /**
     * Creates a new TransactionEngine with custom configuration.
     *
     * @param initialAccounts Initial account capacity
     * @param initialTransactions Transaction history size
     * @param networkSize Fraud network capacity
     */
    public TransactionEngine(int initialAccounts, int initialTransactions, int networkSize) {
        this.accountStore = new HashMapCustom<>(initialAccounts);
        this.routingGraph = new Graph();
        this.analyticsEngine = new AnalyticsEngine(initialTransactions);
        this.fraudDetector = new FraudNetworkDetector();
        this.fraudPatternFilter = new BloomFilter(initialAccounts, 0.01);

        // Initialize transaction history array
        this.transactionHistory = new int[initialTransactions];
        this.historyIndex = 0;

        this.loggingService = new utils.LoggingService();
    }

    /**
     * Adds a new account to the system.
     *
     * Time Complexity: O(1) average
     * Space Complexity: O(1)
     *
     * @param name Account holder name
     * @param initialBalance Initial balance
     * @return Account ID of created account
     */
    public String addAccount(String name, double initialBalance) {
        String accountId = IdGenerator.generateAccountId();
        Account account = new Account(accountId, name, initialBalance);

        accountStore.put(accountId, account);
        routingGraph.addNode(accountId);
        fraudDetector.addAccount(accountId);

        loggingService.info("Added account: " + accountId + " (balance: " + initialBalance + ")");

        return accountId;
    }

    /**
     * Creates an account with a specific ID (useful for testing).
     *
     * Time Complexity: O(1) average
     *
     * @param accountId Account ID
     * @param name Account holder name
     * @param initialBalance Initial balance
     * @return true if account created successfully
     */
    public boolean addAccountWithId(String accountId, String name, double initialBalance) {
        Account account = new Account(accountId, name, initialBalance);

        accountStore.put(accountId, account);
        routingGraph.addNode(accountId);
        fraudDetector.addAccount(accountId);

        return true;
    }

    /**
     * Adds a transaction route with associated cost.
     *
     * Time Complexity: O(1)
     *
     * @param from Source account
     * @param to Destination account
     * @param cost Cost/time for the route
     */
    public void addRoute(String from, String to, double cost) {
        routingGraph.addEdge(from, to, cost);
        loggingService.info("Added route: " + from + " -> " + to + " (cost: " + cost + ")");
    }

    /**
     * Updates the balance of an account.
     *
     * Time Complexity: O(1)
     *
     * @param accountId Account ID
     * @param amount Amount to add (positive) or subtract (negative)
     * @return true if successful
     */
    public boolean updateBalance(String accountId, double amount) {
        Account account = accountStore.get(accountId);
        if (account == null) {
            loggingService.error("Account not found: " + accountId);
            return false;
        }

        double newBalance = account.getBalance() + amount;
        if (newBalance < 0) {
            loggingService.warning("Insufficient balance for update: " + accountId);
            return false;
        }

        account.updateBalance(newBalance);

        if (amount >= 0) {
            account.deposit(amount);
        } else {
            account.withdraw(Math.abs(amount));
        }

        loggingService.info("Updated balance for " + accountId + ": " + amount);
        return true;
    }

    /**
     * Performs a transaction with full validation and risk analysis.
     *
     * Steps:
     * 1. Validate sender and receiver exist
     * 2. Calculate risk score
     * 3. Find optimal route
     * 4. Analyze recent patterns
     * 5. Make decision (ALLOW/FLAG/BLOCK)
     * 6. Execute or reject transaction
     *
     * Time Complexity: O((V + E) log V) for Dijkstra's algorithm
     *
     * @param fromAccountId Source account ID
     * @param toAccountId Destination account ID
     * @param amount Transaction amount
     * @param description Optional description
     * @return Transaction result with decision
     */
    public TransactionResult performTransaction(String fromAccountId, String toAccountId, double amount,
                                                 String description) {
        long startTime = System.currentTimeMillis();

        // Step 1: Validate accounts exist
        Account sender = accountStore.get(fromAccountId);
        Account receiver = accountStore.get(toAccountId);

        if (sender == null) {
            return TransactionResult.failure(fromAccountId, toAccountId, amount,
                    "Sender account not found: " + fromAccountId);
        }

        if (receiver == null) {
            return TransactionResult.failure(fromAccountId, toAccountId, amount,
                    "Receiver account not found: " + toAccountId);
        }

        // Step 2: Create transaction
        Transaction transaction = new Transaction(
                IdGenerator.generateTransactionId(),
                fromAccountId,
                toAccountId,
                amount
        );
        transaction.setDescription(description != null ? description : "Transfer");

        // Step 3: Find optimal route
        java.util.List<String> path = routingGraph.getShortestPath(fromAccountId, toAccountId);
        double routeCost = path.isEmpty() ? 0 : calculateRouteCost(path);
        String pathString = path.isEmpty() ? "Direct" : String.join(" -> ", path);
        transaction.setRoutingPath(pathString);

        // Step 4: Analyze recent patterns
        long recentVolume = analyticsEngine.getTotalVolume(100);
        int recentMax = analyticsEngine.getMaxTransaction(100);

        // Step 5: Calculate risk score
        double balanceRatio = sender.getBalance() > 0 ? amount / sender.getBalance() : 1.0;
        int transactionFrequency = sender.getTransactionCount();
        boolean suspiciousPattern = fraudDetector.isConnected(fromAccountId, toAccountId);

        double riskScore = RiskScoreCalculator.calculateRiskScore(
                transaction,
                balanceRatio,
                transactionFrequency,
                path.size(),
                suspiciousPattern
        );

        transaction.setRiskScore(riskScore);

        // Step 6: Update analytics
        analyticsEngine.recordTransaction((int) amount);

        // Step 7: Make decision
        TransactionStatus status = RiskScoreCalculator.getDecision(riskScore);

        // Step 8: Execute or reject
        TransactionResult result;
        if (status == TransactionStatus.ALLOWED) {
            // Execute transaction
            sender.withdraw(amount);
            receiver.deposit(amount);

            transaction.setStatus(TransactionStatus.ALLOWED);
            transaction.setRiskFactors("");

            loggingService.info("Transaction ALLOWED: " + transaction.getTransactionId() +
                    " | Amount: " + amount + " | Risk: " + riskScore);

            result = TransactionResult.success(transaction, path, routeCost);
        } else {
            // Flag or block
            transaction.setStatus(status);
            transaction.setRiskFactors(getRiskFactors(riskScore));

            if (status == TransactionStatus.FLAGGED) {
                fraudDetector.addPattern(fromAccountId, "High risk transaction");
                fraudDetector.flagAccount(fromAccountId);
                loggingService.warning("Transaction FLAGGED: " + transaction.getTransactionId() +
                        " | Amount: " + amount + " | Risk: " + riskScore);
            } else {
                loggingService.error("Transaction BLOCKED: " + transaction.getTransactionId() +
                        " | Amount: " + amount + " | Risk: " + riskScore);
            }

            result = TransactionResult.failed(transaction, path, routeCost);
        }

        long processingTime = System.currentTimeMillis() - startTime;
        result.setProcessingTime(processingTime);

        return result;
    }

    /**
     * Calculates the total cost of a path through the graph.
     */
    private double calculateRouteCost(java.util.List<String> path) {
        double totalCost = 0;
        for (int i = 0; i < path.size() - 1; i++) {
            double cost = routingGraph.getEdgeWeight(path.get(i), path.get(i + 1));
            if (cost >= 0) {
                totalCost += cost;
            }
        }
        return totalCost;
    }

    /**
     * Gets detailed risk factors for a transaction.
     */
    private String getRiskFactors(double riskScore) {
        java.util.List<String> factors = new java.util.ArrayList<>();

        if (riskScore > 30) factors.add("Amount high relative to balance");
        if (riskScore > 40) factors.add("Unusual transaction pattern");
        if (riskScore > 50) factors.add("Complex routing path");
        if (riskScore > 60) factors.add("Connected to suspicious network");
        if (riskScore > 70) factors.add("Multiple high-risk indicators");
        if (riskScore > 80) factors.add("Potential fraud pattern");

        return String.join("; ", factors);
    }

    /**
     * Computes the shortest path between two accounts.
     *
     * Time Complexity: O((V + E) log V)
     *
     * @param fromAccountId Source account
     * @param toAccountId Destination account
     * @return PathResult containing the path and cost
     */
    public graph.PathResult computeShortestPath(String fromAccountId, String toAccountId) {
        java.util.List<String> path = routingGraph.getShortestPath(fromAccountId, toAccountId);

        if (path.isEmpty()) {
            return graph.PathResult.notFound();
        }

        double totalCost = calculateRouteCost(path);
        return new graph.PathResult(true, totalCost, path, routingGraph.dijkstra(fromAccountId));
    }

    /**
     * Detects suspicious behavior patterns in the system.
     *
     * Returns a list of suspicious patterns found.
     *
     * Time Complexity: O(V + E) for graph analysis
     *
     * @return List of suspicious activity descriptions
     */
    public java.util.List<String> detectSuspiciousBehavior() {
        java.util.List<String> suspiciousActivities = new java.util.ArrayList<>();

        // Check for negative cycles (potential fraud)
        java.util.List<java.util.List<String>> negativeCycles = routingGraph.detectNegativeCycles();
        if (!negativeCycles.isEmpty()) {
            for (java.util.List<String> cycle : negativeCycles) {
                suspiciousActivities.add("Negative cycle detected: " + String.join(" -> ", cycle) + " -> " + cycle.get(0));
            }
        }

        // Check for high-volume accounts
        for (String accountId : accountStore.keySet()) {
            Account account = accountStore.get(accountId);
            if (account.getTransactionCount() > SystemConstants.FRAUD_TXN_COUNT_THRESHOLD) {
                suspiciousActivities.add("High transaction volume: " + accountId +
                        " (" + account.getTransactionCount() + " transactions)");
            }
        }

        // Check for suspicious patterns in fraud detector
        java.util.List<disjointset.FraudNetworkDetector> networks = java.util.Arrays.asList(fraudDetector);
        if (networks != null && networks.size() > 0) {
            java.util.List<java.util.Set<String>> allNetworks = fraudDetector.getAllNetworks();
            for (java.util.Set<String> network : allNetworks) {
                if (network.size() > 5) { // Large network threshold
                    suspiciousActivities.add("Large connected network detected: " + network.size() + " accounts");
                }
            }
        }

        loggingService.info("Suspicious behavior check completed. Found " + suspiciousActivities.size() + " issues.");
        return suspiciousActivities;
    }

    /**
     * Gets analytics data for recent transactions.
     *
     * Time Complexity: O(1)
     *
     * @param count Number of recent transactions to analyze
     * @return Analytics data
     */
    public AnalyticsData getAnalytics(int count) {
        int validCount = Math.min(count, analyticsEngine.getSize());
        long totalVolume = analyticsEngine.getTotalVolume(validCount);
        int maxTransaction = analyticsEngine.getMaxTransaction(validCount);
        double average = analyticsEngine.getAverageTransaction(validCount);

        return new AnalyticsData(validCount, totalVolume, maxTransaction, average);
    }

    /**
     * Gets the current transaction history.
     *
     * Time Complexity: O(n)
     *
     * @param count Number of transactions to retrieve
     * @return List of recent transaction amounts
     */
    public java.util.List<Integer> getRecentTransactionHistory(int count) {
        return analyticsEngine.getRecentTransactions(count);
    }

    /**
     * Checks if an account is flagged as suspicious.
     *
     * Time Complexity: O(1)
     *
     * @param accountId Account ID
     * @return true if account is flagged
     */
    public boolean isAccountFlagged(String accountId) {
        return fraudDetector.mightBeSuspicious(accountId) ||
               fraudDetector.getPatterns(accountId).size() > 0;
    }

    /**
     * Gets flagged accounts.
     *
     * Time Complexity: O(n)
     *
     * @return List of flagged account IDs
     */
    public java.util.List<String> getFlaggedAccounts() {
        java.util.List<String> flagged = new java.util.ArrayList<>();

        for (String accountId : accountStore.keySet()) {
            if (isAccountFlagged(accountId)) {
                flagged.add(accountId);
            }
        }

        return flagged;
    }

    /**
     * Returns the total number of accounts.
     *
     * Time Complexity: O(1)
     */
    public int getAccountCount() {
        return accountStore.size();
    }

    /**
     * Returns the total number of routes.
     *
     * Time Complexity: O(1)
     */
    public int getRouteCount() {
        return routingGraph.getEdgeCount();
    }

    /**
     * Returns the graph object for direct manipulation.
     */
    public Graph getGraph() {
        return routingGraph;
    }

    /**
     * Returns the analytics engine for direct access.
     */
    public AnalyticsEngine getAnalyticsEngine() {
        return analyticsEngine;
    }

    /**
     * Returns the fraud detector for direct access.
     */
    public FraudNetworkDetector getFraudDetector() {
        return fraudDetector;
    }

    /**
     * Returns the account store for direct access.
     */
    public HashMapCustom<String, Account> getAccountStore() {
        return accountStore;
    }

    /**
     * Returns the logging service.
     */
    public utils.LoggingService getLoggingService() {
        return loggingService;
    }

    /**
     * Clears all data from the engine.
     */
    public void clear() {
        accountStore.clear();
        routingGraph.clear();
        analyticsEngine.reset();
        fraudDetector.clear();
        loggingService.clear();
    }

    // ==================== Result Classes ====================

    /**
     * Result of a transaction processing operation.
     */
    public static class TransactionResult {
        private final boolean success;
        private final String transactionId;
        private final String fromAccountId;
        private final String toAccountId;
        private final double amount;
        private final double riskScore;
        private final String decision;
        private final java.util.List<String> route;
        private final double routeCost;
        private final String errorMessage;
        private long processingTime;

        private TransactionResult(boolean success, String transactionId,
                                  String fromAccountId, String toAccountId, double amount,
                                  double riskScore, String decision, java.util.List<String> route,
                                  double routeCost, String errorMessage) {
            this.success = success;
            this.transactionId = transactionId;
            this.fromAccountId = fromAccountId;
            this.toAccountId = toAccountId;
            this.amount = amount;
            this.riskScore = riskScore;
            this.decision = decision;
            this.route = route != null ? new java.util.ArrayList<>(route) : new java.util.ArrayList<>();
            this.routeCost = routeCost;
            this.errorMessage = errorMessage;
        }

        public static TransactionResult success(Transaction transaction,
                                                java.util.List<String> route, double routeCost) {
            return new TransactionResult(true, transaction.getTransactionId(),
                    transaction.getFromAccountId(), transaction.getToAccountId(),
                    transaction.getAmount(), transaction.getRiskScore(),
                    transaction.getStatus() == TransactionStatus.ALLOWED ? "ALLOWED" :
                    transaction.getStatus() == TransactionStatus.FLAGGED ? "FLAGGED" : "BLOCKED",
                    route, routeCost, null);
        }

        public static TransactionResult failure(String fromAccountId, String toAccountId, double amount,
                                                 String errorMessage) {
            return new TransactionResult(false, IdGenerator.generateTransactionId(),
                    fromAccountId, toAccountId, amount, 0.0, "REJECTED",
                    new java.util.ArrayList<>(), 0, errorMessage);
        }

        public static TransactionResult failed(Transaction transaction,
                                                java.util.List<String> route, double routeCost) {
            return new TransactionResult(false, transaction.getTransactionId(),
                    transaction.getFromAccountId(), transaction.getToAccountId(),
                    transaction.getAmount(), transaction.getRiskScore(),
                    transaction.getStatus() == TransactionStatus.FLAGGED ? "FLAGGED" : "BLOCKED",
                    route, routeCost, transaction.getRiskFactors());
        }

        public boolean isSuccess() {
            return success;
        }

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

        public double getRiskScore() {
            return riskScore;
        }

        public String getDecision() {
            return decision;
        }

        public java.util.List<String> getRoute() {
            return route;
        }

        public double getRouteCost() {
            return routeCost;
        }

        public String getErrorMessage() {
            return errorMessage;
        }

        public long getProcessingTime() {
            return processingTime;
        }

        public void setProcessingTime(long processingTime) {
            this.processingTime = processingTime;
        }

        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder();
            sb.append("TransactionResult{success=").append(success);
            sb.append(", txnId='").append(transactionId).append("'");
            sb.append(", from='").append(fromAccountId).append("'");
            sb.append(", to='").append(toAccountId).append("'");
            sb.append(", amount=").append(amount);
            sb.append(", riskScore=").append(riskScore);
            sb.append(", decision='").append(decision).append("'");
            sb.append(", route=").append(route);
            sb.append(", routeCost=").append(routeCost);
            sb.append(", processingTime=").append(processingTime).append("ms");
            if (errorMessage != null) {
                sb.append(", error='").append(errorMessage).append("'");
            }
            sb.append("}");
            return sb.toString();
        }
    }

    /**
     * Analytics data class.
     */
    public static class AnalyticsData {
        private final int transactionCount;
        private final long totalVolume;
        private final int maxTransaction;
        private final double averageAmount;

        public AnalyticsData(int transactionCount, long totalVolume, int maxTransaction, double averageAmount) {
            this.transactionCount = transactionCount;
            this.totalVolume = totalVolume;
            this.maxTransaction = maxTransaction;
            this.averageAmount = averageAmount;
        }

        public int getTransactionCount() {
            return transactionCount;
        }

        public long getTotalVolume() {
            return totalVolume;
        }

        public int getMaxTransaction() {
            return maxTransaction;
        }

        public double getAverageAmount() {
            return averageAmount;
        }

        @Override
        public String toString() {
            return String.format("AnalyticsData{count=%d, volume=%d, max=%d, avg=%.2f}",
                    transactionCount, totalVolume, maxTransaction, averageAmount);
        }
    }
}
