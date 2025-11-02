package graph.common;

import java.util.*;

/**
 * Directed graph representation using adjacency list.
 */
public class Graph {
    private final int numVertices;
    private final List<List<Edge>> adjacencyList;
    private final Map<String, Integer> vertexIdMap;
    private final Map<Integer, String> vertexNameMap;

    /**
     * Creates a graph with specified number of vertices.
     * @param numVertices number of vertices
     */
    public Graph(int numVertices) {
        this.numVertices = numVertices;
        this.adjacencyList = new ArrayList<>(numVertices);
        this.vertexIdMap = new HashMap<>();
        this.vertexNameMap = new HashMap<>();

        for (int i = 0; i < numVertices; i++) {
            adjacencyList.add(new ArrayList<>());
            String name = "V" + i;
            vertexIdMap.put(name, i);
            vertexNameMap.put(i, name);
        }
    }

    /**
     * Creates a graph with named vertices.
     * @param vertexNames list of vertex names
     */
    public Graph(List<String> vertexNames) {
        this.numVertices = vertexNames.size();
        this.adjacencyList = new ArrayList<>(numVertices);
        this.vertexIdMap = new HashMap<>();
        this.vertexNameMap = new HashMap<>();

        for (int i = 0; i < numVertices; i++) {
            adjacencyList.add(new ArrayList<>());
            String name = vertexNames.get(i);
            vertexIdMap.put(name, i);
            vertexNameMap.put(i, name);
        }
    }

    /**
     * Add a directed edge from source to destination.
     * @param from source vertex
     * @param to destination vertex
     */
    public void addEdge(int from, int to) {
        addEdge(from, to, 1);
    }

    /**
     * Add a weighted directed edge from source to destination.
     * @param from source vertex
     * @param to destination vertex
     * @param weight edge weight
     */
    public void addEdge(int from, int to, int weight) {
        adjacencyList.get(from).add(new Edge(to, weight));
    }

    /**
     * Add edge using vertex names.
     * @param fromName source vertex name
     * @param toName destination vertex name
     * @param weight edge weight
     */
    public void addEdge(String fromName, String toName, int weight) {
        Integer from = vertexIdMap.get(fromName);
        Integer to = vertexIdMap.get(toName);
        if (from == null || to == null) {
            throw new IllegalArgumentException("Vertex not found");
        }
        addEdge(from, to, weight);
    }

    /**
     * Get adjacent edges for a vertex.
     * @param vertex vertex id
     * @return list of adjacent edges
     */
    public List<Edge> getAdjacentEdges(int vertex) {
        return adjacencyList.get(vertex);
    }

    /**
     * Get number of vertices.
     * @return number of vertices
     */
    public int getNumVertices() {
        return numVertices;
    }

    /**
     * Get vertex name by id.
     * @param vertex vertex id
     * @return vertex name
     */
    public String getVertexName(int vertex) {
        return vertexNameMap.get(vertex);
    }

    /**
     * Get vertex id by name.
     * @param name vertex name
     * @return vertex id, or null if not found
     */
    public Integer getVertexId(String name) {
        return vertexIdMap.get(name);
    }

    /**
     * Get reverse graph (transpose).
     * @return reversed graph
     */
    public Graph getReverse() {
        Graph reversed = new Graph(numVertices);
        reversed.vertexIdMap.putAll(this.vertexIdMap);
        reversed.vertexNameMap.putAll(this.vertexNameMap);

        for (int i = 0; i < numVertices; i++) {
            for (Edge edge : adjacencyList.get(i)) {
                reversed.addEdge(edge.to, i, edge.weight);
            }
        }
        return reversed;
    }

    /**
     * Get number of edges.
     * @return total number of edges
     */
    public int getNumEdges() {
        int count = 0;
        for (List<Edge> edges : adjacencyList) {
            count += edges.size();
        }
        return count;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Graph: %d vertices, %d edges%n", numVertices, getNumEdges()));
        for (int i = 0; i < numVertices; i++) {
            sb.append(String.format("%s: ", getVertexName(i)));
            for (Edge edge : adjacencyList.get(i)) {
                sb.append(String.format("%s(%d) ", getVertexName(edge.to), edge.weight));
            }
            sb.append("\n");
        }
        return sb.toString();
    }
}