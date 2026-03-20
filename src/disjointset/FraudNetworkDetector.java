package disjointset;

import java.util.*;

/**
 * FraudNetworkDetector uses Union-Find to detect connected fraud networks.
 * Identifies groups of accounts that may be involved in coordinated fraud.
 *
 * Time Complexity:
 * - Add Account: O(1)
 * - Link Accounts: O(α(n))
 * - Find Network: O(α(n))
 * - Detect Network: O(n α(n))
 * - Space: O(n)
 *
 * @author Financial System
 * @version 1.0
 */
public class FraudNetworkDetector {
    private UnionFind.StringUnionFind unionFind;
    private final Map<String, Set<String>> networks; // Network ID -> Account IDs
    private final Map<String, Set<String>> suspiciousPatterns; // Account -> patterns

    /**
     * Creates a new FraudNetworkDetector.
     *
     * Time Complexity: O(1)
     * Space Complexity: O(1)
     */
    public FraudNetworkDetector() {
        this.unionFind = new UnionFind.StringUnionFind();
        this.networks = new HashMap<>();
        this.suspiciousPatterns = new HashMap<>();
    }

    /**
     * Helper method to check if an account might be flagged as suspicious.
     *
     * Time Complexity: O(1)
     *
     * @param accountId Account ID to check
     * @return true if account might be flagged, false if definitely not
     */
    public boolean mightBeSuspicious(String accountId) {
        return !suspiciousPatterns.getOrDefault(accountId, new HashSet<>()).isEmpty();
    }

    /**
     * Helper method to flag an account as suspicious.
     *
     * Time Complexity: O(1)
     *
     * @param accountId Account ID to flag
     */
    public void flagAccount(String accountId) {
        suspiciousPatterns.computeIfAbsent(accountId, k -> new HashSet<>()).add("manually_flagged");
    }

    /**
     * Adds an account to the detector.
     *
     * Time Complexity: O(1)
     *
     * @param accountId Account ID
     */
    public void addAccount(String accountId) {
        unionFind.add(accountId);
        networks.put(accountId, new HashSet<>(Arrays.asList(accountId)));
        suspiciousPatterns.put(accountId, new HashSet<>());
    }

    /**
     * Links two accounts (e.g., same IP address, same device, etc.).
     *
     * Time Complexity: O(α(n))
     *
     * @param account1 First account ID
     * @param account2 Second account ID
     */
    public void linkAccounts(String account1, String account2) {
        unionFind.add(account1);
        unionFind.add(account2);
        unionFind.union(account1, account2);

        // Merge networks
        String root1 = unionFind.find(account1);
        String root2 = unionFind.find(account2);

        if (!root1.equals(root2)) {
            Set<String> newNetwork = new HashSet<>();
            newNetwork.addAll(networks.getOrDefault(root1, new HashSet<>()));
            newNetwork.addAll(networks.getOrDefault(root2, new HashSet<>()));

            networks.remove(root1);
            networks.remove(root2);
            networks.put(root1, newNetwork);

            // Update all accounts in the merged network
            for (String accountId : newNetwork) {
                networks.put(accountId, newNetwork);
            }
        }
    }

    /**
     * Adds a suspicious pattern to an account.
     *
     * Time Complexity: O(1)
     *
     * @param accountId Account ID
     * @param pattern Pattern description
     */
    public void addPattern(String accountId, String pattern) {
        unionFind.add(accountId);
        suspiciousPatterns.computeIfAbsent(accountId, k -> new HashSet<>()).add(pattern);
    }

    /**
     * Returns the network ID for an account (its root in Union-Find).
     *
     * Time Complexity: O(α(n))
     *
     * @param accountId Account ID
     * @return Network ID (root account)
     */
    public String getNetworkId(String accountId) {
        return unionFind.find(accountId);
    }

    /**
     * Returns all accounts in the same network as the given account.
     *
     * Time Complexity: O(α(n))
     *
     * @param accountId Account ID
     * @return Set of account IDs in the same network
     */
    public Set<String> getNetwork(String accountId) {
        return networks.getOrDefault(unionFind.find(accountId), new HashSet<>());
    }

    /**
     * Returns the size of the network containing the account.
     *
     * Time Complexity: O(α(n))
     *
     * @param accountId Account ID
     * @return Network size
     */
    public int getNetworkSize(String accountId) {
        return unionFind.getSize(accountId);
    }

    /**
     * Returns true if two accounts are in the same network.
     *
     * Time Complexity: O(α(n))
     *
     * @param account1 First account
     * @param account2 Second account
     * @return true if connected
     */
    public boolean isConnected(String account1, String account2) {
        return unionFind.isConnected(account1, account2);
    }

    /**
     * Returns all networks (connected components).
     *
     * Time Complexity: O(n α(n))
     *
     * @return List of networks (each network is a set of account IDs)
     */
    public List<Set<String>> getAllNetworks() {
        Map<String, Set<String>> result = new HashMap<>();

        for (String accountId : networks.keySet()) {
            String root = unionFind.find(accountId);
            result.computeIfAbsent(root, k -> new HashSet<>()).add(accountId);
        }

        return new ArrayList<>(result.values());
    }

    /**
     * Detects if an account belongs to a suspicious network.
     *
     * Time Complexity: O(k * α(n)) where k is number of patterns
     *
     * @param accountId Account ID
     * @param threshold Number of suspicious patterns to flag
     * @return true if network appears suspicious
     */
    public boolean isSuspiciousNetwork(String accountId, int threshold) {
        Set<String> network = getNetwork(accountId);

        int suspiciousCount = 0;
        for (String networkAccount : network) {
            Set<String> patterns = suspiciousPatterns.getOrDefault(networkAccount, new HashSet<>());
            suspiciousCount += patterns.size();
        }

        // A network is suspicious if:
        // 1. It has many accounts AND many suspicious patterns
        // 2. It has a small number of accounts with high suspicious pattern density
        int networkSize = network.size();
        double patternDensity = (double) suspiciousCount / networkSize;

        return suspiciousCount >= threshold || patternDensity >= threshold;
    }

    /**
     * Returns a list of suspicious accounts in the network.
     *
     * Time Complexity: O(n * k) where k is average patterns per account
     *
     * @param accountId Account ID
     * @return List of suspicious account IDs
     */
    public List<String> getSuspiciousAccounts(String accountId) {
        Set<String> network = getNetwork(accountId);
        List<String> suspicious = new ArrayList<>();

        for (String networkAccount : network) {
            Set<String> patterns = suspiciousPatterns.getOrDefault(networkAccount, new HashSet<>());
            if (!patterns.isEmpty()) {
                suspicious.add(networkAccount);
            }
        }

        return suspicious;
    }

    /**
     * Returns all patterns associated with an account.
     *
     * Time Complexity: O(1)
     *
     * @param accountId Account ID
     * @return Set of patterns
     */
    public Set<String> getPatterns(String accountId) {
        return suspiciousPatterns.getOrDefault(accountId, new HashSet<>());
    }

    /**
     * Returns the number of accounts in the detector.
     *
     * Time Complexity: O(1)
     *
     * @return Number of accounts
     */
    public int getAccountCount() {
        return unionFind.count() > 0 ? networks.size() : 0;
    }

    /**
     * Returns the number of connected components.
     *
     * Time Complexity: O(1)
     *
     * @return Number of components
     */
    public int getComponentCount() {
        return unionFind.count();
    }

    /**
     * Resets the detector to initial state.
     *
     * Time Complexity: O(1)
     */
    public void clear() {
        unionFind = new UnionFind.StringUnionFind();
        networks.clear();
        suspiciousPatterns.clear();
    }

    /**
     * Returns a string representation of the detector.
     *
     * Time Complexity: O(1)
     */
    @Override
    public String toString() {
        int networkCount = 0;
        int totalAccounts = 0;
        int maxNetworkSize = 0;

        for (Set<String> network : networks.values()) {
            networkCount++;
            totalAccounts += network.size();
            maxNetworkSize = Math.max(maxNetworkSize, network.size());
        }

        return String.format("FraudNetworkDetector{accounts=%d, networks=%d, maxNetworkSize=%d}",
                totalAccounts, networkCount, maxNetworkSize);
    }
}
