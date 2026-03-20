package model;

/**
 * Constants and configuration values for the financial transaction system.
 *
 * @author Financial System
 * @version 1.0
 */
public class SystemConstants {
    // Risk scoring thresholds
    public static final double RISK_SCORE_LOW_THRESHOLD = 30.0;
    public static final double RISK_SCORE_MEDIUM_THRESHOLD = 60.0;
    public static final double RISK_SCORE_HIGH_THRESHOLD = 80.0;

    // Risk level descriptions
    public static final String RISK_LEVEL_LOW = "LOW";
    public static final String RISK_LEVEL_MEDIUM = "MEDIUM";
    public static final String RISK_LEVEL_HIGH = "HIGH";
    public static final String RISK_LEVEL_CRITICAL = "CRITICAL";

    // Transaction decision outcomes
    public static final String DECISION_ALLOW = "ALLOW";
    public static final String DECISION_FLAG = "FLAG";
    public static final String DECISION_BLOCK = "BLOCK";

    // Graph constants
    public static final double DEFAULT_EDGE_WEIGHT = 1.0;
    public static final double MAX_EDGE_WEIGHT = 100.0;

    // Bloom filter configuration
    public static final int BLOOM_FILTER_SIZE = 10000;
    public static final int BLOOM_FILTER_HASH_COUNT = 3;

    // Performance metrics
    public static final int TRANSACTION_HISTORY_SIZE = 100;
    public static final int SEGMENT_TREE_DEFAULT_SIZE = 1000;

    // Fraud patterns
    public static final double FRAUD_AMOUNT_THRESHOLD = 100000.0; // ₹1,00,000
    public static final int FRAUD_TXN_COUNT_THRESHOLD = 10;
    public static final int FRAUD_TIME_WINDOW_MINUTES = 5;
}
