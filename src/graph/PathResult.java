package graph;

/**
 * PathResult class that holds the result of a path finding operation.
 *
 * @author Financial System
 * @version 1.0
 */
public class PathResult {
    private final boolean found;
    private final double totalCost;
    private final java.util.List<String> path;
    private final java.util.Map<String, Double> allDistances;

    /**
     * Creates a new PathResult.
     *
     * @param found Whether a path was found
     * @param totalCost Total cost of the path
     * @param path List of nodes in the path
     * @param allDistances All computed distances from source
     */
    public PathResult(boolean found, double totalCost, java.util.List<String> path,
                      java.util.Map<String, Double> allDistances) {
        this.found = found;
        this.totalCost = totalCost;
        this.path = path != null ? new java.util.ArrayList<>(path) : new java.util.ArrayList<>();
        this.allDistances = allDistances != null ? new java.util.HashMap<>(allDistances) : new java.util.HashMap<>();
    }

    /**
     * Creates a PathResult for an unreachable destination.
     *
     * @return New PathResult with found=false
     */
    public static PathResult notFound() {
        return new PathResult(false, -1, null, null);
    }

    /**
     * Creates a PathResult for a successful path finding.
     *
     * @param path List of nodes in the path
     * @param allDistances All computed distances
     * @return New PathResult with found=true
     */
    public static PathResult found(java.util.List<String> path, java.util.Map<String, Double> allDistances) {
        double totalCost = 0;
        for (int i = 1; i < path.size(); i++) {
            // Cost would need to be calculated separately
        }
        return new PathResult(true, totalCost, path, allDistances);
    }

    public boolean isFound() {
        return found;
    }

    public double getTotalCost() {
        return totalCost;
    }

    public java.util.List<String> getPath() {
        return new java.util.ArrayList<>(path);
    }

    public java.util.Map<String, Double> getAllDistances() {
        return new java.util.HashMap<>(allDistances);
    }

    /**
     * Format the path as a readable string.
     */
    public String formatPath() {
        if (!found || path.isEmpty()) {
            return "No path found";
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < path.size(); i++) {
            if (i > 0) {
                sb.append(" -> ");
            }
            sb.append(path.get(i));
        }

        return sb.toString();
    }

    @Override
    public String toString() {
        if (!found) {
            return "PathResult{found=false}";
        }
        return String.format("PathResult{found=true, cost=%.2f, path=%s}",
                totalCost, formatPath());
    }
}
