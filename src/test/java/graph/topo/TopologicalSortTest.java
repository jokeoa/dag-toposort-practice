package graph.topo;

import graph.common.Graph;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Topological Sort.
 */
class TopologicalSortTest {

    @Test
    void testSimpleDAG() {
        // Linear DAG: 0 -> 1 -> 2 -> 3
        Graph graph = new Graph(4);
        graph.addEdge(0, 1);
        graph.addEdge(1, 2);
        graph.addEdge(2, 3);

        TopologicalSort topo = new TopologicalSort(graph);
        List<Integer> order = topo.sort();

        assertEquals(4, order.size(), "Order should contain all 4 vertices");
        assertEquals(0, order.get(0), "First vertex should be 0");
        assertEquals(3, order.get(3), "Last vertex should be 3");
    }

    @Test
    void testDiamondDAG() {
        // Diamond: 0 -> {1,2} -> 3
        Graph graph = new Graph(4);
        graph.addEdge(0, 1);
        graph.addEdge(0, 2);
        graph.addEdge(1, 3);
        graph.addEdge(2, 3);

        TopologicalSort topo = new TopologicalSort(graph);
        List<Integer> order = topo.sort();

        assertEquals(4, order.size(), "Order should contain all vertices");
        assertEquals(0, order.get(0), "Source should be first");
        assertEquals(3, order.get(3), "Sink should be last");

        // Verify topological property: for edge u->v, u comes before v
        int pos0 = order.indexOf(0);
        int pos1 = order.indexOf(1);
        int pos2 = order.indexOf(2);
        int pos3 = order.indexOf(3);

        assertTrue(pos0 < pos1, "0 should come before 1");
        assertTrue(pos0 < pos2, "0 should come before 2");
        assertTrue(pos1 < pos3, "1 should come before 3");
        assertTrue(pos2 < pos3, "2 should come before 3");
    }

    @Test
    void testCyclicGraphThrows() {
        // Cyclic graph: 0 -> 1 -> 2 -> 0
        Graph graph = new Graph(3);
        graph.addEdge(0, 1);
        graph.addEdge(1, 2);
        graph.addEdge(2, 0);

        TopologicalSort topo = new TopologicalSort(graph);

        assertThrows(IllegalStateException.class, topo::sort,
            "Should throw exception for cyclic graph");
    }

    @Test
    void testSingleVertex() {
        Graph graph = new Graph(1);

        TopologicalSort topo = new TopologicalSort(graph);
        List<Integer> order = topo.sort();

        assertEquals(1, order.size());
        assertEquals(0, order.get(0));
    }

    @Test
    void testDisconnectedDAG() {
        // Two disconnected chains
        Graph graph = new Graph(6);
        graph.addEdge(0, 1);
        graph.addEdge(1, 2);
        graph.addEdge(3, 4);
        graph.addEdge(4, 5);

        TopologicalSort topo = new TopologicalSort(graph);
        List<Integer> order = topo.sort();

        assertEquals(6, order.size(), "Should contain all vertices");

        Set<Integer> vertices = new HashSet<>(order);
        assertEquals(6, vertices.size(), "All vertices should be unique");
    }

    @Test
    void testDFSVariant() {
        // Test DFS-based topological sort
        Graph graph = new Graph(4);
        graph.addEdge(0, 1);
        graph.addEdge(0, 2);
        graph.addEdge(1, 3);
        graph.addEdge(2, 3);

        TopologicalSort topo = new TopologicalSort(graph);
        List<Integer> order = topo.sortDFS();

        assertEquals(4, order.size());

        // Verify topological property
        int pos0 = order.indexOf(0);
        int pos1 = order.indexOf(1);
        int pos2 = order.indexOf(2);
        int pos3 = order.indexOf(3);

        assertTrue(pos0 < pos1);
        assertTrue(pos0 < pos2);
        assertTrue(pos1 < pos3);
        assertTrue(pos2 < pos3);
    }
}