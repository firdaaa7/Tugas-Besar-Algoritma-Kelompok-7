package tubes.benchmark;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import tubes.model.BenchmarkResult;

/**
 * Mengekspor hasil benchmark Sorting dan Searching ke file CSV (UTF-8)
 * menggunakan Locale.US (pemisah desimal titik) agar aman dibaca Excel,
 * Google Sheets, maupun skrip pembuat grafik.
 */
public class CsvExporter {

    public static final String DEFAULT_OUTPUT_DIR = "results";
    public static final String SORTING_CSV = "benchmark_sorting.csv";
    public static final String SEARCHING_CSV = "benchmark_searching.csv";
    public static final String ALL_CSV = "benchmark_all.csv";

    public static final String CSV_HEADER =
            "category,algorithm,dataset_size,scenario,measured_runs,"
                    + "avg_time_ns,avg_time_ms,min_time_ns,max_time_ns,avg_comparisons,valid";

    /**
     * Mengekspor daftar BenchmarkResult ke satu file CSV.
     * Direktori tujuan akan dibuat otomatis jika belum ada.
     */
    public static Path exportToCsv(List<BenchmarkResult> results, Path outputFile) throws IOException {
        if (results == null) {
            throw new IllegalArgumentException("Daftar hasil benchmark tidak boleh null.");
        }
        if (outputFile == null) {
            throw new IllegalArgumentException("Path file tujuan tidak boleh null.");
        }

        Path parentDir = outputFile.getParent();
        if (parentDir != null && !Files.exists(parentDir)) {
            Files.createDirectories(parentDir);
        }

        try (BufferedWriter writer = Files.newBufferedWriter(outputFile, StandardCharsets.UTF_8)) {
            writer.write(CSV_HEADER);
            writer.newLine();

            for (BenchmarkResult r : results) {
                String line = String.format(
                        Locale.US,
                        "%s,%s,%d,%s,%d,%.2f,%.4f,%d,%d,%.2f,%s",
                        escapeCsv(r.getCategory()),
                        escapeCsv(r.getAlgorithmName()),
                        r.getDatasetSize(),
                        escapeCsv(r.getScenario()),
                        r.getMeasuredRuns(),
                        r.getAvgTimeNs(),
                        r.getAvgTimeMs(),
                        r.getMinTimeNs(),
                        r.getMaxTimeNs(),
                        r.getAvgComparisons(),
                        r.isValid() ? "PASS" : "FAIL"
                );
                writer.write(line);
                writer.newLine();
            }
        }
        return outputFile;
    }

    /**
     * Mengekspor 3 file CSV standar sekaligus (sorting, searching, dan gabungan)
     * ke direktori tujuan.
     */
    public static void exportStandardReports(
            List<BenchmarkResult> sortingResults,
            List<BenchmarkResult> searchingResults,
            Path outputDir
    ) throws IOException {
        List<BenchmarkResult> allResults = new ArrayList<>();
        allResults.addAll(sortingResults);
        allResults.addAll(searchingResults);

        exportToCsv(sortingResults, outputDir.resolve(SORTING_CSV));
        exportToCsv(searchingResults, outputDir.resolve(SEARCHING_CSV));
        exportToCsv(allResults, outputDir.resolve(ALL_CSV));
    }

    /**
     * Mengamankan teks jika mengandung koma, tanda kutip, atau baris baru.
     */
    private static String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        boolean needsQuotes = value.contains(",") || value.contains("\"")
                || value.contains("\n") || value.contains("\r");
        if (!needsQuotes) {
            return value;
        }
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    private static boolean verifyCsvFile(Path filePath, int expectedDataRows) throws IOException {
        if (!Files.exists(filePath)) {
            return false;
        }
        List<String> lines = Files.readAllLines(filePath, StandardCharsets.UTF_8);
        if (lines.size() != expectedDataRows + 1) {
            return false;
        }
        if (!CSV_HEADER.equals(lines.get(0))) {
            return false;
        }
        int expectedColumns = CSV_HEADER.split(",").length;
        for (int i = 1; i < lines.size(); i++) {
            String[] cols = lines.get(i).split(",");
            if (cols.length != expectedColumns) {
                return false;
            }
        }
        return true;
    }

    /**
     * Pengujian mandiri untuk memverifikasi Acceptance Criteria Issue #13
     * sekaligus menghasilkan file CSV nyata di folder results/.
     */
    public static void main(String[] args) {
        try {
            BenchmarkRunner runner = new BenchmarkRunner();
            List<BenchmarkResult> sortingResults = runner.runSortingBenchmarks();
            List<BenchmarkResult> searchingResults = runner.runSearchingBenchmarks();

            Path outDir = Paths.get(DEFAULT_OUTPUT_DIR);
            exportStandardReports(sortingResults, searchingResults, outDir);

            Path sortingPath = outDir.resolve(SORTING_CSV);
            Path searchingPath = outDir.resolve(SEARCHING_CSV);
            Path allPath = outDir.resolve(ALL_CSV);

            boolean sortingOk = verifyCsvFile(sortingPath, 24);
            boolean searchingOk = verifyCsvFile(searchingPath, 32);
            boolean allOk = verifyCsvFile(allPath, 56);

            System.out.println("=== File CSV Berhasil Dibuat ===");
            System.out.println("1. " + sortingPath.toAbsolutePath());
            System.out.println("2. " + searchingPath.toAbsolutePath());
            System.out.println("3. " + allPath.toAbsolutePath());

            System.out.println("\n=== Verifikasi Issue #13 (CsvExporter) ===");
            System.out.println("benchmark_sorting.csv   (1 header + 24 data, 11 kolom) : " + (sortingOk ? "PASS" : "FAIL"));
            System.out.println("benchmark_searching.csv (1 header + 32 data, 11 kolom) : " + (searchingOk ? "PASS" : "FAIL"));
            System.out.println("benchmark_all.csv       (1 header + 56 data, 11 kolom) : " + (allOk ? "PASS" : "FAIL"));
        } catch (IOException e) {
            System.err.println("Gagal mengekspor CSV: " + e.getMessage());
            System.exit(1);
        }
    }
}