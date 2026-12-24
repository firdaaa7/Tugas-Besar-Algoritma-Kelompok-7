package tubes.benchmark;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import tubes.data.DataGenerator;
import tubes.model.BenchmarkResult;
import tubes.model.SearchResult;
import tubes.model.SortResult;
import tubes.searching.FibonacciSearch;
import tubes.searching.InterpolationSearch;
import tubes.sorting.InsertionSort;
import tubes.sorting.ShellSort;
import tubes.util.ArrayUtils;

/**
 * Mesin benchmark terpadu untuk mengukur waktu eksekusi (nanodetik & milidetik)
 * dan jumlah perbandingan pada:
 * - 24 kombinasi Sorting (2 algoritma x 4 ukuran x 3 kondisi data)
 * - 32 kombinasi Searching (2 algoritma x 4 ukuran x 4 skenario target)
 *
 * Menggunakan fase warm-up sebelum pengukuran agar pengaruh inisialisasi JIT JVM
 * diminimalkan dan hasil antar algoritma lebih konsisten.
 */
public class BenchmarkRunner {

    public static final int DEFAULT_WARMUP_RUNS = 2;
    public static final int DEFAULT_MEASURED_RUNS = 5;

    private final int warmupRuns;
    private final int measuredRuns;

    public BenchmarkRunner() {
        this(DEFAULT_WARMUP_RUNS, DEFAULT_MEASURED_RUNS);
    }

    public BenchmarkRunner(int warmupRuns, int measuredRuns) {
        if (warmupRuns < 0 || measuredRuns <= 0) {
            throw new IllegalArgumentException("warmupRuns harus >= 0 dan measuredRuns harus > 0.");
        }
        this.warmupRuns = warmupRuns;
        this.measuredRuns = measuredRuns;
    }

    /**
     * Menjalankan seluruh 24 skenario benchmark Sorting.
     */
    public List<BenchmarkResult> runSortingBenchmarks() {
        List<BenchmarkResult> results = new ArrayList<>();
        int[] master = DataGenerator.generateMasterDataset();

        for (int size : DataGenerator.STANDARD_SIZES) {
            int[] randomData = DataGenerator.getSubset(master, size);
            int[] ascendingData = ShellSort.sort(randomData).getSortedData();
            int[] descendingData = ArrayUtils.reverseCopy(ascendingData);

            String[] scenarios = {"Random", "Ascending", "Descending"};
            int[][] datasets = {randomData, ascendingData, descendingData};

            for (int i = 0; i < scenarios.length; i++) {
                results.add(measureSorting(InsertionSort.ALGORITHM_NAME, datasets[i], size, scenarios[i]));
                results.add(measureSorting(ShellSort.ALGORITHM_NAME, datasets[i], size, scenarios[i]));
            }
        }
        return results;
    }

    /**
     * Menjalankan seluruh 32 skenario benchmark Searching pada data terurut ascending.
     */
    public List<BenchmarkResult> runSearchingBenchmarks() {
        List<BenchmarkResult> results = new ArrayList<>();
        int[] master = DataGenerator.generateMasterDataset();

        for (int size : DataGenerator.STANDARD_SIZES) {
            int[] sortedData = ShellSort.sort(DataGenerator.getSubset(master, size)).getSortedData();

            String[] scenarios = {
                    "Target Awal",
                    "Target Tengah",
                    "Target Akhir",
                    "Target Tidak Ada (401)"
            };
            int[] targets = {
                    sortedData[0],
                    sortedData[size / 2],
                    sortedData[size - 1],
                    401
            };
            boolean[] expectedFound = {true, true, true, false};

            for (int i = 0; i < scenarios.length; i++) {
                results.add(measureSearching(
                        InterpolationSearch.ALGORITHM_NAME,
                        sortedData,
                        size,
                        scenarios[i],
                        targets[i],
                        expectedFound[i]
                ));
                results.add(measureSearching(
                        FibonacciSearch.ALGORITHM_NAME,
                        sortedData,
                        size,
                        scenarios[i],
                        targets[i],
                        expectedFound[i]
                ));
            }
        }
        return results;
    }

    /**
     * Menjalankan seluruh 56 skenario benchmark (24 Sorting + 32 Searching).
     */
    public List<BenchmarkResult> runAllBenchmarks() {
        List<BenchmarkResult> allResults = new ArrayList<>();
        allResults.addAll(runSortingBenchmarks());
        allResults.addAll(runSearchingBenchmarks());
        return allResults;
    }

    private BenchmarkResult measureSorting(String algorithmName, int[] input, int size, String scenario) {
        // Fase warm-up (tidak dihitung ke statistik)
        for (int w = 0; w < warmupRuns; w++) {
            executeSort(algorithmName, input);
        }

        long totalTimeNs = 0L;
        long minTimeNs = Long.MAX_VALUE;
        long maxTimeNs = Long.MIN_VALUE;
        long totalComparisons = 0L;
        boolean allValid = true;

        for (int r = 0; r < measuredRuns; r++) {
            SortResult res = executeSort(algorithmName, input);
            long t = res.getExecutionTimeNs();
            totalTimeNs += t;
            if (t < minTimeNs) {
                minTimeNs = t;
            }
            if (t > maxTimeNs) {
                maxTimeNs = t;
            }
            totalComparisons += res.getComparisons();

            if (!res.isSortedValid() || !ArrayUtils.hasSameElements(input, res.getSortedData())) {
                allValid = false;
            }
        }

        double avgTimeNs = (double) totalTimeNs / measuredRuns;
        double avgComparisons = (double) totalComparisons / measuredRuns;

        return new BenchmarkResult(
                "Sorting",
                algorithmName,
                size,
                scenario,
                measuredRuns,
                avgTimeNs,
                minTimeNs,
                maxTimeNs,
                avgComparisons,
                allValid
        );
    }

    private BenchmarkResult measureSearching(
            String algorithmName,
            int[] sortedData,
            int size,
            String scenario,
            int target,
            boolean shouldFind
    ) {
        // Fase warm-up (tidak dihitung ke statistik)
        for (int w = 0; w < warmupRuns; w++) {
            executeSearch(algorithmName, sortedData, target);
        }

        long totalTimeNs = 0L;
        long minTimeNs = Long.MAX_VALUE;
        long maxTimeNs = Long.MIN_VALUE;
        long totalComparisons = 0L;
        boolean allValid = true;

        for (int r = 0; r < measuredRuns; r++) {
            SearchResult res = executeSearch(algorithmName, sortedData, target);
            long t = res.getExecutionTimeNs();
            totalTimeNs += t;
            if (t < minTimeNs) {
                minTimeNs = t;
            }
            if (t > maxTimeNs) {
                maxTimeNs = t;
            }
            totalComparisons += res.getComparisons();

            boolean runValid = shouldFind
                    ? (res.isFound() && res.getIndex() >= 0 && sortedData[res.getIndex()] == target)
                    : (!res.isFound() && res.getIndex() == -1);
            if (!runValid) {
                allValid = false;
            }
        }

        double avgTimeNs = (double) totalTimeNs / measuredRuns;
        double avgComparisons = (double) totalComparisons / measuredRuns;

        return new BenchmarkResult(
                "Searching",
                algorithmName,
                size,
                scenario,
                measuredRuns,
                avgTimeNs,
                minTimeNs,
                maxTimeNs,
                avgComparisons,
                allValid
        );
    }

    private SortResult executeSort(String algorithmName, int[] input) {
        if (InsertionSort.ALGORITHM_NAME.equals(algorithmName)) {
            return InsertionSort.sort(input);
        }
        if (ShellSort.ALGORITHM_NAME.equals(algorithmName)) {
            return ShellSort.sort(input);
        }
        throw new IllegalArgumentException("Algoritma sorting tidak dikenal: " + algorithmName);
    }

    private SearchResult executeSearch(String algorithmName, int[] sortedData, int target) {
        if (InterpolationSearch.ALGORITHM_NAME.equals(algorithmName)) {
            return InterpolationSearch.search(sortedData, target);
        }
        if (FibonacciSearch.ALGORITHM_NAME.equals(algorithmName)) {
            return FibonacciSearch.search(sortedData, target);
        }
        throw new IllegalArgumentException("Algoritma searching tidak dikenal: " + algorithmName);
    }

    /**
     * Menampilkan daftar hasil benchmark dalam format tabel rapi di konsol.
     */
    public static void printTable(String title, List<BenchmarkResult> results) {
        System.out.println("\n===============================================================================================================");
        System.out.println(" " + title);
        System.out.println("===============================================================================================================");
        System.out.printf("%-20s | %-6s | %-24s | %12s | %10s | %12s | %-5s%n",
                "Algoritma", "Ukuran", "Skenario", "Avg (ns)", "Avg (ms)", "Perbandingan", "Valid");
        System.out.println("---------------------------------------------------------------------------------------------------------------");
        for (BenchmarkResult r : results) {
            System.out.printf(
                    Locale.US,
                    "%-20s | %-6d | %-24s | %12.1f | %10.4f | %12.1f | %-5s%n",
                    r.getAlgorithmName(),
                    r.getDatasetSize(),
                    r.getScenario(),
                    r.getAvgTimeNs(),
                    r.getAvgTimeMs(),
                    r.getAvgComparisons(),
                    r.isValid() ? "PASS" : "FAIL"
            );
        }
        System.out.println("===============================================================================================================");
    }

    /**
     * Pengujian mandiri untuk memverifikasi Acceptance Criteria Issue #12.
     */
    public static void main(String[] args) {
        BenchmarkRunner runner = new BenchmarkRunner();
        List<BenchmarkResult> sortingResults = runner.runSortingBenchmarks();
        List<BenchmarkResult> searchingResults = runner.runSearchingBenchmarks();

        printTable("HASIL BENCHMARK SORTING (Warm-up: " + DEFAULT_WARMUP_RUNS + ", Measured: " + DEFAULT_MEASURED_RUNS + ")", sortingResults);
        printTable("HASIL BENCHMARK SEARCHING (Warm-up: " + DEFAULT_WARMUP_RUNS + ", Measured: " + DEFAULT_MEASURED_RUNS + ")", searchingResults);

        boolean sortingCountOk = (sortingResults.size() == 24);
        boolean searchingCountOk = (searchingResults.size() == 32);

        boolean allValid = true;
        boolean metricsPositive = true;
        for (BenchmarkResult r : sortingResults) {
            if (!r.isValid()) {
                allValid = false;
            }
            if (r.getAvgTimeNs() < 0 || r.getAvgComparisons() <= 0) {
                metricsPositive = false;
            }
        }
        for (BenchmarkResult r : searchingResults) {
            if (!r.isValid()) {
                allValid = false;
            }
            if (r.getAvgTimeNs() < 0 || r.getAvgComparisons() <= 0) {
                metricsPositive = false;
            }
        }

        System.out.println("\n=== Verifikasi Issue #12 (BenchmarkRunner & BenchmarkResult) ===");
        System.out.println("Jumlah skenario Sorting = 24       : " + (sortingCountOk ? "PASS" : "FAIL"));
        System.out.println("Jumlah skenario Searching = 32     : " + (searchingCountOk ? "PASS" : "FAIL"));
        System.out.println("Seluruh 56 skenario valid          : " + (allValid ? "PASS" : "FAIL"));
        System.out.println("Metrik waktu & perbandingan normal : " + (metricsPositive ? "PASS" : "FAIL"));
    }
}