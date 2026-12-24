package tubes.sorting;

import java.util.Arrays;
import tubes.data.DataGenerator;
import tubes.model.SortResult;
import tubes.util.ArrayUtils;

/**
 * Implementasi mandiri algoritma Shell Sort (urutan ascending).
 *
 * Gap Sequence yang digunakan:
 * Shell Original: n/2, n/4, n/8, ..., 1 (dibagi 2 tiap iterasi hingga gap = 1).
 * Catatan: Gap sequence ini wajib konsisten dengan dokumentasi di docs/analisis_kompleksitas.md.
 *
 * Definisi penghitung perbandingan (comparisons):
 * Setiap pemeriksaan elemen array terhadap nilai key (data[j - gap] > key)
 * di dalam loop penyisipan berjarak gap dihitung sebagai 1 perbandingan,
 * konsisten dengan definisi pada InsertionSort.
 */
public class ShellSort {

    public static final String ALGORITHM_NAME = "Shell Sort";
    public static final String GAP_SEQUENCE = "Shell Original (n/2, n/4, ..., 1)";

    /**
     * Mengurutkan salinan array secara ascending menggunakan Shell Sort.
     * Array sumber tidak diubah (defensive copy dilakukan sebelum timer dimulai).
     *
     * @param sourceData array input yang akan diurutkan
     * @return objek SortResult berisi waktu (ns), jumlah perbandingan, status validasi, dan hasil urutan
     */
    public static SortResult sort(int[] sourceData) {
        if (sourceData == null) {
            throw new IllegalArgumentException("Array input tidak boleh null.");
        }

        // Salin array sebelum timer agar waktu pengukuran murni algoritma sorting
        int[] data = ArrayUtils.copyArray(sourceData);
        long comparisons = 0L;

        long startTime = System.nanoTime();

        for (int gap = data.length / 2; gap > 0; gap /= 2) {
            for (int i = gap; i < data.length; i++) {
                int key = data[i];
                int j = i;

                while (j >= gap) {
                    comparisons++; // Hitung perbandingan antara data[j - gap] dan key
                    if (data[j - gap] > key) {
                        data[j] = data[j - gap];
                        j -= gap;
                    } else {
                        break;
                    }
                }
                data[j] = key;
            }
        }

        long executionTimeNs = System.nanoTime() - startTime;

        // Validasi dilakukan di luar blok timing
        boolean valid = ArrayUtils.isSortedAscending(data);
        return new SortResult(ALGORITHM_NAME, executionTimeNs, comparisons, valid, data);
    }

    /**
     * Pengujian mandiri untuk memverifikasi seluruh Acceptance Criteria Issue #5.
     */
    public static void main(String[] args) {
        // 1. Uji data contoh kecil & keamanan array sumber
        int[] sample = {35, 12, 48, 7, 26, 19, 41};
        int[] sampleBackup = ArrayUtils.copyArray(sample);
        SortResult sampleResult = sort(sample);
        boolean sampleOk = sampleResult.isSortedValid()
                && ArrayUtils.hasSameElements(sampleBackup, sampleResult.getSortedData())
                && sample[0] == 35;

        // 2. Uji edge cases: kosong, 1 elemen, dan duplikat
        SortResult emptyResult = sort(new int[]{});
        SortResult singleResult = sort(new int[]{42});
        int[] dupInput = {200, 100, 200, 50, 100, 50};
        SortResult dupResult = sort(dupInput);
        boolean edgeOk = emptyResult.isSortedValid() && emptyResult.getComparisons() == 0
                && singleResult.isSortedValid() && singleResult.getComparisons() == 0
                && dupResult.isSortedValid() && ArrayUtils.hasSameElements(dupInput, dupResult.getSortedData());

        // 3. Uji 3 kondisi (Random, Ascending, Descending) pada ukuran 1.000
        int[] master = DataGenerator.generateMasterDataset();
        int[] random1k = DataGenerator.getSubset(master, 1_000);
        int[] asc1k = sort(random1k).getSortedData();
        int[] desc1k = ArrayUtils.reverseCopy(asc1k);

        SortResult resRand = sort(random1k);
        SortResult resAsc = sort(asc1k);
        SortResult resDesc = sort(desc1k);
        boolean conditionOk = resRand.isSortedValid()
                && resAsc.isSortedValid()
                && resDesc.isSortedValid()
                && Arrays.equals(resRand.getSortedData(), resAsc.getSortedData())
                && Arrays.equals(resRand.getSortedData(), resDesc.getSortedData());

        // 4. Uji seluruh ukuran standar & verifikasi output identik dengan InsertionSort
        boolean allSizesMatchInsertion = true;
        System.out.println("=== Uji Shell Sort (" + GAP_SEQUENCE + ") pada Ukuran Standar (Random) ===");
        for (int size : DataGenerator.STANDARD_SIZES) {
            int[] subset = DataGenerator.getSubset(master, size);
            SortResult shellRes = sort(subset);
            SortResult insertionRes = InsertionSort.sort(subset);

            boolean ok = shellRes.isSortedValid()
                    && ArrayUtils.hasSameElements(subset, shellRes.getSortedData())
                    && Arrays.equals(shellRes.getSortedData(), insertionRes.getSortedData());
            if (!ok) {
                allSizesMatchInsertion = false;
            }
            System.out.printf("n = %-6d -> %s%n", size, shellRes);
        }

        System.out.println("\n=== Verifikasi Issue #5 (ShellSort) ===");
        System.out.println("Contoh kecil & array sumber aman     : " + (sampleOk ? "PASS" : "FAIL"));
        System.out.println("Edge cases (kosong/1/duplikat)       : " + (edgeOk ? "PASS" : "FAIL"));
        System.out.println("Kondisi Random, Ascending, Descending: " + (conditionOk ? "PASS" : "FAIL"));
        System.out.println("Ukuran 100..10000 cocok InsertionSort: " + (allSizesMatchInsertion ? "PASS" : "FAIL"));
    }
}