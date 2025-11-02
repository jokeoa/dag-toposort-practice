package graph.common;

import java.util.HashMap;
import java.util.Map;

/**
 * Base implementation of Metrics interface.
 */
public class BaseMetrics implements Metrics {
    private long startTime;
    private long endTime;
    private final Map<String, Long> counters;

    public BaseMetrics() {
        this.counters = new HashMap<>();
    }

    @Override
    public void startTimer() {
        this.startTime = System.nanoTime();
    }

    @Override
    public void stopTimer() {
        this.endTime = System.nanoTime();
    }

    @Override
    public long getElapsedNanos() {
        return endTime - startTime;
    }

    @Override
    public double getElapsedMillis() {
        return getElapsedNanos() / 1_000_000.0;
    }

    @Override
    public void incrementCounter(String counterName) {
        counters.put(counterName, counters.getOrDefault(counterName, 0L) + 1);
    }

    @Override
    public long getCounter(String counterName) {
        return counters.getOrDefault(counterName, 0L);
    }

    @Override
    public void reset() {
        startTime = 0;
        endTime = 0;
        counters.clear();
    }

    @Override
    public String getReport() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Time: %.3f ms%n", getElapsedMillis()));
        sb.append("Counters:\n");
        counters.forEach((key, value) ->
            sb.append(String.format("  %s: %d%n", key, value)));
        return sb.toString();
    }
}