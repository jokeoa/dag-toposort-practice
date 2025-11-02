package org.team;

import graph.common.Graph;
import graph.common.GraphLoader;
import graph.dagsp.DAGShortestPath;
import graph.scc.SCC;
import graph.topo.TopologicalSort;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Main application demonstrating SCC, Topological Sort, and DAG Shortest Path algorithms.
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("=".repeat(80));
        System.out.println("Smart City/Campus Scheduling - Graph Algorithms Demo");
        System.out.println("=".repeat(80));
        System.out.println();

        String[] datasets = {
            "data/small_dag_sparse.json",
            "data/small_cyclic.json",
            "data/small_dag_dense.json",
            "data/medium_scc_3.json",
            "data/medium_dag_sparse.json",
            "data/medium_scc_4.json",
            "data/large_dag_sparse.json",
            "data/large_scc_5.json",
            "data/large_dag_very_sparse.json"
        };

        for (String dataset : datasets) {
            try {
                processDataset(dataset);
            } catch (Exception e) {
                System.err.println("Error processing " + dataset + ": " + e.getMessage());
            }
        }

        System.out.println("\n" + "=".repeat(80));
        System.out.println("All datasets processed successfully!");
        System.out.println("=".repeat(80));
    }

    private static void processDataset(String filename) throws IOException {
        System.out.println("\n" + "=".repeat(80));
        System.out.println("Processing: " + filename);
        System.out.println("=".repeat(80));

        GraphLoader.GraphData data = GraphLoader.loadFromJSON(filename);
        Graph graph = GraphLoader.toGraph(data);

        System.out.println("\nDataset Info:");
        System.out.println("  Description: " + data.description);
        System.out.println("  Vertices: " + data.numVertices);
        System.out.println("  Edges: " + data.numEdges);
        System.out.println("  Density: " + String.format("%.3f", (double) data.numEdges / (data.numVertices * data.numVertices)));

        runSCC(graph);
        runTopologicalSort(graph);
        runDAGShortestPath(graph);
    }

    private static void runSCC(Graph graph) {
        System.out.println("\n" + "-".repeat(80));
        System.out.println("1. Strongly Connected Components (Kosaraju)");
        System.out.println("-".repeat(80));

        SCC scc = new SCC(graph);
        List<List<Integer>> components = scc.findSCCs();

        System.out.println("Number of SCCs: " + components.size());
        System.out.println("\nComponents:");
        for (int i = 0; i < components.size(); i++) {
            List<Integer> comp = components.get(i);
            List<String> names = new ArrayList<>();
            for (int v : comp) {
                names.add(graph.getVertexName(v));
            }
            System.out.println("  SCC " + i + " (size " + comp.size() + "): " + String.join(", ", names));
        }

        Graph condensation = scc.buildCondensationGraph();
        System.out.println("\nCondensation Graph:");
        System.out.println("  Vertices (SCCs): " + condensation.getNumVertices());
        System.out.println("  Edges: " + condensation.getNumEdges());

        System.out.println("\nMetrics:");
        System.out.println("  " + scc.getMetrics().getReport().replace("\n", "\n  "));
    }

    private static void runTopologicalSort(Graph graph) {
        System.out.println("\n" + "-".repeat(80));
        System.out.println("2. Topological Sort (Kahn)");
        System.out.println("-".repeat(80));

        SCC scc = new SCC(graph);
        scc.findSCCs();
        Graph condensation = scc.buildCondensationGraph();

        TopologicalSort topo = new TopologicalSort(condensation);

        try {
            List<Integer> order = topo.sort();

            System.out.println("Topological Order of SCCs:");
            List<String> names = new ArrayList<>();
            for (int v : order) {
                names.add("SCC" + v);
            }
            System.out.println("  " + String.join(" -> ", names));

            System.out.println("\nDerived Order of Original Tasks:");
            List<String> taskNames = new ArrayList<>();
            for (int sccId : order) {
                for (int vertex : scc.getComponents().get(sccId)) {
                    taskNames.add(graph.getVertexName(vertex));
                }
            }
            System.out.println("  " + String.join(" -> ", taskNames));

            System.out.println("\nMetrics:");
            System.out.println("  " + topo.getMetrics().getReport().replace("\n", "\n  "));

        } catch (IllegalStateException e) {
            System.out.println("Cannot compute topological sort: " + e.getMessage());
        }
    }

    private static void runDAGShortestPath(Graph graph) {
        System.out.println("\n" + "-".repeat(80));
        System.out.println("3. DAG Shortest/Longest Paths");
        System.out.println("-".repeat(80));

        SCC scc = new SCC(graph);
        List<List<Integer>> components = scc.findSCCs();

        if (components.size() == graph.getNumVertices()) {
            System.out.println("Graph is a DAG - running shortest/longest path algorithms\n");

            DAGShortestPath sp = new DAGShortestPath(graph);

            System.out.println("Shortest Paths from source (V0):");
            int[] shortestDistances = sp.findShortestPaths(0);

            for (int i = 0; i < Math.min(5, shortestDistances.length); i++) {
                if (shortestDistances[i] != Integer.MAX_VALUE) {
                    System.out.println("  " + graph.getVertexName(i) + ": distance=" + shortestDistances[i] +
                        ", path=" + pathToString(sp.reconstructPath(i), graph));
                } else {
                    System.out.println("  " + graph.getVertexName(i) + ": unreachable");
                }
            }
            if (shortestDistances.length > 5) {
                System.out.println("  ... (" + (shortestDistances.length - 5) + " more vertices)");
            }

            System.out.println("\nShortest Path Metrics:");
            System.out.println("  " + sp.getMetrics().getReport().replace("\n", "\n  "));

            System.out.println("\nCritical Path (Longest Path):");
            DAGShortestPath.CriticalPathResult critical = sp.findCriticalPath();

            System.out.println("  Length: " + critical.length);
            System.out.println("  Path: " + pathToString(critical.path, graph));

            System.out.println("\nCritical Path Metrics:");
            System.out.println("  " + sp.getMetrics().getReport().replace("\n", "\n  "));

        } else {
            System.out.println("Graph contains cycles - using condensation DAG\n");

            Graph condensation = scc.buildCondensationGraph();
            DAGShortestPath sp = new DAGShortestPath(condensation);

            System.out.println("Critical Path on Condensation Graph:");
            DAGShortestPath.CriticalPathResult critical = sp.findCriticalPath();

            System.out.println("  Length: " + critical.length);
            List<String> sccNames = new ArrayList<>();
            for (int sccId : critical.path) {
                sccNames.add("SCC" + sccId);
            }
            System.out.println("  Path: " + String.join(" -> ", sccNames));

            System.out.println("\nMetrics:");
            System.out.println("  " + sp.getMetrics().getReport().replace("\n", "\n  "));
        }
    }

    private static String pathToString(List<Integer> path, Graph graph) {
        if (path.isEmpty()) {
            return "[]";
        }
        List<String> names = new ArrayList<>();
        for (int v : path) {
            names.add(graph.getVertexName(v));
        }
        return String.join(" -> ", names);
    }
}