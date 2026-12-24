package tubes;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import tubes.benchmark.BenchmarkRunner;
import tubes.benchmark.CsvExporter;
import tubes.data.DataGenerator;
import tubes.model.BenchmarkResult;
import tubes.model.SearchResult;
import tubes.model.SortResult;
import tubes.searching.FibonacciSearch;
import tubes.searching.InterpolationSearch;
import tubes.sorting.InsertionSort;
import tubes.sorting.ShellSort;
import tubes.test.SelfTest;
import tubes.util.ArrayUtils;

/**
 * Titik masuk utama (CLI Interaktif) proyek Tugas Besar Algoritma Kelompok 7.
 * Mengintegrasikan seluruh modul: DataGenerator, Sorting, Searching, SelfTest,
 * BenchmarkRunner, dan CsvExporter.
 */
public class Main {

    private static final Scanner SCANNER = new Scanner(System.in);
    private static final int[] MASTER_DATASET = DataGenerator.generateMasterDataset();

    public static void main(String[] args) {
        boolean running = true;

        while (running) {
            printMainMenu();
            int choice = readInt("Pilih menu (0-5): ", 0, 5);

            switch (choice) {
                case 1:
                    handleDatasetInfo();
                    break;
                case 2:
                    handleSortingDemo();
                    break;
                case 3:
                    handleSearchingDemo();
                    break;
                case 4:
                    handleSelfTest();
                    break;
                case 5:
                    handleFullBenchmark();
                    break;
                case 0:
                    running = false;
                    System.out.println("\nTerima kasih telah menggunakan aplikasi Tugas Besar Algoritma Kelompok 7.");
                    break;
                default:
                    System.out.println("Pilihan tidak valid.");
            }

            if (running) {
                System.out.print("\nTekan ENTER untuk kembali ke menu utama...");
                SCANNER.nextLine();
            }
        }
    }

    private static void printMainMenu() {
        System.out.println("\n==========================================================");
        System.out.println("   TUGAS BESAR ALGORITMA & PEMROGRAMAN - KELOMPOK 7       ");
        System.out.println("   Studi Kasus: Manajemen Nilai Mahasiswa (IPK x 100)     ");
        System.out.println("==========================================================");
        System.out.println("1. Lihat Informasi & Cuplikan Dataset (Seed 42)");
        System.out.println("2. Uji Perbandingan Sorting (Insertion Sort vs Shell Sort)");
        System.out.println("3. Uji Perbandingan Searching (Interpolation vs Fibonacci)");
        System.out.println("4. Jalankan Self-Test Terpadu (Validasi Seluruh Modul)");
        System.out.println("5. Jalankan Full Benchmark (56 Skenario) & Ekspor CSV");
        System.out.println("0. Keluar");
        System.out.println("----------------------------------------------------------");
    }

    private static void handleDatasetInfo() {
        System.out.println("\n--- Informasi Dataset ---");
        int size = chooseDatasetSize();
        int[] subset = DataGenerator.getSubset(MASTER_DATASET, size);
        DataGenerator.printDatasetInfo(subset, 15);
    }

    private static void handleSortingDemo() {
        System.out.println("\n--- Uji Perbandingan Sorting ---");
        int size = chooseDatasetSize();
        int[] randomData = DataGenerator.getSubset(MASTER_DATASET, size);

        System.out.println("Pilih kondisi awal data:");
        System.out.println("1. Random (Acak)");
        System.out.println("2. Ascending (Sudah Terurut Naik)");
        System.out.println("3. Descending (Terurut Terbalik)");
        int condChoice = readInt("Pilihan kondisi (1-3): ", 1, 3);

        int[] inputData;
        String conditionLabel;
        if (condChoice == 2) {
            inputData = ShellSort.sort(randomData).getSortedData();
            conditionLabel = "Ascending";
        } else if (condChoice == 3) {
            int[] asc = ShellSort.sort(randomData).getSortedData();
            inputData = ArrayUtils.reverseCopy(asc);
            conditionLabel = "Descending";
        } else {
            inputData = randomData;
            conditionLabel = "Random";
        }

        System.out.printf("%nMenjalankan sorting untuk n = %d (Kondisi: %s)...%n", size, conditionLabel);
        ArrayUtils.printPreview("Cuplikan Input ", inputData, 10);

        SortResult insertionRes = InsertionSort.sort(inputData);
        SortResult shellRes = ShellSort.sort(inputData);

        System.out.println("\n=== Hasil Perbandingan Sorting ===");
        System.out.println(insertionRes);
        System.out.println(shellRes);
        ArrayUtils.printPreview("Cuplikan Output", shellRes.getSortedData(), 10);

        if (insertionRes.getExecutionTimeNs() > 0 && shellRes.getExecutionTimeNs() > 0) {
            if (shellRes.getExecutionTimeNs() < insertionRes.getExecutionTimeNs()) {
                double ratio = (double) insertionRes.getExecutionTimeNs() / shellRes.getExecutionTimeNs();
                System.out.printf(Locale.US, "Ringkasan: Shell Sort ~%.2fx lebih cepat pada skenario ini.%n", ratio);
            } else {
                double ratio = (double) shellRes.getExecutionTimeNs() / insertionRes.getExecutionTimeNs();
                System.out.printf(Locale.US, "Ringkasan: Insertion Sort ~%.2fx lebih cepat pada skenario ini.%n", ratio);
            }
        }
    }

    private static void handleSearchingDemo() {
        System.out.println("\n--- Uji Perbandingan Searching ---");
        int size = chooseDatasetSize();
        int[] sortedData = ShellSort.sort(DataGenerator.getSubset(MASTER_DATASET, size)).getSortedData();

        System.out.printf("Data telah diurutkan ascending (n = %d, min = %d, max = %d).%n",
                size, sortedData[0], sortedData[size - 1]);
        System.out.println("Pilih target pencarian:");
        System.out.printf("1. Target Awal (%d)%n", sortedData[0]);
        System.out.printf("2. Target Tengah (%d)%n", sortedData[size / 2]);
        System.out.printf("3. Target Akhir (%d)%n", sortedData[size - 1]);
        System.out.println("4. Target Tidak Ada (401)");
        System.out.println("5. Input Target Sendiri (0..500)");
        int targetChoice = readInt("Pilihan target (1-5): ", 1, 5);

        int target;
        switch (targetChoice) {
            case 1:
                target = sortedData[0];
                break;
            case 2:
                target = sortedData[size / 2];
                break;
            case 3:
                target = sortedData[size - 1];
                break;
            case 4:
                target = 401;
                break;
            default:
                target = readInt("Masukkan nilai target (integer): ", Integer.MIN_VALUE, Integer.MAX_VALUE);
                break;
        }

        SearchResult interpRes = InterpolationSearch.search(sortedData, target);
        SearchResult fibRes = FibonacciSearch.search(sortedData, target);

        System.out.println("\n=== Hasil Perbandingan Searching ===");
        System.out.println(interpRes);
        System.out.println(fibRes);
    }

    private static void handleSelfTest() {
        System.out.println();
        SelfTest.runAllTests();
    }

    private static void handleFullBenchmark() {
        System.out.println("\nMenjalankan Full Benchmark (24 Sorting + 32 Searching = 56 Skenario)...");
        BenchmarkRunner runner = new BenchmarkRunner();
        List<BenchmarkResult> sortingResults = runner.runSortingBenchmarks();
        List<BenchmarkResult> searchingResults = runner.runSearchingBenchmarks();

        BenchmarkRunner.printTable("HASIL BENCHMARK SORTING", sortingResults);
        BenchmarkRunner.printTable("HASIL BENCHMARK SEARCHING", searchingResults);

        try {
            Path outputDir = Paths.get(CsvExporter.DEFAULT_OUTPUT_DIR);
            CsvExporter.exportStandardReports(sortingResults, searchingResults, outputDir);
            System.out.println("\nEkspor CSV berhasil disimpan di folder: " + outputDir.toAbsolutePath());
            System.out.println(" - " + CsvExporter.SORTING_CSV);
            System.out.println(" - " + CsvExporter.SEARCHING_CSV);
            System.out.println(" - " + CsvExporter.ALL_CSV);
        } catch (IOException e) {
            System.err.println("Gagal mengekspor CSV: " + e.getMessage());
        }
    }

    private static int chooseDatasetSize() {
        System.out.println("Pilih ukuran dataset:");
        for (int i = 0; i < DataGenerator.STANDARD_SIZES.length; i++) {
            System.out.printf("%d. %,d elemen%n", i + 1, DataGenerator.STANDARD_SIZES[i]);
        }
        int idx = readInt("Pilihan ukuran (1-" + DataGenerator.STANDARD_SIZES.length + "): ",
                1, DataGenerator.STANDARD_SIZES.length);
        return DataGenerator.STANDARD_SIZES[idx - 1];
    }

    private static int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String line = SCANNER.nextLine().trim();
            try {
                int value = Integer.parseInt(line);
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.printf("Masukkan angka antara %d sampai %d.%n", min, max);
            } catch (NumberFormatException e) {
                System.out.println("Input harus berupa bilangan bulat. Coba lagi.");
            }
        }
    }
}