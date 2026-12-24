package tubes.searching;

import tubes.model.SearchResult;

public class InterpolationSearch {

    public static final String ALGORITHM_NAME = "Interpolation Search";

    public static SearchResult search(int[] sortedData, int target) {
        long comparisons = 0L;
        int foundIndex = -1;

        long startTime = System.nanoTime();

        if (sortedData != null && sortedData.length > 0) {
            int low = 0;
            int high = sortedData.length - 1;

            while (low <= high) {
                comparisons++;
                if (target < sortedData[low]) {
                    break;
                }
                comparisons++;
                if (target > sortedData[high]) {
                    break;
                }

                if (sortedData[low] == sortedData[high]) {
                    comparisons++;
                    if (sortedData[low] == target) {
                        foundIndex = low;
                    }
                    break;
                }

                long numerator = ((long) target - sortedData[low]) * (high - low);
                long denominator = (long) sortedData[high] - sortedData[low];
                int pos = low + (int) (numerator / denominator);

                if (pos < low) {
                    pos = low;
                } else if (pos > high) {
                    pos = high;
                }

                comparisons++;
                if (sortedData[pos] == target) {
                    foundIndex = pos;
                    break;
                } else if (sortedData[pos] < target) {
                    low = pos + 1;
                } else {
                    high = pos - 1;
                }
            }
        }

        long executionTimeNs = System.nanoTime() - startTime;
        return new SearchResult(ALGORITHM_NAME, target, foundIndex, executionTimeNs, comparisons);
    }

    public static void main(String[] args) {
        int[] sorted10k = new int[10_000];
        for (int i = 0; i < sorted10k.length; i++) {
            sorted10k[i] = i / 25;
        }

        SearchResult firstRes = search(sorted10k, sorted10k[0]);
        SearchResult midRes = search(sorted10k, sorted10k[sorted10k.length / 2]);
        SearchResult lastRes = search(sorted10k, sorted10k[sorted10k.length - 1]);
        SearchResult notFoundHigh = search(sorted10k, 401);
        SearchResult notFoundLow = search(sorted10k, -5);

        boolean mainTargetsOk = firstRes.isFound() && sorted10k[firstRes.getIndex()] == sorted10k[0]
                && midRes.isFound() && sorted10k[midRes.getIndex()] == sorted10k[sorted10k.length / 2]
                && lastRes.isFound() && sorted10k[lastRes.getIndex()] == sorted10k[sorted10k.length - 1]
                && !notFoundHigh.isFound() && notFoundHigh.getIndex() == -1
                && !notFoundLow.isFound() && notFoundLow.getIndex() == -1;

        SearchResult emptyRes = search(new int[]{}, 100);
        SearchResult singleHit = search(new int[]{250}, 250);
        SearchResult singleMiss = search(new int[]{250}, 100);

        int[] identical = {5, 5, 5, 5, 5};
        SearchResult sameHit = search(identical, 5);
        SearchResult sameMiss = search(identical, 7);

        int[] dup = {10, 20, 20, 20, 30, 40};
        SearchResult dupHit = search(dup, 20);

        boolean edgeOk = !emptyRes.isFound() && emptyRes.getIndex() == -1
                && singleHit.isFound() && singleHit.getIndex() == 0
                && !singleMiss.isFound() && singleMiss.getIndex() == -1
                && sameHit.isFound() && identical[sameHit.getIndex()] == 5
                && !sameMiss.isFound() && sameMiss.getIndex() == -1
                && dupHit.isFound() && dup[dupHit.getIndex()] == 20;

        System.out.println("=== Contoh Hasil Interpolation Search (n = 10.000) ===");
        System.out.println("Target Awal   : " + firstRes);
        System.out.println("Target Tengah : " + midRes);
        System.out.println("Target Akhir  : " + lastRes);
        System.out.println("Target 401    : " + notFoundHigh);

        System.out.println("\n=== Verifikasi Issue #7 (InterpolationSearch) ===");
        System.out.println("Target awal/tengah/akhir/401    : " + (mainTargetsOk ? "PASS" : "FAIL"));
        System.out.println("Edge cases & bebas division-by-0: " + (edgeOk ? "PASS" : "FAIL"));
    }
}