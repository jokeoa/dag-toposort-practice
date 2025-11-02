package graph.dagsp;

import graph.common.Graph;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for DAG Shortest Path algorithms.
 */
class DAGShortestPathTest {

    @Test
    void testShortestPathSimple() {
        // Linear DAG: 0 --(1)-> 1 --(2)-> 2 --(3)-> 3
        Graph graph = new Graph(4);
        graph.addEdge(0, 1, 1);
        graph.addEdge(1, 2, 2);
        graph.addEdge(2, 3, 3);

        DAGShortestPath sp = new DAGShortestPath(graph);
        int[] distances = sp.findShortestPaths(0);

        assertEquals(0, distances[0], "Distance to source should be 0");
        assertEquals(1, distances[1], "Distance to vertex 1");
        assertEquals(3, distances[2], "Distance to vertex 2");
        assertEquals(6, distances[3], "Distance to vertex 3");
    }

    @Test
    void testShortestPathDiamond() {
        // Diamond: 0 -> {1,2} -> 3
        Graph graph = new Graph(4);
        graph.addEdge(0, 1, 5);
        graph.addEdge(0, 2, 3);
        graph.addEdge(1, 3, 2);
        graph.addEdge(2, 3, 1);

        DAGShortestPath sp = new DAGShortestPath(graph);
        int[] distances = sp.findShortestPaths(0);

        assertEquals(0, distances[0]);
        assertEquals(5, distances[1]);
        assertEquals(3, distances[2]);
        assertEquals(4, distances[3], "Shortest path should be 0->2->3 = 4");
    }

    @Test
    void testLongestPathSimple() {
        // Linear DAG
        Graph graph = new Graph(4);
        graph.addEdge(0, 1, 2);
        graph.addEdge(1, 2, 3);
        graph.addEdge(2, 3, 1);

        DAGShortestPath sp = new DAGShortestPath(graph);
        int[] distances = sp.findLongestPaths(0);

        assertEquals(0, distances[0]);
        assertEquals(2, distances[1]);
        assertEquals(5, distances[2]);
        assertEquals(6, distances[3]);
    }

    @Test
    void testLongestPathDiamond() {
        // Diamond with different weights
        Graph graph = new Graph(4);
        graph.addEdge(0, 1, 5);
        graph.addEdge(0, 2, 3);
        graph.addEdge(1, 3, 2);
        graph.addEdge(2, 3, 1);

        DAGShortestPath sp = new DAGShortestPath(graph);
        int[] distances = sp.findLongestPaths(0);

        assertEquals(0, distances[0]);
        assertEquals(5, distances[1]);
        assertEquals(3, distances[2]);
        assertEquals(7, distances[3], "Longest path should be 0->1->3 = 7");
    }

    @Test
    void testCriticalPath() {
        // Graph with multiple paths
        Graph graph = new Graph(6);
        graph.addEdge(0, 1, 3);
        graph.addEdge(0, 2, 2);
        graph.addEdge(1, 3, 4);
        graph.addEdge(2, 3, 1);
        graph.addEdge(3, 4, 2);
        graph.addEdge(2, 5, 5);

        DAGShortestPath sp = new DAGShortestPath(graph);
        DAGShortestPath.CriticalPathResult result = sp.findCriticalPath();

        assertNotNull(result);
        assertTrue(result.length > 0, "Critical path length should be positive");
        assertFalse(result.path.isEmpty(), "Critical path should not be empty");
    }

    @Test
    void testPathReconstruction() {
        Graph graph = new Graph(4);
        graph.addEdge(0, 1, 1);
        graph.addEdge(1, 2, 1);
        graph.addEdge(2, 3, 1);

        DAGShortestPath sp = new DAGShortestPath(graph);
        sp.findShortestPaths(0);

        List<Integer> path = sp.reconstructPath(3);

        assertEquals(4, path.size());
        assertEquals(0, path.get(0));
        assertEquals(1, path.get(1));
        assertEquals(2, path.get(2));
        assertEquals(3, path.get(3));
    }

    @Test
    void testUnreachableVertex() {
        // Disconnected graph
        Graph graph = new Graph(4);
        graph.addEdge(0, 1, 1);
        graph.addEdge(2, 3, 1);

        DAGShortestPath sp = new DAGShortestPath(graph);
        int[] distances = sp.findShortestPaths(0);

        assertEquals(0, distances[0]);
        assertEquals(1, distances[1]);
        assertEquals(Integer.MAX_VALUE, distances[2], "Vertex 2 should be unreachable");
        assertEquals(Integer.MAX_VALUE, distances[3], "Vertex 3 should be unreachable");
    }
}