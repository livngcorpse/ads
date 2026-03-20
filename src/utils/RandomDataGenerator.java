package utils;

/**
 * Utility class for generating random financial data.
 *
 * @author Financial System
 * @version 1.0
 */
public class RandomDataGenerator {
    private static final java.util.Random random = new java.util.Random();
    private static final String ACCOUNT_PREFIXES = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String ACCOUNT_SUFFIXES = "0123456789";

    /**
     * Generates a random account ID.
     *
     * Time Complexity: O(1)
     *
     * @param length Length of the random part
     * @return Random account ID
     */
    public static String generateAccountId(int length) {
        StringBuilder sb = new StringBuilder();
        sb.append("ACC-");

        for (int i = 0; i < length; i++) {
            if (i < 2) {
                sb.append(ACCOUNT_PREFIXES.charAt(random.nextInt(ACCOUNT_PREFIXES.length())));
            } else {
                sb.append(ACCOUNT_SUFFIXES.charAt(random.nextInt(ACCOUNT_SUFFIXES.length())));
            }
        }

        return sb.toString();
    }

    /**
     * Generates a random transaction amount.
     *
     * Time Complexity: O(1)
     *
     * @param min Minimum amount
     * @param max Maximum amount
     * @return Random amount
     */
    public static double generateAmount(double min, double max) {
        return min + (max - min) * random.nextDouble();
    }

    /**
     * Generates a random transaction amount in a typical range.
     *
     * Time Complexity: O(1)
     *
     * @return Random amount (100 - 100000)
     */
    public static double generateAmount() {
        return generateAmount(100, 100000);
    }

    /**
     * Generates a random integer amount.
     *
     * Time Complexity: O(1)
     *
     * @param min Minimum amount
     * @param max Maximum amount
     * @return Random integer amount
     */
    public static int generateIntAmount(int min, int max) {
        return min + random.nextInt(max - min + 1);
    }

    /**
     * Generates a random integer amount in typical range.
     *
     * Time Complexity: O(1)
     *
     * @return Random integer amount
     */
    public static int generateIntAmount() {
        return generateIntAmount(100, 50000);
    }

    /**
     * Generates a random account name.
     *
     * Time Complexity: O(1)
     *
     * @return Random account name
     */
    public static String generateAccountName() {
        String[] firstNames = {"John", "Jane", "Michael", "Sarah", "David", "Emma", "Robert", "Lisa",
                "William", "Jennifer", "James", "Mary", "Thomas", "Patricia", "Charles"};
        String[] lastNames = {"Smith", "Johnson", "Williams", "Brown", "Jones", "Garcia", "Miller",
                "Davis", "Rodriguez", "Martinez", "Hernandez", "Lopez", "Gonzalez", "Wilson"};

        String firstName = firstNames[random.nextInt(firstNames.length)];
        String lastName = lastNames[random.nextInt(lastNames.length)];

        return firstName + " " + lastName;
    }

    /**
     * Generates a random description for a transaction.
     *
     * Time Complexity: O(1)
     *
     * @return Random description
     */
    public static String generateDescription() {
        String[] descriptions = {
            "Online purchase", "Bank transfer", "Bill payment", "Salary deposit",
            "Merchant payment", "ATM withdrawal", "Mobile recharge", "Insurance premium",
            "Investment deposit", "Loan repayment", "Utility bill", "Subscription",
            "Gift transfer", "Business payment", "Professional fee"
        };
        return descriptions[random.nextInt(descriptions.length)];
    }

    /**
     * Generates a random transaction path.
     *
     * Time Complexity: O(n) where n is path length
     *
     * @param numHops Number of hops in path
     * @param accounts Available accounts
     * @return Random path as list of account IDs
     */
    public static java.util.List<String> generatePath(int numHops, java.util.List<String> accounts) {
        if (accounts.isEmpty()) {
            return new java.util.ArrayList<>();
        }

        java.util.List<String> path = new java.util.ArrayList<>();
        String current = accounts.get(random.nextInt(accounts.size()));

        path.add(current);

        for (int i = 0; i < numHops; i++) {
            String next = accounts.get(random.nextInt(accounts.size()));
            if (!next.equals(current)) {
                path.add(next);
                current = next;
            }
        }

        return path;
    }

    /**
     * Generates a random fraud pattern.
     *
     * Time Complexity: O(1)
     *
     * @return Random fraud pattern
     */
    public static String generateFraudPattern() {
        String[] patterns = {
            "Multiple small transactions", "Round amount transfers", "Frequent transfers",
            "Cross-border transactions", "High value transfers", "Circular payments",
            "Unusual time patterns", "Multiple accounts same IP"
        };
        return patterns[random.nextInt(patterns.length)];
    }

    /**
     * Generates a random risk factor.
     *
     * Time Complexity: O(1)
     *
     * @return Random risk factor
     */
    public static String generateRiskFactor() {
        String[] factors = {
            "Amount exceeds threshold", "Unusual recipient", "High frequency",
            "Suspicious pattern match", "Negative cycle detected", "Path complexity high",
            "Account age low", "History anomaly"
        };
        return factors[random.nextInt(factors.length)];
    }

    /**
     * Resets the random number generator seed (useful for testing).
     */
    public static void resetSeed() {
        random.setSeed(System.nanoTime());
    }

    /**
     * Sets a fixed seed for reproducible results.
     *
     * @param seed Random seed
     */
    public static void setSeed(long seed) {
        random.setSeed(seed);
    }
}
