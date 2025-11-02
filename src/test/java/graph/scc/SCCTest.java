package graph.scc;

import graph.common.Graph;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for SCC algorithm.
 */
class SCCTest {

    @Test
    void testSimpleDAG() {
        // DAG with no cycles - each vertex is its own SCC
        Graph graph = new Graph(4);
        graph.addEdge(0, 1);
        graph.addEdge(1, 2);
        graph.addEdge(2, 3);

        SCC scc = new SCC(graph);
        List<List<Integer>> components = scc.findSCCs();

        assertEquals(4, components.size(), "DAG should have 4 SCCs");

        for (List<Integer> comp : components) {
            assertEquals(1, comp.size(), "Each SCC should have 1 vertex");
        }
    }

    @Test
    void testSingleCycle() {
        // Simple cycle: 0 -> 1 -> 2 -> 0
        Graph graph = new Graph(3);
        graph.addEdge(0, 1);
        graph.addEdge(1, 2);
        graph.addEdge(2, 0);

        SCC scc = new SCC(graph);
        List<List<Integer>> components = scc.findSCCs();

        assertEquals(1, components.size(), "Should have 1 SCC");
        assertEquals(3, components.get(0).size(), "SCC should contain all 3 vertices");
    }

    @Test
    void testMultipleSCCs() {
        // Two SCCs: {0,1,2} and {3,4}
        Graph graph = new Graph(5);
        // First SCC: 0 -> 1 -> 2 -> 0
        graph.addEdge(0, 1);
        graph.addEdge(1, 2);
        graph.addEdge(2, 0);

        // Second SCC: 3 -> 4 -> 3
        graph.addEdge(3, 4);
        graph.addEdge(4, 3);

        // Edge between SCCs
        graph.addEdge(2, 3);

        SCC scc = new SCC(graph);
        List<List<Integer>> components = scc.findSCCs();

        assertEquals(2, components.size(), "Should have 2 SCCs");

        boolean foundSize3 = false;
        boolean foundSize2 = false;

        for (List<Integer> comp : components) {
            if (comp.size() == 3) foundSize3 = true;
            if (comp.size() == 2) foundSize2 = true;
        }

        assertTrue(foundSize3, "Should have SCC of size 3");
        assertTrue(foundSize2, "Should have SCC of size 2");
    }

    @Test
    void testCondensationGraph() {
        // Graph with 2 SCCs
        Graph graph = new Graph(5);
        graph.addEdge(0, 1);
        graph.addEdge(1, 0);
        graph.addEdge(1, 2);
        graph.addEdge(2, 3);
        graph.addEdge(3, 4);
        graph.addEdge(4, 2);

        SCC scc = new SCC(graph);
        scc.findSCCs();
        Graph condensation = scc.buildCondensationGraph();

        assertNotNull(condensation, "Condensation graph should not be null");

        // Condensation should be a DAG
        assertTrue(condensation.getNumEdges() >= 1, "Condensation should have edges");
    }

    @Test
    void testSelfLoop() {
        // Graph with self-loop
        Graph graph = new Graph(3);
        graph.addEdge(0, 0);
        graph.addEdge(0, 1);
        graph.addEdge(1, 2);

        SCC scc = new SCC(graph);
        List<List<Integer>> components = scc.findSCCs();

        assertEquals(3, components.size(), "Should have 3 SCCs");
    }

    @Test
    void testDisconnectedGraph() {
        // Two disconnected components
        Graph graph = new Graph(4);
        graph.addEdge(0, 1);
        graph.addEdge(2, 3);

        SCC scc = new SCC(graph);
        List<List<Integer>> components = scc.findSCCs();

        assertEquals(4, components.size(), "Should have 4 SCCs");
    }
}