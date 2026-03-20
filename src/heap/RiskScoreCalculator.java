package heap;

import model.Transaction;
import model.TransactionStatus;

/**
 * RiskScoreCalculator class that calculates risk scores for transactions.
 * Implements various risk factors and heuristics.
 *
 * @author Financial System
 * @version 1.0
 */
public class RiskScoreCalculator {
    private static final double MAX_RISK_SCORE = 100.0;

    /**
     * Calculates risk score for a transaction based on multiple factors.
     *
     * Factors considered:
     * - Amount relative to account balance
     * - Frequency of transactions
     * - Path complexity (number of hops)
     * - Historical patterns
     *
     * Time Complexity: O(1)
     * Space Complexity: O(1)
     *
     * @param transaction Transaction to score
     * @param amountRelativeBalance Amount as percentage of sender balance (0-1)
     * @param transactionFrequency Number of recent transactions
     * @param pathLength Number of hops in routing path
     * @param suspiciousPattern true if pattern matches known fraud
     * @return Risk score from 0 to 100
     */
    public static double calculateRiskScore(
            Transaction transaction,
            double amountRelativeBalance,
            int transactionFrequency,
            int pathLength,
            boolean suspiciousPattern) {

        double score = 0.0;

        // Factor 1: Amount relative to balance (max 30 points)
        // Higher percentage = higher risk
        score += Math.min(amountRelativeBalance * 30, 30.0);

        // Factor 2: Transaction frequency (max 20 points)
        // More frequent transactions = higher risk
        score += Math.min(transactionFrequency * 2, 20.0);

        // Factor 3: Path complexity (max 20 points)
        // Longer paths may indicate obfuscation
        score += Math.min(pathLength * 5, 20.0);

        // Factor 4: Suspicious pattern match (all or nothing - max 30 points)
        if (suspiciousPattern) {
            score += 30.0;
        }

        // Factor 5: Amount threshold (max 10 points)
        // Very large transactions are suspicious
        double amount = transaction.getAmount();
        if (amount > 100000) { // ₹1,00,000
            score += 10.0;
        } else if (amount > 50000) {
            score += 5.0;
        }

        return Math.min(score, MAX_RISK_SCORE);
    }

    /**
     * Calculates simplified risk score based on amount and frequency only.
     *
     * Time Complexity: O(1)
     *
     * @param amount Transaction amount
     * @param frequency Recent transaction frequency
     * @return Risk score
     */
    public static double calculateRiskScore(double amount, int frequency) {
        double score = 0.0;

        // Amount factor
        if (amount > 100000) {
            score += 40.0;
        } else if (amount > 50000) {
            score += 25.0;
        } else if (amount > 10000) {
            score += 10.0;
        }

        // Frequency factor
        score += Math.min(frequency * 2, 20.0);

        return Math.min(score, MAX_RISK_SCORE);
    }

    /**
     * Determines risk level based on score.
     *
     * Time Complexity: O(1)
     *
     * @param riskScore Risk score
     * @return Risk level string
     */
    public static String getRiskLevel(double riskScore) {
        if (riskScore < 30) {
            return "LOW";
        } else if (riskScore < 60) {
            return "MEDIUM";
        } else if (riskScore < 80) {
            return "HIGH";
        } else {
            return "CRITICAL";
        }
    }

    /**
     * Determines transaction decision based on risk score.
     *
     * Time Complexity: O(1)
     *
     * @param riskScore Risk score
     * @return Transaction decision
     */
    public static TransactionStatus getDecision(double riskScore) {
        if (riskScore < 30) {
            return TransactionStatus.ALLOWED;
        } else if (riskScore < 60) {
            return TransactionStatus.FLAGGED;
        } else {
            return TransactionStatus.BLOCKED;
        }
    }

    /**
     * Calculates risk score for an account based on its transaction history.
     *
     * Time Complexity: O(n) where n is transaction count
     *
     * @param transactionCount Number of transactions
     * @param totalVolume Total transaction volume
     * @param avgAmount Average transaction amount
     * @return Account risk score
     */
    public static double calculateAccountRiskScore(
            int transactionCount,
            double totalVolume,
            double avgAmount) {

        double score = 0.0;

        // High transaction count
        score += Math.min(transactionCount * 0.5, 20.0);

        // High total volume
        score += Math.min(totalVolume / 1000000, 30.0);

        // Variable transaction amounts (potential structuring)
        if (avgAmount > 0 && avgAmount < 1000) {
            score += 20.0; // Small transactions could be structuring
        }

        return Math.min(score, MAX_RISK_SCORE);
    }

    /**
     * Calculates a cumulative risk score for multiple transactions.
     *
     * Time Complexity: O(n)
     *
     * @param riskScores Array of individual risk scores
     * @return Cumulative risk score
     */
    public static double calculateCumulativeRiskScore(double[] riskScores) {
        if (riskScores == null || riskScores.length == 0) {
            return 0.0;
        }

        // Use weighted average with emphasis on highest scores
        double sum = 0.0;
        double max = 0.0;

        for (double score : riskScores) {
            sum += score;
            if (score > max) {
                max = score;
            }
        }

        // Emphasize the maximum score
        return Math.min((sum / riskScores.length) * 0.5 + max * 0.5, MAX_RISK_SCORE);
    }

    /**
     * Normalizes a risk score to a 0-1 range.
     *
     * Time Complexity: O(1)
     *
     * @param riskScore Raw risk score (0-100)
     * @return Normalized score (0-1)
     */
    public static double normalizeRiskScore(double riskScore) {
        return Math.min(Math.max(riskScore / MAX_RISK_SCORE, 0.0), 1.0);
    }

    /**
     * Checks if a risk score exceeds a threshold.
     *
     * Time Complexity: O(1)
     *
     * @param riskScore Risk score
     * @param threshold Threshold to check against
     * @return true if score exceeds threshold
     */
    public static boolean exceedsThreshold(double riskScore, double threshold) {
        return riskScore > threshold;
    }
}
