package graph;

import java.util.*;

/**
 * Weighted Directed Graph implementation using adjacency list.
 * Used for routing transactions between accounts with optimal path calculation.
 *
 * Time Complexity for Operations:
 * - Add Node: O(1)
 * - Add Edge: O(1)
 * - Dijkstra: O((V + E) log V)
 * - Bellman-Ford: O(VE)
 * - Space: O(V + E)
 *
 * @author Financial System
 * @version 1.0
 */
public class Graph {
    private final Map<String, Map<String, Double>> adjacencyList;
    private final Set<String> nodes;

    /**
     * Creates a new empty graph.
     *
     * Time Complexity: O(1)
     * Space Complexity: O(1)
     */
    public Graph() {
        this.adjacencyList = new HashMap<>();
        this.nodes = new HashSet<>();
    }

    /**
     * Adds a node (account) to the graph.
     *
     * Time Complexity: O(1)
     * Space Complexity: O(1)
     *
     * @param node The account ID to add
     */
    public void addNode(String node) {
        nodes.add(node);
        adjacencyList.putIfAbsent(node, new HashMap<>());
    }

    /**
     * Adds a directed edge from source to destination with the given weight.
     *
     * Time Complexity: O(1)
     * Space Complexity: O(1)
     *
     * @param from Source node
     * @param to Destination node
     * @param weight Edge weight (represents cost/time)
     */
    public void addEdge(String from, String to, double weight) {
        if (!nodes.contains(from)) {
            addNode(from);
        }
        if (!nodes.contains(to)) {
            addNode(to);
        }
        adjacencyList.get(from).put(to, weight);
    }

    /**
     * Removes an edge from source to destination.
     *
     * Time Complexity: O(1)
     * Space Complexity: O(1)
     *
     * @param from Source node
     * @param to Destination node
     * @return true if edge was removed, false otherwise
     */
    public boolean removeEdge(String from, String to) {
        Map<String, Double> neighbors = adjacencyList.get(from);
        if (neighbors != null) {
            return neighbors.remove(to) != null;
        }
        return false;
    }

    /**
     * Removes a node from the graph.
     *
     * Time Complexity: O(V + E) in worst case
     * Space Complexity: O(1)
     *
     * @param node Node to remove
     * @return true if node was removed, false otherwise
     */
    public boolean removeNode(String node) {
        if (!nodes.remove(node)) {
            return false;
        }

        // Remove outgoing edges
        adjacencyList.remove(node);

        // Remove incoming edges
        for (Map.Entry<String, Map<String, Double>> entry : adjacencyList.entrySet()) {
            entry.getValue().remove(node);
        }

        return true;
    }

    /**
     * Gets all neighbors of a node with their edge weights.
     *
     * Time Complexity: O(1)
     * Space Complexity: O(1) - returns reference, not copy
     *
     * @param node The node to get neighbors for
     * @return Map of neighbor -> weight, or null if node doesn't exist
     */
    public Map<String, Double> getNeighbors(String node) {
        return adjacencyList.get(node);
    }

    /**
     * Gets the weight of an edge between two nodes.
     *
     * Time Complexity: O(1)
     * Space Complexity: O(1)
     *
     * @param from Source node
     * @param to Destination node
     * @return Edge weight, or -1 if edge doesn't exist
     */
    public double getEdgeWeight(String from, String to) {
        Map<String, Double> neighbors = adjacencyList.get(from);
        if (neighbors != null) {
            Double weight = neighbors.get(to);
            return weight != null ? weight : -1;
        }
        return -1;
    }

    /**
     * Dijkstra's Algorithm to find shortest path from source to all reachable nodes.
     * Uses a Min Heap (PriorityQueue) for efficient minimum extraction.
     *
     * Time Complexity: O((V + E) log V)
     * Space Complexity: O(V)
     *
     * @param source Starting node
     * @return Map of node -> shortest distance from source
     */
    public Map<String, Double> dijkstra(String source) {
        Map<String, Double> distances = new HashMap<>();
        Map<String, String> previous = new HashMap<>();

        // Initialize distances
        for (String node : nodes) {
            distances.put(node, Double.POSITIVE_INFINITY);
        }
        distances.put(source, 0.0);

        // Priority queue: (distance, node)
        PriorityQueue<NodeDist> pq = new PriorityQueue<>(Comparator.comparingDouble(nd -> nd.distance));
        pq.offer(new NodeDist(source, 0.0));

        Set<String> visited = new HashSet<>();

        while (!pq.isEmpty()) {
            NodeDist current = pq.poll();

            if (visited.contains(current.node)) {
                continue;
            }
            visited.add(current.node);

            // Get neighbors
            Map<String, Double> neighbors = adjacencyList.get(current.node);
            if (neighbors != null) {
                for (Map.Entry<String, Double> entry : neighbors.entrySet()) {
                    String neighbor = entry.getKey();
                    double edgeWeight = entry.getValue();
                    double newDist = current.distance + edgeWeight;

                    if (newDist < distances.get(neighbor)) {
                        distances.put(neighbor, newDist);
                        previous.put(neighbor, current.node);
                        pq.offer(new NodeDist(neighbor, newDist));
                    }
                }
            }
        }

        return distances;
    }

    /**
     * Gets the shortest path from source to destination using Dijkstra's algorithm.
     *
     * Time Complexity: O((V + E) log V)
     * Space Complexity: O(V)
     *
     * @param source Starting node
     * @param destination Target node
     * @return List of nodes representing the path, or empty list if no path exists
     */
    public List<String> getShortestPath(String source, String destination) {
        Map<String, Double> distances = dijkstra(source);

        if (!distances.containsKey(destination) ||
            distances.get(destination) == Double.POSITIVE_INFINITY) {
            return new ArrayList<>();
        }

        // Reconstruct path
        List<String> path = new ArrayList<>();
        String current = destination;

        while (current != null) {
            path.add(current);
            current = null;
        }

        // We need to track predecessors during Dijkstra to reconstruct path
        // Re-running with predecessor tracking
        return reconstructPath(source, destination);
    }

    /**
     * Private helper to reconstruct path with predecessor tracking.
     */
    private List<String> reconstructPath(String source, String destination) {
        Map<String, Double> distances = new HashMap<>();
        Map<String, String> previous = new HashMap<>();

        for (String node : nodes) {
            distances.put(node, Double.POSITIVE_INFINITY);
            previous.put(node, null);
        }
        distances.put(source, 0.0);

        PriorityQueue<NodeDist> pq = new PriorityQueue<>(Comparator.comparingDouble(nd -> nd.distance));
        pq.offer(new NodeDist(source, 0.0));

        while (!pq.isEmpty()) {
            NodeDist current = pq.poll();

            // Re-check distance to handle duplicates in priority queue
            if (current.distance > distances.get(current.node)) {
                continue;
            }

            Map<String, Double> neighbors = adjacencyList.get(current.node);
            if (neighbors != null) {
                for (Map.Entry<String, Double> entry : neighbors.entrySet()) {
                    String neighbor = entry.getKey();
                    double edgeWeight = entry.getValue();
                    double newDist = current.distance + edgeWeight;

                    if (newDist < distances.get(neighbor)) {
                        distances.put(neighbor, newDist);
                        previous.put(neighbor, current.node);
                        pq.offer(new NodeDist(neighbor, newDist));
                    }
                }
            }
        }

        // Reconstruct path from destination to source
        List<String> path = new ArrayList<>();
        String current = destination;

        while (current != null) {
            path.add(current);
            current = previous.get(current);
        }

        // Reverse to get source to destination order
        Collections.reverse(path);

        // Verify path actually reaches destination
        if (path.isEmpty() || !path.get(0).equals(source)) {
            return new ArrayList<>();
        }

        return path;
    }

    /**
     * Bellman-Ford Algorithm to find shortest paths and detect negative cycles.
     * Negative cycles indicate potential fraud patterns (e.g., circular money laundering).
     *
     * Time Complexity: O(VE)
     * Space Complexity: O(V)
     *
     * @param source Starting node
     * @return Map of node -> shortest distance, or null if negative cycle detected
     */
    public Map<String, Double> bellmanFord(String source) {
        Map<String, Double> distances = new HashMap<>();

        // Initialize distances
        for (String node : nodes) {
            distances.put(node, Double.POSITIVE_INFINITY);
        }
        distances.put(source, 0.0);

        // Relax edges V-1 times
        int numNodes = nodes.size();
        for (int i = 0; i < numNodes - 1; i++) {
            for (String u : nodes) {
                Map<String, Double> neighbors = adjacencyList.get(u);
                if (neighbors != null) {
                    for (Map.Entry<String, Double> entry : neighbors.entrySet()) {
                        String v = entry.getKey();
                        double weight = entry.getValue();
                        double newDist = distances.get(u) + weight;

                        if (newDist < distances.get(v)) {
                            distances.put(v, newDist);
                        }
                    }
                }
            }
        }

        // Check for negative cycles
        for (String u : nodes) {
            Map<String, Double> neighbors = adjacencyList.get(u);
            if (neighbors != null) {
                for (Map.Entry<String, Double> entry : neighbors.entrySet()) {
                    String v = entry.getKey();
                    double weight = entry.getValue();

                    if (distances.get(u) + weight < distances.get(v)) {
                        // Negative cycle detected
                        return null;
                    }
                }
            }
        }

        return distances;
    }

    /**
     * Detects all negative cycles in the graph using Bellman-Ford variant.
     *
     * Time Complexity: O(VE)
     * Space Complexity: O(V)
     *
     * @return List of cycles found, where each cycle is a list of nodes
     */
    public List<List<String>> detectNegativeCycles() {
        List<List<String>> negativeCycles = new ArrayList<>();

        for (String source : nodes) {
            Map<String, Double> distances = new HashMap<>();
            Map<String, String> previous = new HashMap<>();

            for (String node : nodes) {
                distances.put(node, Double.POSITIVE_INFINITY);
                previous.put(node, null);
            }
            distances.put(source, 0.0);

            // Relax edges V times
            int numNodes = nodes.size();
            for (int i = 0; i < numNodes; i++) {
                for (String u : nodes) {
                    Map<String, Double> neighbors = adjacencyList.get(u);
                    if (neighbors != null) {
                        for (Map.Entry<String, Double> entry : neighbors.entrySet()) {
                            String v = entry.getKey();
                            double weight = entry.getValue();

                            if (distances.get(u) + weight < distances.get(v)) {
                                distances.put(v, distances.get(u) + weight);
                                previous.put(v, u);

                                // If this is the Vth iteration, we found a negative cycle
                                if (i == numNodes - 1) {
                                    // Extract cycle
                                    List<String> cycle = extractCycle(previous, v);
                                    if (!containsCycle(negativeCycles, cycle)) {
                                        negativeCycles.add(cycle);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        return negativeCycles;
    }

    /**
     * Extracts a cycle starting from a node that was updated in the Vth iteration.
     */
    private List<String> extractCycle(Map<String, String> previous, String startNode) {
        List<String> cycle = new ArrayList<>();
        String current = startNode;

        for (int i = 0; i < nodes.size(); i++) {
            current = previous.get(current);
            if (current == null) {
                return cycle;
            }
        }

        String cycleStart = current;
        do {
            cycle.add(current);
            current = previous.get(current);
        } while (current != null && !current.equals(cycleStart));

        if (current != null) {
            cycle.add(current);
        }

        return cycle;
    }

    /**
     * Checks if a cycle already exists in the list (up to rotation).
     */
    private boolean containsCycle(List<List<String>> cycles, List<String> newCycle) {
        if (newCycle.isEmpty()) {
            return true;
        }

        for (List<String> existing : cycles) {
            if (existing.size() != newCycle.size()) {
                continue;
            }

            // Check if newCycle is a rotation of existing
            String first = newCycle.get(0);
            int index = existing.indexOf(first);
            if (index == -1) {
                continue;
            }

            boolean isRotation = true;
            for (int i = 0; i < newCycle.size(); i++) {
                if (!existing.get((index + i) % existing.size()).equals(newCycle.get(i))) {
                    isRotation = false;
                    break;
                }
            }

            if (isRotation) {
                return true;
            }
        }

        return false;
    }

    /**
     * Gets all nodes in the graph.
     *
     * Time Complexity: O(1)
     * Space Complexity: O(V) - returns a copy
     *
     * @return Set of all node IDs
     */
    public Set<String> getNodes() {
        return new HashSet<>(nodes);
    }

    /**
     * Gets the number of nodes in the graph.
     *
     * Time Complexity: O(1)
     *
     * @return Number of nodes
     */
    public int getNodeCount() {
        return nodes.size();
    }

    /**
     * Gets the number of edges in the graph.
     *
     * Time Complexity: O(V)
     *
     * @return Number of edges
     */
    public int getEdgeCount() {
        int count = 0;
        for (Map<String, Double> neighbors : adjacencyList.values()) {
            count += neighbors.size();
        }
        return count;
    }

    /**
     * Checks if the graph is empty.
     *
     * Time Complexity: O(1)
     *
     * @return true if no nodes exist
     */
    public boolean isEmpty() {
        return nodes.isEmpty();
    }

    /**
     * Clears all nodes and edges from the graph.
     *
     * Time Complexity: O(1)
     * Space Complexity: O(1)
     */
    public void clear() {
        adjacencyList.clear();
        nodes.clear();
    }

    /**
     * Returns a string representation of the graph.
     *
     * Time Complexity: O(V + E)
     * Space Complexity: O(V + E)
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Graph{nodes=").append(nodes.size()).append(", edges=").append(getEdgeCount()).append("}\n");

        for (Map.Entry<String, Map<String, Double>> entry : adjacencyList.entrySet()) {
            sb.append("  ").append(entry.getKey()).append(" -> ");
            sb.append(entry.getValue()).append("\n");
        }

        return sb.toString();
    }

    /**
     * Helper class for priority queue in Dijkstra's algorithm.
     */
    private static class NodeDist {
        String node;
        double distance;

        NodeDist(String node, double distance) {
            this.node = node;
            this.distance = distance;
        }
    }
}
