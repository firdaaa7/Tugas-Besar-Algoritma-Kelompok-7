package tubes.searching;

import tubes.data.DataGenerator;
import tubes.model.SearchResult;
import tubes.sorting.InsertionSort;

public class FibonacciSearch {

    public static final String ALGORITHM_NAME = "Fibonacci Search";

    public static SearchResult search(int[] sortedData, int target) {
        long comparisons = 0L;
        int foundIndex = -1;

        long startTime = System.nanoTime();

        if (sortedData != null && sortedData.length > 0) {
            int n = sortedData.length;

            int fibM2 = 0;            // F(m-2)
            int fibM1 = 1;            // F(m-1)
            int fibM = fibM2 + fibM1; // F(m)

            while (fibM < n) {
                fibM2 = fibM1;
                fibM1 = fibM;
                fibM = fibM2 + fibM1;
            }

            int offset = -1;

            while (fibM > 1) {
                int i = Math.min(offset + fibM2, n - 1);

                comparisons++;
                if (sortedData[i] < target) {
                    fibM = fibM1;
                    fibM1 = fibM2;
                    fibM2 = fibM - fibM1;
                    offset = i;
                } else if (sortedData[i] > target) {
                    fibM = fibM2;
                    fibM1 = fibM1 - fibM2;
                    fibM2 = fibM - fibM1;
                } else {
                    foundIndex = i;
                    break;
                }
            }

            if (foundIndex == -1 && fibM1 == 1 && (offset + 1) < n) {
                comparisons++;
                if (sortedData[offset + 1] == target) {
                    foundIndex = offset + 1;
                }
            }
        }

        long executionTimeNs = System.nanoTime() - startTime;
        return new SearchResult(ALGORITHM_NAME, target, foundIndex, executionTimeNs, comparisons);
    }

    public static void main(String[] args) {
        SearchResult emptyRes = search(new int[]{}, 100);
        SearchResult singleHit = search(new int[]{250}, 250);
        SearchResult singleMiss = search(new int[]{250}, 100);

        int[] twoElems = {10, 20};
        SearchResult twoFirst = search(twoElems, 10);
        SearchResult twoLast = search(twoElems, 20);
        SearchResult twoMissLow = search(twoElems, 5);
        SearchResult twoMissHigh = search(twoElems, 25);

        int[] dup = {10, 20, 20, 20, 30, 40};
        SearchResult dupHit = search(dup, 20);

        boolean edgeOk = !emptyRes.isFound() && emptyRes.getIndex() == -1
                && singleHit.isFound() && singleHit.getIndex() == 0
                && !singleMiss.isFound() && singleMiss.getIndex() == -1
                && twoFirst.isFound() && twoFirst.getIndex() == 0
                && twoLast.isFound() && twoLast.getIndex() == 1
                && !twoMissLow.isFound() && twoMissLow.getIndex() == -1
                && !twoMissHigh.isFound() && twoMissHigh.getIndex() == -1
                && dupHit.isFound() && dup[dupHit.getIndex()] == 20;

        int[] master = DataGenerator.generateMasterDataset();
        boolean allSizesOk = true;

        System.out.println("=== Uji Fibonacci Search pada Ukuran Standar (Dataset Seed 42 Terurut) ===");
        for (int size : DataGenerator.STANDARD_SIZES) {
            int[] sorted = InsertionSort.sort(DataGenerator.getSubset(master, size)).getSortedData();

            int targetFirst = sorted[0];
            int targetMid = sorted[size / 2];
            int targetLast = sorted[size - 1];
            int targetMissing = 401;

            SearchResult rFirst = search(sorted, targetFirst);
            SearchResult rMid = search(sorted, targetMid);
            SearchResult rLast = search(sorted, targetLast);
            SearchResult rMiss = search(sorted, targetMissing);

            boolean ok = rFirst.isFound() && sorted[rFirst.getIndex()] == targetFirst
                    && rMid.isFound() && sorted[rMid.getIndex()] == targetMid
                    && rLast.isFound() && sorted[rLast.getIndex()] == targetLast
                    && !rMiss.isFound() && rMiss.getIndex() == -1;

            if (!ok) {
                allSizesOk = false;
            }

            if (size == 10_000) {
                System.out.println("n = 10000 | Awal   : " + rFirst);
                System.out.println("n = 10000 | Tengah : " + rMid);
                System.out.println("n = 10000 | Akhir  : " + rLast);
                System.out.println("n = 10000 | 401    : " + rMiss);
            }
        }

        System.out.println("\n=== Verifikasi Issue #8 (FibonacciSearch) ===");
        System.out.println("Edge cases (0, 1, 2 elemen, duplikat)   : " + (edgeOk ? "PASS" : "FAIL"));
        System.out.println("4 target x 4 ukuran (100..10000) valid  : " + (allSizesOk ? "PASS" : "FAIL"));
    }
}