package graph.dagsp;

import graph.common.BaseMetrics;
import graph.common.Graph;
import graph.common.Metrics;
import graph.topo.TopologicalSort;

import java.util.*;

/**
 * Shortest and longest path algorithms for DAGs.
 * Uses topological ordering for O(V + E) complexity.
 */
public class DAGShortestPath {
    private final Graph graph;
    private final Metrics metrics;
    private int[] distance;
    private int[] predecessor;

    /**
     * Create DAG shortest path solver.
     * @param graph input directed acyclic graph
     */
    public DAGShortestPath(Graph graph) {
        this.graph = graph;
        this.metrics = new BaseMetrics();
    }

    /**
     * Find shortest paths from source vertex.
     * @param source source vertex index
     * @return array of shortest distances
     */
    public int[] findShortestPaths(int source) {
        metrics.reset();
        metrics.startTimer();

        int n = graph.getNumVertices();
        distance = new int[n];
        predecessor = new int[n];
        Arrays.fill(distance, Integer.MAX_VALUE);
        Arrays.fill(predecessor, -1);
        distance[source] = 0;

        // Get topological order
        TopologicalSort topo = new TopologicalSort(graph);
        List<Integer> order = topo.sort();

        // Process vertices in topological order
        for (int u : order) {
            if (distance[u] != Integer.MAX_VALUE) {
                for (var edge : graph.getAdjacentEdges(u)) {
                    metrics.incrementCounter("relaxations");
                    relax(u, edge.to, edge.weight);
                }
            }
        }

        metrics.stopTimer();
        return distance;
    }

    /**
     * Find longest paths from source vertex (critical path).
     * @param source source vertex index
     * @return array of longest distances
     */
    public int[] findLongestPaths(int source) {
        metrics.reset();
        metrics.startTimer();

        int n = graph.getNumVertices();
        distance = new int[n];
        predecessor = new int[n];
        Arrays.fill(distance, Integer.MIN_VALUE);
        Arrays.fill(predecessor, -1);
        distance[source] = 0;

        // Get topological order
        TopologicalSort topo = new TopologicalSort(graph);
        List<Integer> order = topo.sort();

        // Process vertices in topological order (for longest path)
        for (int u : order) {
            if (distance[u] != Integer.MIN_VALUE) {
                for (var edge : graph.getAdjacentEdges(u)) {
                    metrics.incrementCounter("relaxations");
                    relaxLongest(u, edge.to, edge.weight);
                }
            }
        }

        metrics.stopTimer();
        return distance;
    }

    /**
     * Find the critical path (longest path in the entire DAG).
     * @return result containing critical path info
     */
    public CriticalPathResult findCriticalPath() {
        metrics.reset();
        metrics.startTimer();

        int n = graph.getNumVertices();

        // Find all source vertices (in-degree 0)
        int[] inDegree = new int[n];
        for (int i = 0; i < n; i++) {
            for (var edge : graph.getAdjacentEdges(i)) {
                inDegree[edge.to]++;
            }
        }

        // Try each source vertex and find the longest path
        int maxDistance = Integer.MIN_VALUE;
        int bestSource = -1;
        int bestEnd = -1;
        int[] bestDistances = null;
        int[] bestPredecessors = null;

        for (int source = 0; source < n; source++) {
            if (inDegree[source] == 0) {
                distance = new int[n];
                predecessor = new int[n];
                Arrays.fill(distance, Integer.MIN_VALUE);
                Arrays.fill(predecessor, -1);
                distance[source] = 0;

                TopologicalSort topo = new TopologicalSort(graph);
                List<Integer> order = topo.sort();

                for (int u : order) {
                    if (distance[u] != Integer.MIN_VALUE) {
                        for (var edge : graph.getAdjacentEdges(u)) {
                            metrics.incrementCounter("relaxations");
                            relaxLongest(u, edge.to, edge.weight);
                        }
                    }
                }

                // Find maximum distance from this source
                for (int i = 0; i < n; i++) {
                    if (distance[i] > maxDistance) {
                        maxDistance = distance[i];
                        bestSource = source;
                        bestEnd = i;
                        bestDistances = distance.clone();
                        bestPredecessors = predecessor.clone();
                    }
                }
            }
        }

        metrics.stopTimer();

        if (bestSource == -1) {
            return new CriticalPathResult(Collections.emptyList(), 0);
        }

        // Reconstruct path
        List<Integer> path = reconstructPath(bestEnd, bestPredecessors);
        return new CriticalPathResult(path, maxDistance);
    }

    /**
     * Relax edge for shortest path.
     * @param u source vertex
     * @param v destination vertex
     * @param weight edge weight
     */
    private void relax(int u, int v, int weight) {
        if (distance[u] + weight < distance[v]) {
            distance[v] = distance[u] + weight;
            predecessor[v] = u;
        }
    }

    /**
     * Relax edge for longest path.
     * @param u source vertex
     * @param v destination vertex
     * @param weight edge weight
     */
    private void relaxLongest(int u, int v, int weight) {
        if (distance[u] + weight > distance[v]) {
            distance[v] = distance[u] + weight;
            predecessor[v] = u;
        }
    }

    /**
     * Reconstruct path from source to destination.
     * @param dest destination vertex
     * @return path as list of vertices
     */
    public List<Integer> reconstructPath(int dest) {
        return reconstructPath(dest, predecessor);
    }

    /**
     * Reconstruct path using given predecessor array.
     * @param dest destination vertex
     * @param pred predecessor array
     * @return path as list of vertices
     */
    private List<Integer> reconstructPath(int dest, int[] pred) {
        List<Integer> path = new ArrayList<>();
        for (int v = dest; v != -1; v = pred[v]) {
            path.add(v);
        }
        Collections.reverse(path);
        return path.isEmpty() || pred[dest] == -1 && path.size() == 1 ? path : path;
    }

    /**
     * Get distance array.
     * @return distance array
     */
    public int[] getDistances() {
        return distance;
    }

    /**
     * Get performance metrics.
     * @return metrics object
     */
    public Metrics getMetrics() {
        return metrics;
    }

    /**
     * Get formatted results for shortest paths.
     * @param source source vertex
     * @return results as string
     */
    public String getShortestPathResults(int source) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== Shortest Paths from ").append(graph.getVertexName(source)).append(" ===\n");

        for (int i = 0; i < distance.length; i++) {
            sb.append(String.format("%s: ", graph.getVertexName(i)));
            if (distance[i] == Integer.MAX_VALUE) {
                sb.append("unreachable\n");
            } else {
                sb.append(String.format("distance=%d, path=", distance[i]));
                List<Integer> path = reconstructPath(i);
                List<String> names = new ArrayList<>();
                for (int v : path) {
                    names.add(graph.getVertexName(v));
                }
                sb.append(String.join(" -> ", names)).append("\n");
            }
        }

        sb.append("\n").append(metrics.getReport());
        return sb.toString();
    }

    /**
     * Result object for critical path analysis.
     */
    public static class CriticalPathResult {
        public final List<Integer> path;
        public final int length;

        public CriticalPathResult(List<Integer> path, int length) {
            this.path = path;
            this.length = length;
        }
    }
}