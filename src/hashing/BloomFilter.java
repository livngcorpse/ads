package hashing;

import java.util.Arrays;

/**
 * Bloom Filter implementation for fast fraud detection pre-check.
 * A probabilistic data structure that tells you whether an element
 * might be in a set or definitely is not in the set.
 *
 * Time Complexity:
 * - Insert: O(k) where k is number of hash functions
 * - Query: O(k) where k is number of hash functions
 * - Space: O(m) where m is bit array size
 *
 * @author Financial System
 * @version 1.0
 */
public class BloomFilter {
    private final int bitArraySize;
    private final int numHashFunctions;
    private final long[] bitArray;

    /**
     * Creates a Bloom filter with estimated capacity and false positive probability.
     *
     * Time Complexity: O(1)
     * Space Complexity: O(m) where m is bit array size
     *
     * @param expectedItems Expected number of items to store
     * @param falsePositiveRate Desired false positive probability (e.g., 0.01 for 1%)
     */
    public BloomFilter(int expectedItems, double falsePositiveRate) {
        if (expectedItems < 1) {
            expectedItems = 1;
        }
        if (falsePositiveRate <= 0 || falsePositiveRate >= 1) {
            falsePositiveRate = 0.01;
        }

        // Calculate optimal bit array size: m = -n * ln(p) / (ln(2))^2
        int calculatedBitArraySize = (int) Math.ceil(-expectedItems * Math.log(falsePositiveRate) /
                (Math.log(2) * Math.log(2)));

        // Calculate optimal number of hash functions: k = m/n * ln(2)
        int calculatedNumHashFunctions = (int) Math.ceil((double) calculatedBitArraySize / expectedItems * Math.log(2));

        // Ensure minimum values
        if (calculatedBitArraySize < 1) {
            calculatedBitArraySize = 16;
        }
        if (calculatedNumHashFunctions < 1) {
            calculatedNumHashFunctions = 1;
        }

        this.bitArraySize = calculatedBitArraySize;
        this.numHashFunctions = calculatedNumHashFunctions;

        // Bit array uses longs for efficiency (64 bits per long)
        this.bitArray = new long[(bitArraySize + 63) / 64];
    }

    /**
     * Default Bloom filter with reasonable defaults.
     */
    public BloomFilter() {
        this(10000, 0.01);
    }

    /**
     * Computes multiple hash values for an item using double hashing.
     *
     * Time Complexity: O(k) where k is number of hash functions
     * Space Complexity: O(k)
     *
     * @param item The item to hash
     * @return Array of hash positions
     */
    private int[] getHashPositions(String item) {
        int[] positions = new int[numHashFunctions];
        int hash1 = item.hashCode();
        int hash2 = hash2(item);

        for (int i = 0; i < numHashFunctions; i++) {
            // Double hashing: h(i) = h1 + i * h2
            int combinedHash = hash1 + i * hash2;
            if (combinedHash < 0) {
                combinedHash = ~combinedHash;
            }
            positions[i] = combinedHash % bitArraySize;
        }

        return positions;
    }

    /**
     * Secondary hash function for double hashing.
     */
    private int hash2(String item) {
        int hash = 0;
        for (int i = 0; i < item.length(); i++) {
            hash = 31 * hash + item.charAt(i);
        }
        return hash != 0 ? hash : 1;
    }

    /**
     * Inserts an item into the Bloom filter.
     *
     * Time Complexity: O(k) where k is number of hash functions
     * Space Complexity: O(1)
     *
     * @param item The item to insert
     */
    public void insert(String item) {
        int[] positions = getHashPositions(item);
        for (int pos : positions) {
            setBit(pos);
        }
    }

    /**
     * Sets a specific bit in the bit array.
     */
    private void setBit(int position) {
        int longIndex = position / 64;
        int bitIndex = position % 64;
        bitArray[longIndex] |= (1L << bitIndex);
    }

    /**
     * Checks if an item might be in the Bloom filter.
     *
     * Time Complexity: O(k) where k is number of hash functions
     * Space Complexity: O(1)
     *
     * @param item The item to check
     * @return true if item might be in set, false if definitely not
     */
    public boolean mightContain(String item) {
        int[] positions = getHashPositions(item);
        for (int pos : positions) {
            if (!isBitSet(pos)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Checks if a specific bit is set in the bit array.
     */
    private boolean isBitSet(int position) {
        int longIndex = position / 64;
        int bitIndex = position % 64;
        return (bitArray[longIndex] & (1L << bitIndex)) != 0;
    }

    /**
     * Merges another Bloom filter into this one (union operation).
     *
     * Time Complexity: O(m) where m is bit array size
     * Space Complexity: O(1)
     *
     * @param other Bloom filter to merge
     */
    public void merge(BloomFilter other) {
        if (other.bitArraySize != this.bitArraySize) {
            throw new IllegalArgumentException("Bloom filters must have same size to merge");
        }
        for (int i = 0; i < bitArray.length; i++) {
            bitArray[i] |= other.bitArray[i];
        }
    }

    /**
     * Returns the number of bits set to 1.
     *
     * Time Complexity: O(m) where m is bit array size
     * Space Complexity: O(1)
     *
     * @return Number of set bits
     */
    public int getBitCount() {
        int count = 0;
        for (long value : bitArray) {
            count += Long.bitCount(value);
        }
        return count;
    }

    /**
     * Returns the current false positive probability estimate.
     *
     * Time Complexity: O(1)
     *
     * @return Estimated false positive rate
     */
    public double getFalsePositiveRate() {
        double bitRatio = (double) getBitCount() / bitArraySize;
        return Math.pow(bitRatio, numHashFunctions);
    }

    /**
     * Clears all bits in the Bloom filter.
     *
     * Time Complexity: O(m) where m is bit array size
     * Space Complexity: O(1)
     */
    public void clear() {
        Arrays.fill(bitArray, 0L);
    }

    /**
     * Returns a string representation of the Bloom filter.
     *
     * Time Complexity: O(1)
     */
    @Override
    public String toString() {
        return String.format("BloomFilter{size=%d, hashFunctions=%d, bitCount=%d}",
                bitArraySize, numHashFunctions, getBitCount());
    }
}
