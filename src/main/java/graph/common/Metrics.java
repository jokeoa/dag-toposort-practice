package graph.common;

/**
 * Common interface for tracking algorithm performance metrics.
 * Includes operation counters and timing information.
 */
public interface Metrics {
    /**
     * Start timing measurement.
     */
    void startTimer();

    /**
     * Stop timing measurement.
     */
    void stopTimer();

    /**
     * Get elapsed time in nanoseconds.
     * @return elapsed time in nanoseconds
     */
    long getElapsedNanos();

    /**
     * Get elapsed time in milliseconds.
     * @return elapsed time in milliseconds
     */
    double getElapsedMillis();

    /**
     * Increment operation counter.
     * @param counterName name of the counter
     */
    void incrementCounter(String counterName);

    /**
     * Get counter value.
     * @param counterName name of the counter
     * @return counter value
     */
    long getCounter(String counterName);

    /**
     * Reset all metrics.
     */
    void reset();

    /**
     * Get formatted metrics report.
     * @return metrics report as string
     */
    String getReport();
}