package disjointset;

/**
 * Union-Find (Disjoint Set) data structure with path compression and union by rank.
 * Used for detecting connected components in fraud networks.
 *
 * Time Complexity (with path compression + union by rank):
 * - Find: O(α(n)) where α is inverse Ackermann function
 * - Union: O(α(n))
 * - isConnected: O(α(n))
 * - Space: O(n)
 *
 * @author Financial System
 * @version 1.0
 */
public class UnionFind {
    private final int[] parent;
    private final int[] rank;
    private final int[] size;  // Track size of each component
    private int numComponents; // Number of disjoint components

    /**
     * Creates a new Union-Find structure for n elements.
     *
     * Time Complexity: O(n)
     * Space Complexity: O(n)
     *
     * @param n Number of elements
     */
    public UnionFind(int n) {
        if (n <= 0) {
            throw new IllegalArgumentException("Number of elements must be positive");
        }

        parent = new int[n];
        rank = new int[n];
        size = new int[n];

        // Initialize each element as its own parent
        for (int i = 0; i < n; i++) {
            parent[i] = i;
            rank[i] = 0;
            size[i] = 1;
        }

        numComponents = n;
    }

    /**
     * Creates a Union-Find structure from an array of identifiers.
     *
     * Time Complexity: O(n)
     * Space Complexity: O(n)
     *
     * @param identifiers Array of string identifiers
     */
    public UnionFind(String[] identifiers) {
        this(identifiers.length);
    }

    /**
     * Finds the root of the set containing element p with path compression.
     *
     * Time Complexity: O(α(n)) - nearly constant
     *
     * @param p Element to find
     * @return Root of the set
     */
    public int find(int p) {
        validate(p);
        if (parent[p] != p) {
            // Path compression: flatten the tree
            parent[p] = find(parent[p]);
        }
        return parent[p];
    }

    /**
     * Unions the sets containing elements p and q using union by rank.
     *
     * Time Complexity: O(α(n)) - nearly constant
     *
     * @param p First element
     * @param q Second element
     * @return true if the sets were merged, false if already in the same set
     */
    public boolean union(int p, int q) {
        int rootP = find(p);
        int rootQ = find(q);

        if (rootP == rootQ) {
            return false; // Already in the same set
        }

        // Union by rank: attach smaller tree to larger tree
        if (rank[rootP] < rank[rootQ]) {
            parent[rootP] = rootQ;
            size[rootQ] += size[rootP];
        } else if (rank[rootP] > rank[rootQ]) {
            parent[rootQ] = rootP;
            size[rootP] += size[rootQ];
        } else {
            parent[rootQ] = rootP;
            rank[rootP]++;
            size[rootP] += size[rootQ];
        }

        numComponents--;
        return true;
    }

    /**
     * Checks if elements p and q are in the same set.
     *
     * Time Complexity: O(α(n)) - nearly constant
     *
     * @param p First element
     * @param q Second element
     * @return true if connected
     */
    public boolean isConnected(int p, int q) {
        return find(p) == find(q);
    }

    /**
     * Returns the size of the component containing element p.
     *
     * Time Complexity: O(α(n))
     *
     * @param p Element
     * @return Size of component
     */
    public int getSize(int p) {
        validate(p);
        return size[find(p)];
    }

    /**
     * Returns the number of disjoint components.
     *
     * Time Complexity: O(1)
     *
     * @return Number of components
     */
    public int count() {
        return numComponents;
    }

    /**
     * Validates that the element index is within bounds.
     */
    private void validate(int p) {
        int n = parent.length;
        if (p < 0 || p >= n) {
            throw new IllegalArgumentException("Index " + p + " is not between 0 and " + (n - 1));
        }
    }

    /**
     * Returns true if all elements are in a single connected component.
     *
     * Time Complexity: O(1)
     *
     * @return true if fully connected
     */
    public boolean isFullyConnected() {
        return numComponents == 1;
    }

    /**
     * Gets the root elements of all connected components.
     *
     * Time Complexity: O(n)
     *
     * @return Array of root elements
     */
    public int[] getRoots() {
        boolean[] isRoot = new boolean[parent.length];
        int count = 0;

        for (int i = 0; i < parent.length; i++) {
            int root = find(i);
            if (!isRoot[root]) {
                isRoot[root] = true;
                count++;
            }
        }

        int[] roots = new int[count];
        int index = 0;
        for (int i = 0; i < isRoot.length; i++) {
            if (isRoot[i]) {
                roots[index++] = i;
            }
        }

        return roots;
    }

    /**
     * Returns the size of each component.
     *
     * Time Complexity: O(n)
     *
     * @return Array of component sizes
     */
    public int[] getComponentSizes() {
        int[] componentSizes = new int[numComponents];
        int[] rootSizes = new int[parent.length];

        for (int i = 0; i < parent.length; i++) {
            int root = find(i);
            rootSizes[root] = size[root];
        }

        int index = 0;
        for (int i = 0; i < rootSizes.length; i++) {
            if (rootSizes[i] > 0) {
                componentSizes[index++] = rootSizes[i];
            }
        }

        return componentSizes;
    }

    /**
     * Resets the structure to initial state.
     *
     * Time Complexity: O(n)
     */
    public void reset() {
        for (int i = 0; i < parent.length; i++) {
            parent[i] = i;
            rank[i] = 0;
            size[i] = 1;
        }
        numComponents = parent.length;
    }

    /**
     * Returns a string representation of the structure.
     *
     * Time Complexity: O(n)
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("UnionFind{components=").append(numComponents).append(", [");

        for (int i = 0; i < Math.min(20, parent.length); i++) {
            if (i > 0) sb.append(", ");
            sb.append(find(i));
        }

        if (parent.length > 20) {
            sb.append("...");
        }
        sb.append("]}");

        return sb.toString();
    }

    // ==================== String-based Union-Find ====================

    /**
     * Union-Find implementation for string identifiers.
     */
    public static class StringUnionFind {
        private final java.util.Map<String, String> parent;
        private final java.util.Map<String, Integer> rank;
        private final java.util.Map<String, Integer> size;

        /**
         * Creates a new StringUnionFind.
         */
        public StringUnionFind() {
            parent = new java.util.HashMap<>();
            rank = new java.util.HashMap<>();
            size = new java.util.HashMap<>();
        }

        /**
         * Adds an element to the structure.
         */
        public void add(String x) {
            if (!parent.containsKey(x)) {
                parent.put(x, x);
                rank.put(x, 0);
                size.put(x, 1);
            }
        }

        /**
         * Finds the root of x with path compression.
         */
        public String find(String x) {
            if (!parent.containsKey(x)) {
                throw new IllegalArgumentException("Element not found: " + x);
            }

            if (!parent.get(x).equals(x)) {
                parent.put(x, find(parent.get(x))); // Path compression
            }
            return parent.get(x);
        }

        /**
         * Unions the sets containing x and y.
         */
        public boolean union(String x, String y) {
            add(x);
            add(y);

            String rootX = find(x);
            String rootY = find(y);

            if (rootX.equals(rootY)) {
                return false;
            }

            // Union by rank
            int rankX = rank.get(rootX);
            int rankY = rank.get(rootY);

            if (rankX < rankY) {
                parent.put(rootX, rootY);
                size.put(rootY, size.get(rootY) + size.get(rootX));
            } else if (rankX > rankY) {
                parent.put(rootY, rootX);
                size.put(rootX, size.get(rootX) + size.get(rootY));
            } else {
                parent.put(rootY, rootX);
                rank.put(rootX, rankX + 1);
                size.put(rootX, size.get(rootX) + size.get(rootY));
            }

            return true;
        }

        /**
         * Checks if x and y are connected.
         */
        public boolean isConnected(String x, String y) {
            add(x);
            add(y);
            return find(x).equals(find(y));
        }

        /**
         * Returns the size of the component containing x.
         */
        public int getSize(String x) {
            add(x);
            return size.get(find(x));
        }

        /**
         * Returns all connected components as a list of lists.
         */
        public java.util.List<java.util.List<String>> getComponents() {
            java.util.Map<String, java.util.List<String>> components = new java.util.HashMap<>();

            for (String key : parent.keySet()) {
                String root = find(key);
                components.computeIfAbsent(root, k -> new java.util.ArrayList<>()).add(key);
            }

            return new java.util.ArrayList<>(components.values());
        }

        /**
         * Returns the number of connected components.
         */
        public int count() {
            int count = 0;
            for (String key : parent.keySet()) {
                if (parent.get(key).equals(key)) {
                    count++;
                }
            }
            return count;
        }
    }
}
