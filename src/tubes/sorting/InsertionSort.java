package tubes.sorting;

import tubes.data.DataGenerator;
import tubes.model.SortResult;
import tubes.util.ArrayUtils;

/**
 * Implementasi mandiri algoritma Insertion Sort (urutan ascending).
 *
 * Definisi penghitung perbandingan (comparisons):
 * Setiap pemeriksaan elemen array terhadap nilai key (arr[j] > key)
 * di dalam loop penyisipan dihitung sebagai 1 perbandingan, baik menghasilkan
 * pergeseran maupun langsung berhenti (break).
 */
public class InsertionSort {

    public static final String ALGORITHM_NAME = "Insertion Sort";

    /**
     * Mengurutkan salinan array secara ascending menggunakan Insertion Sort.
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

        for (int i = 1; i < data.length; i++) {
            int key = data[i];
            int j = i - 1;

            while (j >= 0) {
                comparisons++; // Hitung perbandingan antara data[j] dan key
                if (data[j] > key) {
                    data[j + 1] = data[j];
                    j--;
                } else {
                    break;
                }
            }
            data[j + 1] = key;
        }

        long executionTimeNs = System.nanoTime() - startTime;

        // Validasi dilakukan di luar blok timing
        boolean valid = ArrayUtils.isSortedAscending(data);
        return new SortResult(ALGORITHM_NAME, executionTimeNs, comparisons, valid, data);
    }

    /**
     * Pengujian mandiri untuk memverifikasi seluruh Acceptance Criteria Issue #4.
     */
    public static void main(String[] args) {
        // 1. Uji data contoh kecil & keamanan array sumber
        int[] sample = {35, 12, 48, 7, 26, 19, 41};
        int[] sampleBackup = ArrayUtils.copyArray(sample);
        SortResult sampleResult = sort(sample);
        boolean sampleOk = sampleResult.isSortedValid()
                && ArrayUtils.hasSameElements(sampleBackup, sampleResult.getSortedData())
                && sample[0] == 35; // array sumber tidak termutasi

        // 2. Uji edge cases: kosong, 1 elemen, dan duplikat
        SortResult emptyResult = sort(new int[]{});
        SortResult singleResult = sort(new int[]{42});
        int[] dupInput = {200, 100, 200, 50, 100, 50};
        SortResult dupResult = sort(dupInput);
        boolean edgeOk = emptyResult.isSortedValid() && emptyResult.getComparisons() == 0
                && singleResult.isSortedValid() && singleResult.getComparisons() == 0
                && dupResult.isSortedValid() && ArrayUtils.hasSameElements(dupInput, dupResult.getSortedData());

        // 3. Uji kondisi Ascending vs Descending pada ukuran 100
        int[] master = DataGenerator.generateMasterDataset();
        int[] random100 = DataGenerator.getSubset(master, 100);
        int[] asc100 = sort(random100).getSortedData();
        int[] desc100 = ArrayUtils.reverseCopy(asc100);

        SortResult ascRes = sort(asc100);
        SortResult descRes = sort(desc100);
        boolean conditionOk = ascRes.isSortedValid()
                && descRes.isSortedValid()
                && ascRes.getComparisons() == 99 // tepat n - 1 pada data sudah terurut
                && ascRes.getComparisons() < descRes.getComparisons();

        // 4. Uji seluruh ukuran standar: 100, 1.000, 5.000, 10.000
        boolean allSizesOk = true;
        System.out.println("=== Uji Insertion Sort pada Ukuran Standar (Random) ===");
        for (int size : DataGenerator.STANDARD_SIZES) {
            int[] subset = DataGenerator.getSubset(master, size);
            SortResult res = sort(subset);
            boolean ok = res.isSortedValid() && ArrayUtils.hasSameElements(subset, res.getSortedData());
            if (!ok) {
                allSizesOk = false;
            }
            System.out.printf("n = %-6d -> %s%n", size, res);
        }

        System.out.println("\n=== Verifikasi Issue #4 (InsertionSort) ===");
        System.out.println("Contoh kecil & array sumber aman : " + (sampleOk ? "PASS" : "FAIL"));
        System.out.println("Edge cases (kosong/1/duplikat)   : " + (edgeOk ? "PASS" : "FAIL"));
        System.out.println("Ascending (n-1) < Descending     : " + (conditionOk ? "PASS" : "FAIL"));
        System.out.println("Ukuran 100, 1000, 5000, 10000    : " + (allSizesOk ? "PASS" : "FAIL"));
    }
}