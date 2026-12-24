package tubes.model;

import java.util.Locale;

/**
 * Model satu baris hasil benchmark untuk satu kombinasi algoritma, ukuran dataset,
 * dan skenario pengujian (baik Sorting maupun Searching).
 */
public class BenchmarkResult {

    private final String category;       // "Sorting" atau "Searching"
    private final String algorithmName;
    private final int datasetSize;
    private final String scenario;       // Random/Ascending/Descending atau jenis target search
    private final int measuredRuns;
    private final double avgTimeNs;
    private final long minTimeNs;
    private final long maxTimeNs;
    private final double avgComparisons;
    private final boolean valid;

    public BenchmarkResult(
            String category,
            String algorithmName,
            int datasetSize,
            String scenario,
            int measuredRuns,
            double avgTimeNs,
            long minTimeNs,
            long maxTimeNs,
            double avgComparisons,
            boolean valid
    ) {
        this.category = category;
        this.algorithmName = algorithmName;
        this.datasetSize = datasetSize;
        this.scenario = scenario;
        this.measuredRuns = measuredRuns;
        this.avgTimeNs = avgTimeNs;
        this.minTimeNs = minTimeNs;
        this.maxTimeNs = maxTimeNs;
        this.avgComparisons = avgComparisons;
        this.valid = valid;
    }

    public String getCategory() {
        return category;
    }

    public String getAlgorithmName() {
        return algorithmName;
    }

    public int getDatasetSize() {
        return datasetSize;
    }

    public String getScenario() {
        return scenario;
    }

    public int getMeasuredRuns() {
        return measuredRuns;
    }

    public double getAvgTimeNs() {
        return avgTimeNs;
    }

    public double getAvgTimeMs() {
        return avgTimeNs / 1_000_000.0;
    }

    public long getMinTimeNs() {
        return minTimeNs;
    }

    public long getMaxTimeNs() {
        return maxTimeNs;
    }

    public double getAvgComparisons() {
        return avgComparisons;
    }

    public boolean isValid() {
        return valid;
    }

    @Override
    public String toString() {
        return String.format(
                Locale.US,
                "%-9s | %-20s | n=%-5d | %-26s | Avg: %10.2f ns (%8.4f ms) | Comp: %10.1f | %s",
                category,
                algorithmName,
                datasetSize,
                scenario,
                avgTimeNs,
                getAvgTimeMs(),
                avgComparisons,
                valid ? "PASS" : "FAIL"
        );
    }
}