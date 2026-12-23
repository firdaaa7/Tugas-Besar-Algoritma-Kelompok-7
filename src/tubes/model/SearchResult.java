package tubes.model;

public class SearchResult {

    private final String algorithmName;
    private final int target;
    private final int index;
    private final boolean found;
    private final long executionTimeNs;
    private final long comparisons;

    public SearchResult(String algorithmName, int target, int index, long executionTimeNs, long comparisons) {
        this.algorithmName = algorithmName;
        this.target = target;
        this.index = (index >= 0) ? index : -1;
        this.found = (this.index >= 0);
        this.executionTimeNs = executionTimeNs;
        this.comparisons = comparisons;
    }

    public String getAlgorithmName() {
        return algorithmName;
    }

    public int getTarget() {
        return target;
    }

    public int getIndex() {
        return index;
    }

    public boolean isFound() {
        return found;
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

    @Override
    public String toString() {
        String status = found ? ("DITEMUKAN di indeks " + index) : "TIDAK DITEMUKAN (-1)";
        return String.format(
                "%s | Target: %d | Status: %s | Waktu: %d ns (%.4f ms) | Perbandingan: %d",
                algorithmName,
                target,
                status,
                executionTimeNs,
                getExecutionTimeMs(),
                comparisons
        );
    }

    public static void main(String[] args) {
        SearchResult foundCase = new SearchResult("Interpolation Search", 250, 14, 3_500L, 4L);
        SearchResult notFoundCase = new SearchResult("Fibonacci Search", 401, -1, 4_200L, 12L);

        boolean foundOk = foundCase.isFound() && foundCase.getIndex() == 14 && foundCase.getTarget() == 250;
        boolean notFoundOk = !notFoundCase.isFound() && notFoundCase.getIndex() == -1 && notFoundCase.getTarget() == 401;

        System.out.println("Kasus ditemukan       : " + foundCase);
        System.out.println("Kasus tidak ditemukan : " + notFoundCase);
        System.out.println("\n=== Verifikasi Issue #9 (SearchResult) ===");
        System.out.println("Konsistensi ditemukan       : " + (foundOk ? "PASS" : "FAIL"));
        System.out.println("Konsistensi tidak ditemukan : " + (notFoundOk ? "PASS" : "FAIL"));
    }
}