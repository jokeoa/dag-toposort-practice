package graph.common;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.FileWriter;
import java.io.IOException;
import java.util.*;

/**
 * Generates test datasets for graph algorithms.
 */
public class GraphDatasetGenerator {

    private final Random random;

    public GraphDatasetGenerator(long seed) {
        this.random = new Random(seed);
    }

    /**
     * Generate a random DAG (Directed Acyclic Graph).
     * @param numVertices number of vertices
     * @param density edge density (0.0 to 1.0)
     * @return generated graph
     */
    public Graph generateDAG(int numVertices, double density) {
        Graph graph = new Graph(numVertices);

        // Generate edges only from lower to higher indices (ensures acyclic)
        for (int i = 0; i < numVertices; i++) {
            for (int j = i + 1; j < numVertices; j++) {
                if (random.nextDouble() < density) {
                    int weight = random.nextInt(10) + 1;
                    graph.addEdge(i, j, weight);
                }
            }
        }

        return graph;
    }

    /**
     * Generate a graph with strongly connected components.
     * @param numVertices number of vertices
     * @param numSCCs number of SCCs to create
     * @param density edge density within SCCs
     * @return generated graph
     */
    public Graph generateGraphWithSCCs(int numVertices, int numSCCs, double density) {
        Graph graph = new Graph(numVertices);

        // Divide vertices into SCCs
        int verticesPerSCC = numVertices / numSCCs;
        List<List<Integer>> sccs = new ArrayList<>();

        for (int i = 0; i < numSCCs; i++) {
            List<Integer> scc = new ArrayList<>();
            int start = i * verticesPerSCC;
            int end = (i == numSCCs - 1) ? numVertices : (i + 1) * verticesPerSCC;

            for (int j = start; j < end; j++) {
                scc.add(j);
            }
            sccs.add(scc);
        }

        // Create cycles within each SCC
        for (List<Integer> scc : sccs) {
            if (scc.size() > 1) {
                // Create a cycle
                for (int i = 0; i < scc.size(); i++) {
                    int from = scc.get(i);
                    int to = scc.get((i + 1) % scc.size());
                    int weight = random.nextInt(10) + 1;
                    graph.addEdge(from, to, weight);
                }

                // Add additional edges within SCC based on density
                for (int i = 0; i < scc.size(); i++) {
                    for (int j = 0; j < scc.size(); j++) {
                        if (i != j && random.nextDouble() < density) {
                            int weight = random.nextInt(10) + 1;
                            graph.addEdge(scc.get(i), scc.get(j), weight);
                        }
                    }
                }
            }
        }

        // Add edges between SCCs (DAG structure)
        for (int i = 0; i < numSCCs; i++) {
            for (int j = i + 1; j < numSCCs; j++) {
                if (random.nextDouble() < 0.3) {
                    int from = sccs.get(i).get(random.nextInt(sccs.get(i).size()));
                    int to = sccs.get(j).get(random.nextInt(sccs.get(j).size()));
                    int weight = random.nextInt(10) + 1;
                    graph.addEdge(from, to, weight);
                }
            }
        }

        return graph;
    }

    /**
     * Generate a simple cyclic graph.
     * @param numVertices number of vertices
     * @param density edge density
     * @return generated graph
     */
    public Graph generateCyclicGraph(int numVertices, double density) {
        Graph graph = new Graph(numVertices);

        // Create at least one cycle
        for (int i = 0; i < numVertices; i++) {
            int to = (i + 1) % numVertices;
            int weight = random.nextInt(10) + 1;
            graph.addEdge(i, to, weight);
        }

        // Add random edges
        for (int i = 0; i < numVertices; i++) {
            for (int j = 0; j < numVertices; j++) {
                if (i != j && random.nextDouble() < density) {
                    int weight = random.nextInt(10) + 1;
                    graph.addEdge(i, j, weight);
                }
            }
        }

        return graph;
    }

    /**
     * Save graph to JSON file.
     * @param graph graph to save
     * @param filename output filename
     * @param description graph description
     * @throws IOException if file cannot be written
     */
    public void saveToJSON(Graph graph, String filename, String description) throws IOException {
        GraphData data = new GraphData();
        data.description = description;
        data.numVertices = graph.getNumVertices();
        data.numEdges = graph.getNumEdges();
        data.vertices = new ArrayList<>();
        data.edges = new ArrayList<>();

        for (int i = 0; i < graph.getNumVertices(); i++) {
            data.vertices.add(graph.getVertexName(i));
        }

        for (int i = 0; i < graph.getNumVertices(); i++) {
            for (Edge edge : graph.getAdjacentEdges(i)) {
                EdgeData edgeData = new EdgeData();
                edgeData.from = graph.getVertexName(i);
                edgeData.to = graph.getVertexName(edge.to);
                edgeData.weight = edge.weight;
                data.edges.add(edgeData);
            }
        }

        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        try (FileWriter writer = new FileWriter(filename)) {
            gson.toJson(data, writer);
        }
    }

    /**
     * Data structure for JSON serialization.
     */
    private static class GraphData {
        String description;
        int numVertices;
        int numEdges;
        List<String> vertices;
        List<EdgeData> edges;
    }

    private static class EdgeData {
        String from;
        String to;
        int weight;
    }

    /**
     * Main method to generate all datasets.
     */
    public static void main(String[] args) throws IOException {
        GraphDatasetGenerator generator = new GraphDatasetGenerator(42);

        // Small datasets (6-10 vertices)
        System.out.println("Generating small datasets...");

        Graph small1 = generator.generateDAG(8, 0.3);
        generator.saveToJSON(small1, "data/small_dag_sparse.json",
            "Small DAG, 8 vertices, sparse (density=0.3)");

        Graph small2 = generator.generateCyclicGraph(7, 0.25);
        generator.saveToJSON(small2, "data/small_cyclic.json",
            "Small cyclic graph, 7 vertices, 1-2 cycles");

        Graph small3 = generator.generateDAG(10, 0.5);
        generator.saveToJSON(small3, "data/small_dag_dense.json",
            "Small DAG, 10 vertices, dense (density=0.5)");

        // Medium datasets (10-20 vertices)
        System.out.println("Generating medium datasets...");

        Graph medium1 = generator.generateGraphWithSCCs(15, 3, 0.3);
        generator.saveToJSON(medium1, "data/medium_scc_3.json",
            "Medium graph, 15 vertices, 3 SCCs");

        Graph medium2 = generator.generateDAG(18, 0.2);
        generator.saveToJSON(medium2, "data/medium_dag_sparse.json",
            "Medium DAG, 18 vertices, sparse");

        Graph medium3 = generator.generateGraphWithSCCs(20, 4, 0.4);
        generator.saveToJSON(medium3, "data/medium_scc_4.json",
            "Medium graph, 20 vertices, 4 SCCs");

        // Large datasets (20-50 vertices)
        System.out.println("Generating large datasets...");

        Graph large1 = generator.generateDAG(30, 0.15);
        generator.saveToJSON(large1, "data/large_dag_sparse.json",
            "Large DAG, 30 vertices, sparse");

        Graph large2 = generator.generateGraphWithSCCs(40, 5, 0.25);
        generator.saveToJSON(large2, "data/large_scc_5.json",
            "Large graph, 40 vertices, 5 SCCs");

        Graph large3 = generator.generateDAG(50, 0.1);
        generator.saveToJSON(large3, "data/large_dag_very_sparse.json",
            "Large DAG, 50 vertices, very sparse");

        System.out.println("All datasets generated successfully!");
    }
}