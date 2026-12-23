package tubes.model;

/**
 * Model hasil eksekusi algoritma sorting.
 * Digunakan bersama oleh InsertionSort, ShellSort, SelfTest, BenchmarkRunner, dan Main.
 */
public class SortResult {

    private final String algorithmName;
    private final long executionTimeNs;
    private final long comparisons;
    private final boolean sortedValid;
    private final int[] sortedData;

    public SortResult(String algorithmName, long executionTimeNs, long comparisons, boolean sortedValid) {
        this(algorithmName, executionTimeNs, comparisons, sortedValid, null);
    }

    public SortResult(String algorithmName, long executionTimeNs, long comparisons, boolean sortedValid, int[] sortedData) {
        this.algorithmName = algorithmName;
        this.executionTimeNs = executionTimeNs;
        this.comparisons = comparisons;
        this.sortedValid = sortedValid;
        this.sortedData = sortedData;
    }

    public String getAlgorithmName() {
        return algorithmName;
    }

    public long getExecutionTimeNs() {
        return executionTimeNs;
    }

    public double getExecutionTimeMs() {
        return executionTimeNs / 1_000_000.0;
    }

    public long getComparisons() {
        return comparisons;
    }

    public boolean isSortedValid() {
        return sortedValid;
    }

    public int[] getSortedData() {
        return sortedData;
    }

    @Override
    public String toString() {
        return String.format(
                "%s | Waktu: %d ns (%.4f ms) | Perbandingan: %d | Valid: %s",
                algorithmName,
                executionTimeNs,
                getExecutionTimeMs(),
                comparisons,
                sortedValid ? "PASS" : "FAIL"
        );
    }
}