package graph.topo;

import graph.common.BaseMetrics;
import graph.common.Graph;
import graph.common.Metrics;

import java.util.*;

/**
 * Topological sorting using Kahn's algorithm.
 * Works only on DAGs (Directed Acyclic Graphs).
 */
public class TopologicalSort {
    private final Graph graph;
    private final Metrics metrics;
    private List<Integer> topologicalOrder;

    /**
     * Create topological sort solver for a graph.
     * @param graph input directed acyclic graph
     */
    public TopologicalSort(Graph graph) {
        this.graph = graph;
        this.metrics = new BaseMetrics();
    }

    /**
     * Compute topological ordering using Kahn's algorithm.
     * @return topological order as list of vertex indices
     * @throws IllegalStateException if graph contains a cycle
     */
    public List<Integer> sort() {
        metrics.reset();
        metrics.startTimer();

        int n = graph.getNumVertices();
        topologicalOrder = new ArrayList<>();

        // Calculate in-degrees
        int[] inDegree = new int[n];
        for (int i = 0; i < n; i++) {
            for (var edge : graph.getAdjacentEdges(i)) {
                inDegree[edge.to]++;
            }
        }

        // Initialize queue with vertices having in-degree 0
        Queue<Integer> queue = new LinkedList<>();
        for (int i = 0; i < n; i++) {
            if (inDegree[i] == 0) {
                queue.offer(i);
                metrics.incrementCounter("pushes");
            }
        }

        // Process vertices
        while (!queue.isEmpty()) {
            int v = queue.poll();
            metrics.incrementCounter("pops");
            topologicalOrder.add(v);

            // Reduce in-degree for neighbors
            for (var edge : graph.getAdjacentEdges(v)) {
                inDegree[edge.to]--;
                if (inDegree[edge.to] == 0) {
                    queue.offer(edge.to);
                    metrics.incrementCounter("pushes");
                }
            }
        }

        metrics.stopTimer();

        // Check if all vertices were processed
        if (topologicalOrder.size() != n) {
            throw new IllegalStateException("Graph contains a cycle - topological sort not possible");
        }

        return topologicalOrder;
    }

    /**
     * Alternative DFS-based topological sort.
     * @return topological order as list of vertex indices
     */
    public List<Integer> sortDFS() {
        metrics.reset();
        metrics.startTimer();

        int n = graph.getNumVertices();
        boolean[] visited = new boolean[n];
        Stack<Integer> stack = new Stack<>();

        for (int i = 0; i < n; i++) {
            if (!visited[i]) {
                dfsTopo(i, visited, stack);
            }
        }

        topologicalOrder = new ArrayList<>();
        while (!stack.isEmpty()) {
            topologicalOrder.add(stack.pop());
        }

        metrics.stopTimer();
        return topologicalOrder;
    }

    /**
     * DFS helper for topological sort.
     * @param v current vertex
     * @param visited visited array
     * @param stack stack to store topological order
     */
    private void dfsTopo(int v, boolean[] visited, Stack<Integer> stack) {
        visited[v] = true;
        metrics.incrementCounter("dfs_visits");

        for (var edge : graph.getAdjacentEdges(v)) {
            if (!visited[edge.to]) {
                dfsTopo(edge.to, visited, stack);
            }
        }

        stack.push(v);
    }

    /**
     * Get topological order.
     * @return topological order list
     */
    public List<Integer> getTopologicalOrder() {
        return topologicalOrder;
    }

    /**
     * Get performance metrics.
     * @return metrics object
     */
    public Metrics getMetrics() {
        return metrics;
    }

    /**
     * Get formatted results.
     * @return results as string
     */
    public String getResults() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== Topological Sort ===\n");
        sb.append("Order: ");

        List<String> names = new ArrayList<>();
        for (int v : topologicalOrder) {
            names.add(graph.getVertexName(v));
        }
        sb.append(String.join(" -> ", names));
        sb.append("\n\n");

        sb.append(metrics.getReport());
        return sb.toString();
    }
}