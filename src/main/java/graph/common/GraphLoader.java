package graph.common;

import com.google.gson.Gson;

import java.io.FileReader;
import java.io.IOException;
import java.util.List;

/**
 * Loads graphs from JSON files.
 */
public class GraphLoader {

    /**
     * Load graph from JSON file.
     * @param filename path to JSON file
     * @return loaded graph
     * @throws IOException if file cannot be read
     */
    public static GraphData loadFromJSON(String filename) throws IOException {
        Gson gson = new Gson();
        try (FileReader reader = new FileReader(filename)) {
            return gson.fromJson(reader, GraphData.class);
        }
    }

    /**
     * Convert GraphData to Graph object.
     * @param data graph data from JSON
     * @return Graph object
     */
    public static Graph toGraph(GraphData data) {
        Graph graph = new Graph(data.vertices);

        for (EdgeData edge : data.edges) {
            graph.addEdge(edge.from, edge.to, edge.weight);
        }

        return graph;
    }

    /**
     * Data structure for JSON deserialization.
     */
    public static class GraphData {
        public String description;
        public int numVertices;
        public int numEdges;
        public List<String> vertices;
        public List<EdgeData> edges;
    }

    public static class EdgeData {
        public String from;
        public String to;
        public int weight;
    }
}