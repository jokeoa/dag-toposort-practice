package graph.scc;

import graph.common.BaseMetrics;
import graph.common.Graph;
import graph.common.Metrics;

import java.util.*;

/**
 * Strongly Connected Components using Kosaraju's algorithm.
 * Time complexity: O(V + E)
 */
public class SCC {
    private final Graph graph;
    private final Metrics metrics;
    private List<List<Integer>> components;
    private int[] componentId;
    private Graph condensationGraph;

    /**
     * Create SCC solver for a graph.
     * @param graph input directed graph
     */
    public SCC(Graph graph) {
        this.graph = graph;
        this.metrics = new BaseMetrics();
    }

    /**
     * Find all strongly connected components using Kosaraju's algorithm.
     * @return list of SCCs, each SCC is a list of vertex indices
     */
    public List<List<Integer>> findSCCs() {
        metrics.reset();
        metrics.startTimer();

        int n = graph.getNumVertices();
        components = new ArrayList<>();
        componentId = new int[n];
        Arrays.fill(componentId, -1);

        // Step 1: First DFS to get finish order
        boolean[] visited = new boolean[n];
        Stack<Integer> finishStack = new Stack<>();

        for (int i = 0; i < n; i++) {
            if (!visited[i]) {
                dfsFirst(i, visited, finishStack);
            }
        }

        // Step 2: Get reversed graph
        Graph reversed = graph.getReverse();

        // Step 3: Second DFS on reversed graph in finish order
        Arrays.fill(visited, false);
        int componentIndex = 0;

        while (!finishStack.isEmpty()) {
            int v = finishStack.pop();
            if (!visited[v]) {
                List<Integer> component = new ArrayList<>();
                dfsSecond(v, visited, component, reversed, componentIndex);
                components.add(component);
                componentIndex++;
            }
        }

        metrics.stopTimer();
        return components;
    }

    /**
     * First DFS to compute finish times.
     * @param v current vertex
     * @param visited visited array
     * @param finishStack stack to store finish order
     */
    private void dfsFirst(int v, boolean[] visited, Stack<Integer> finishStack) {
        visited[v] = true;
        metrics.incrementCounter("dfs_visits");

        for (var edge : graph.getAdjacentEdges(v)) {
            metrics.incrementCounter("edges_explored");
            if (!visited[edge.to]) {
                dfsFirst(edge.to, visited, finishStack);
            }
        }

        finishStack.push(v);
    }

    /**
     * Second DFS on reversed graph to find components.
     * @param v current vertex
     * @param visited visited array
     * @param component current component being built
     * @param reversed reversed graph
     * @param compId component ID
     */
    private void dfsSecond(int v, boolean[] visited, List<Integer> component,
                           Graph reversed, int compId) {
        visited[v] = true;
        component.add(v);
        componentId[v] = compId;
        metrics.incrementCounter("dfs_visits");

        for (var edge : reversed.getAdjacentEdges(v)) {
            metrics.incrementCounter("edges_explored");
            if (!visited[edge.to]) {
                dfsSecond(edge.to, visited, component, reversed, compId);
            }
        }
    }

    /**
     * Build condensation graph (DAG of SCCs).
     * Must call findSCCs() first.
     * @return condensation graph
     */
    public Graph buildCondensationGraph() {
        if (components == null) {
            throw new IllegalStateException("Must call findSCCs() first");
        }

        int numComponents = components.size();
        Graph condensation = new Graph(numComponents);

        // Map component IDs to names
        for (int i = 0; i < numComponents; i++) {
            condensation.getVertexName(i); // Initialize names
        }

        // Add edges between components
        Set<String> addedEdges = new HashSet<>();

        for (int compId = 0; compId < numComponents; compId++) {
            for (int vertex : components.get(compId)) {
                for (var edge : graph.getAdjacentEdges(vertex)) {
                    int targetCompId = componentId[edge.to];

                    // Add edge if it goes to a different component
                    if (compId != targetCompId) {
                        String edgeKey = compId + "->" + targetCompId;
                        if (!addedEdges.contains(edgeKey)) {
                            condensation.addEdge(compId, targetCompId, edge.weight);
                            addedEdges.add(edgeKey);
                        }
                    }
                }
            }
        }

        this.condensationGraph = condensation;
        return condensation;
    }

    /**
     * Get the component ID for a vertex.
     * @param vertex vertex index
     * @return component ID
     */
    public int getComponentId(int vertex) {
        return componentId[vertex];
    }

    /**
     * Get all components.
     * @return list of components
     */
    public List<List<Integer>> getComponents() {
        return components;
    }

    /**
     * Get condensation graph.
     * @return condensation graph (DAG of components)
     */
    public Graph getCondensationGraph() {
        return condensationGraph;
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
        sb.append("=== Strongly Connected Components ===\n");
        sb.append(String.format("Number of SCCs: %d%n", components.size()));
        sb.append("\nComponents:\n");

        for (int i = 0; i < components.size(); i++) {
            List<Integer> comp = components.get(i);
            sb.append(String.format("SCC %d (size %d): ", i, comp.size()));

            List<String> names = new ArrayList<>();
            for (int v : comp) {
                names.add(graph.getVertexName(v));
            }
            sb.append(String.join(", ", names));
            sb.append("\n");
        }

        sb.append("\n").append(metrics.getReport());
        return sb.toString();
    }
}