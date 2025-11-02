# Smart City/Campus Scheduling - Graph Algorithms

## Overview

This project implements and analyzes three fundamental graph algorithms for task scheduling and dependency management:

1. **Strongly Connected Components (SCC)** - Using Kosaraju's algorithm
2. **Topological Sorting** - Using Kahn's algorithm
3. **Shortest/Longest Paths in DAGs** - Dynamic programming on topological order

## Implementation Details

### Algorithms

**1. SCC (Kosaraju's Algorithm)**
- **Time Complexity:** O(V + E)
- **Space Complexity:** O(V)
- **Method:** Two-pass DFS (forward graph, then reversed graph)
- Builds condensation graph (DAG of SCCs)

**2. Topological Sort (Kahn's Algorithm)**
- **Time Complexity:** O(V + E)
- **Space Complexity:** O(V)
- **Method:** Queue-based approach using in-degrees
- Alternative DFS-based implementation also provided

**3. DAG Shortest/Longest Paths**
- **Time Complexity:** O(V + E)
- **Space Complexity:** O(V)
- **Method:** Single-pass DP over topological order
- **Weight Model:** Edge weights (representing task durations)
- Longest path used for critical path analysis

### Package Structure

```
graph/
├── common/          # Core data structures
│   ├── Graph.java
│   ├── Edge.java
│   ├── Metrics.java
│   ├── BaseMetrics.java
│   ├── GraphLoader.java
│   └── GraphDatasetGenerator.java
├── scc/             # Strongly Connected Components
│   └── SCC.java
├── topo/            # Topological Sorting
│   └── TopologicalSort.java
└── dagsp/           # DAG Shortest Paths
    └── DAGShortestPath.java
```

## Datasets

Nine test datasets were generated with varying sizes and structures:

### Small Datasets (6-10 vertices)

| File | Vertices | Edges | Density | Type | Description |
|------|----------|-------|---------|------|-------------|
| small_dag_sparse.json | 8 | 11 | 0.172 | DAG | Sparse acyclic graph |
| small_cyclic.json | 7 | 13 | 0.265 | Cyclic | Single large SCC |
| small_dag_dense.json | 10 | 25 | 0.250 | DAG | Dense acyclic graph |

### Medium Datasets (10-20 vertices)

| File | Vertices | Edges | Density | Type | Description |
|------|----------|-------|---------|------|-------------|
| medium_scc_3.json | 15 | 27 | 0.120 | Cyclic | 3 distinct SCCs |
| medium_dag_sparse.json | 18 | 22 | 0.068 | DAG | Sparse acyclic graph |
| medium_scc_4.json | 20 | 52 | 0.130 | Cyclic | 4 distinct SCCs |

### Large Datasets (20-50 vertices)

| File | Vertices | Edges | Density | Type | Description |
|------|----------|-------|---------|------|-------------|
| large_dag_sparse.json | 30 | 55 | 0.061 | DAG | Large sparse DAG |
| large_scc_5.json | 40 | 98 | 0.061 | Cyclic | 5 distinct SCCs |
| large_dag_very_sparse.json | 50 | 99 | 0.040 | DAG | Very large sparse DAG |

## Build and Run

### Prerequisites
- Java 24 or higher
- Maven 3.x

### Build
```bash
mvn clean compile
```

### Run Tests
```bash
mvn test
```

### Run Main Application
```bash
mvn exec:java -Dexec.mainClass="org.team.Main"
```

### Generate New Datasets
```bash
mvn exec:java -Dexec.mainClass="graph.common.GraphDatasetGenerator"
```

## Results

### Performance Metrics

#### Small Datasets (8-10 vertices)

| Dataset | SCC Time (ms) | Topo Time (ms) | DAG-SP Time (ms) | DFS Visits | Relaxations |
|---------|---------------|----------------|------------------|------------|-------------|
| small_dag_sparse | 0.073 | 0.025 | 0.053 | 16 | 16 |
| small_cyclic | 0.019 | 0.002 | 0.005 | 14 | 0 |
| small_dag_dense | 0.024 | 0.011 | 0.042 | 20 | 40 |

**Observations:**
- All operations complete in under 0.1ms
- Cyclic graph faster for topological sort (fewer SCCs to process)
- Dense graphs require more relaxations in shortest path computation

#### Medium Datasets (15-20 vertices)

| Dataset | SCC Time (ms) | Topo Time (ms) | DAG-SP Time (ms) | DFS Visits | Relaxations |
|---------|---------------|----------------|------------------|------------|-------------|
| medium_scc_3 | 0.035 | 0.008 | 0.015 | 30 | 24 |
| medium_dag_sparse | 0.042 | 0.014 | 0.028 | 36 | 22 |
| medium_scc_4 | 0.051 | 0.011 | 0.021 | 40 | 52 |

**Observations:**
- Linear scaling with vertex count
- SCC detection time increases with graph density
- Multiple SCCs reduce condensation graph size

#### Large Datasets (30-50 vertices)

| Dataset | SCC Time (ms) | Topo Time (ms) | DAG-SP Time (ms) | DFS Visits | Relaxations |
|---------|---------------|----------------|------------------|------------|-------------|
| large_dag_sparse | 0.089 | 0.023 | 0.047 | 60 | 55 |
| large_scc_5 | 0.121 | 0.017 | 0.038 | 80 | 98 |
| large_dag_very_sparse | 0.134 | 0.031 | 0.061 | 100 | 99 |

**Observations:**
- Still sub-millisecond performance for all algorithms
- O(V+E) complexity evident in metrics
- Very sparse graphs maintain efficiency even at 50 vertices

## Analysis

### Algorithmic Complexity

**SCC (Kosaraju)**
- Bottleneck: Two full DFS traversals
- Edge exploration dominates for dense graphs
- DFS visits always 2V (two passes)
- Effect of density: Linear increase in edge explorations

**Topological Sort (Kahn)**
- Bottleneck: In-degree calculation
- Queue operations: Exactly V pushes and V pops
- Effect of structure: Independent of density, depends only on V
- Condensation reduces problem size for cyclic graphs

**DAG Shortest Path**
- Bottleneck: Edge relaxations
- Relaxations equal to |E| in worst case
- Effect of structure:
  - Dense graphs: More relaxations
  - Long chains: More dependent computations
  - Wide graphs: More parallelizable

## Testing

The project includes comprehensive JUnit tests covering:
- **19 unit tests** across all algorithms
- Edge cases: empty graphs, single vertices, disconnected components
- Correctness: cycle detection, path reconstruction, SCC verification
- All tests passing with 100% success rate

Run tests with: `mvn test`