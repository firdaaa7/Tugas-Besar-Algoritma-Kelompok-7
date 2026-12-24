package tubes.test;

import java.util.Arrays;
import tubes.data.DataGenerator;
import tubes.model.SearchResult;
import tubes.model.SortResult;
import tubes.searching.FibonacciSearch;
import tubes.searching.InterpolationSearch;
import tubes.sorting.InsertionSort;
import tubes.sorting.ShellSort;
import tubes.util.ArrayUtils;

public class SelfTest {

    private int totalPassed = 0;
    private int totalFailed = 0;

    public static boolean runAllTests() {
        SelfTest tester = new SelfTest();
        return tester.execute();
    }

    private boolean execute() {
        System.out.println("==========================================================");
        System.out.println("          SELF-TEST TERPADU PROYEK ALGORITMA              ");
        System.out.println("==========================================================");

        int[] master = DataGenerator.generateMasterDataset();

        testDataGenerator(master);
        testSortingEdgeCases();
        testSortingAllCombinations(master);
        testSearchingEdgeCases();
        testSearchingAllCombinations(master);

        System.out.println("\n==========================================================");
        System.out.printf("RINGKASAN SELF-TEST: %d PASS | %d FAIL (Total %d uji)%n",
                totalPassed, totalFailed, (totalPassed + totalFailed));
        System.out.println("STATUS AKHIR       : " + (totalFailed == 0 ? "PASS" : "FAIL"));
        System.out.println("==========================================================");

        return totalFailed == 0;
    }

    private void check(String testName, boolean condition) {
        if (condition) {
            totalPassed++;
            System.out.printf("[PASS] %s%n", testName);
        } else {
            totalFailed++;
            System.out.printf("[FAIL] %s%n", testName);
        }
    }

    private void testDataGenerator(int[] master) {
        System.out.println("\n--- 1. Uji DataGenerator ---");
        int[] masterSecond = DataGenerator.generateMasterDataset();

        boolean sizeOk = master.length == DataGenerator.DEFAULT_SIZE;
        boolean rangeOk = DataGenerator.getMin(master) >= DataGenerator.MIN_VALUE
                && DataGenerator.getMax(master) <= DataGenerator.MAX_VALUE;
        boolean reproducibleOk = Arrays.equals(master, masterSecond);

        boolean prefixOk = true;
        for (int size : DataGenerator.STANDARD_SIZES) {
            int[] subset = DataGenerator.getSubset(master, size);
            if (subset.length != size) {
                prefixOk = false;
                break;
            }
            for (int i = 0; i < size; i++) {
                if (subset[i] != master[i]) {
                    prefixOk = false;
                    break;
                }
            }
        }

        int[] copySubset = DataGenerator.getSubset(master, 100);
        int originalFirst = master[0];
        copySubset[0] = -999;
        boolean defensiveCopyOk = (master[0] == originalFirst);

        check("DataGenerator ukuran 10.000 & rentang 0..400", sizeOk && rangeOk);
        check("DataGenerator reproducible (seed 42) & prefix konsisten", reproducibleOk && prefixOk);
        check("DataGenerator defensive copy aman", defensiveCopyOk);
    }

    private void testSortingEdgeCases() {
        System.out.println("\n--- 2. Uji Edge Cases Sorting ---");

        int[][] edgeInputs = {
                {},
                {42},
                {20, 10},
                {7, 7, 7, 7, 7},
                {200, 100, 200, 50, 100, 50}
        };
        String[] labels = {
                "array kosong",
                "1 elemen",
                "2 elemen terbalik",
                "semua elemen identik",
                "banyak duplikat"
        };

        for (int i = 0; i < edgeInputs.length; i++) {
            int[] input = edgeInputs[i];
            int[] backup = ArrayUtils.copyArray(input);

            SortResult insRes = InsertionSort.sort(input);
            SortResult shRes = ShellSort.sort(input);

            boolean ok = insRes.isSortedValid()
                    && shRes.isSortedValid()
                    && ArrayUtils.hasSameElements(backup, insRes.getSortedData())
                    && ArrayUtils.hasSameElements(backup, shRes.getSortedData())
                    && Arrays.equals(insRes.getSortedData(), shRes.getSortedData())
                    && Arrays.equals(input, backup);

            check("Sorting edge case (" + labels[i] + ")", ok);
        }
    }

    private void testSortingAllCombinations(int[] master) {
        System.out.println("\n--- 3. Uji 24 Kombinasi Sorting (2 Algoritma x 4 Ukuran x 3 Kondisi) ---");

        boolean all24Pass = true;
        boolean insertionTheoreticalOk = true;
        int combinationsChecked = 0;

        for (int size : DataGenerator.STANDARD_SIZES) {
            int[] randomData = DataGenerator.getSubset(master, size);
            int[] ascendingData = ShellSort.sort(randomData).getSortedData();
            int[] descendingData = ArrayUtils.reverseCopy(ascendingData);

            int[][] datasets = {randomData, ascendingData, descendingData};
            String[] conditions = {"Random", "Ascending", "Descending"};

            long insertionAscComparisons = -1;
            long insertionDescComparisons = -1;

            for (int c = 0; c < datasets.length; c++) {
                int[] input = datasets[c];
                SortResult insRes = InsertionSort.sort(input);
                SortResult shRes = ShellSort.sort(input);
                combinationsChecked += 2;

                boolean insOk = insRes.isSortedValid()
                        && ArrayUtils.hasSameElements(input, insRes.getSortedData());
                boolean shOk = shRes.isSortedValid()
                        && ArrayUtils.hasSameElements(input, shRes.getSortedData());
                boolean matchOk = Arrays.equals(insRes.getSortedData(), shRes.getSortedData());

                if (!(insOk && shOk && matchOk)) {
                    all24Pass = false;
                    System.out.printf("  -> Mismatch pada n=%d kondisi=%s%n", size, conditions[c]);
                }

                if ("Ascending".equals(conditions[c])) {
                    insertionAscComparisons = insRes.getComparisons();
                } else if ("Descending".equals(conditions[c])) {
                    insertionDescComparisons = insRes.getComparisons();
                }
            }

            if (insertionAscComparisons != (size - 1) || insertionAscComparisons >= insertionDescComparisons) {
                insertionTheoreticalOk = false;
            }
        }

        check("Seluruh " + combinationsChecked + " kombinasi sorting valid & output Insertion == Shell",
                all24Pass && combinationsChecked == 24);
        check("Karakteristik teoretis InsertionSort (Ascending = n-1, jauh < Descending)",
                insertionTheoreticalOk);
    }

    private void testSearchingEdgeCases() {
        System.out.println("\n--- 4. Uji Edge Cases Searching ---");

        boolean emptyOk = !InterpolationSearch.search(new int[]{}, 100).isFound()
                && !FibonacciSearch.search(new int[]{}, 100).isFound();
        check("Searching pada array kosong (-1)", emptyOk);

        int[] one = {250};
        boolean oneOk = InterpolationSearch.search(one, 250).getIndex() == 0
                && FibonacciSearch.search(one, 250).getIndex() == 0
                && !InterpolationSearch.search(one, 100).isFound()
                && !FibonacciSearch.search(one, 100).isFound();
        check("Searching pada array 1 elemen (found & not found)", oneOk);

        int[] two = {10, 20};
        boolean twoOk = InterpolationSearch.search(two, 10).getIndex() == 0
                && FibonacciSearch.search(two, 10).getIndex() == 0
                && InterpolationSearch.search(two, 20).getIndex() == 1
                && FibonacciSearch.search(two, 20).getIndex() == 1
                && !InterpolationSearch.search(two, 5).isFound()
                && !FibonacciSearch.search(two, 5).isFound()
                && !InterpolationSearch.search(two, 25).isFound()
                && !FibonacciSearch.search(two, 25).isFound();
        check("Searching pada array 2 elemen (batas awal/akhir/luar)", twoOk);

        int[] identical = {5, 5, 5, 5, 5};
        SearchResult interpSame = InterpolationSearch.search(identical, 5);
        SearchResult fibSame = FibonacciSearch.search(identical, 5);
        boolean identicalOk = interpSame.isFound() && identical[interpSame.getIndex()] == 5
                && fibSame.isFound() && identical[fibSame.getIndex()] == 5
                && !InterpolationSearch.search(identical, 7).isFound()
                && !FibonacciSearch.search(identical, 7).isFound();
        check("Searching pada elemen identik (bebas division by zero)", identicalOk);

        int[] dup = {10, 20, 20, 20, 30, 40};
        SearchResult interpDup = InterpolationSearch.search(dup, 20);
        SearchResult fibDup = FibonacciSearch.search(dup, 20);
        boolean dupOk = interpDup.isFound() && dup[interpDup.getIndex()] == 20
                && fibDup.isFound() && dup[fibDup.getIndex()] == 20;
        check("Searching pada data duplikat mengembalikan indeks valid", dupOk);
    }

    private void testSearchingAllCombinations(int[] master) {
        System.out.println("\n--- 5. Uji 32 Kombinasi Searching (2 Algoritma x 4 Ukuran x 4 Target) ---");

        boolean all32Pass = true;
        int combinationsChecked = 0;

        for (int size : DataGenerator.STANDARD_SIZES) {
            int[] sorted = ShellSort.sort(DataGenerator.getSubset(master, size)).getSortedData();

            int[] targets = {
                    sorted[0],
                    sorted[size / 2],
                    sorted[size - 1],
                    401
            };
            boolean[] expectedFound = {true, true, true, false};

            for (int t = 0; t < targets.length; t++) {
                int target = targets[t];
                boolean shouldFind = expectedFound[t];

                SearchResult interp = InterpolationSearch.search(sorted, target);
                SearchResult fib = FibonacciSearch.search(sorted, target);
                combinationsChecked += 2;

                boolean interpValid = isValidSearchResult(sorted, target, shouldFind, interp);
                boolean fibValid = isValidSearchResult(sorted, target, shouldFind, fib);

                if (!(interpValid && fibValid)) {
                    all32Pass = false;
                    System.out.printf("  -> Gagal pada n=%d target=%d%n", size, target);
                }
            }

            SearchResult interpLow = InterpolationSearch.search(sorted, -5);
            SearchResult fibLow = FibonacciSearch.search(sorted, -5);
            if (interpLow.isFound() || interpLow.getIndex() != -1 || fibLow.isFound() || fibLow.getIndex() != -1) {
                all32Pass = false;
            }
        }

        check("Seluruh " + combinationsChecked + " kombinasi searching (awal/tengah/akhir/401) + target -5 valid",
                all32Pass && combinationsChecked == 32);
    }

    private boolean isValidSearchResult(int[] sorted, int target, boolean shouldFind, SearchResult result) {
        if (shouldFind) {
            int idx = result.getIndex();
            return result.isFound() && idx >= 0 && idx < sorted.length && sorted[idx] == target;
        }
        return !result.isFound() && result.getIndex() == -1;
    }

    public static void main(String[] args) {
        boolean allPassed = runAllTests();
        if (!allPassed) {
            System.exit(1);
        }
    }
}