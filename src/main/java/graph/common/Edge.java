package graph.common;

/**
 * Represents a directed edge in a graph.
 */
public class Edge {
    public final int to;
    public final int weight;

    /**
     * Create an edge with weight.
     * @param to destination vertex
     * @param weight edge weight
     */
    public Edge(int to, int weight) {
        this.to = to;
        this.weight = weight;
    }

    /**
     * Create an unweighted edge (weight = 1).
     * @param to destination vertex
     */
    public Edge(int to) {
        this(to, 1);
    }

    @Override
    public String toString() {
        return String.format("Edge(to=%d, weight=%d)", to, weight);
    }
}