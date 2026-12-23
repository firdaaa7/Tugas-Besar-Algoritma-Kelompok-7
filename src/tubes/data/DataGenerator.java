package tubes.data;

import java.util.Random;

/**
 * Pembangkit dataset reproducible untuk studi kasus Manajemen Mahasiswa.
 * Setiap elemen merepresentasikan nilai IPK x 100 dalam rentang inklusif 0..400
 * (contoh: 375 = IPK 3.75).
 */
public class DataGenerator {

    public static final long DEFAULT_SEED = 42L;
    public static final int DEFAULT_SIZE = 10_000;
    public static final int MIN_VALUE = 0;
    public static final int MAX_VALUE = 400;
    public static final int[] STANDARD_SIZES = {100, 1_000, 5_000, 10_000};

    /**
     * Menghasilkan dataset utama standar sebanyak 10.000 elemen dengan seed 42.
     *
     * @return array int berukuran 10.000 dengan nilai 0..400
     */
    public static int[] generateMasterDataset() {
        return generateDataset(DEFAULT_SIZE, DEFAULT_SEED);
    }

    /**
     * Menghasilkan dataset acak yang reproducible berdasarkan ukuran dan seed tertentu.
     *
     * @param size jumlah elemen (minimal 0)
     * @param seed nilai seed untuk java.util.Random
     * @return array int dengan nilai inklusif MIN_VALUE..MAX_VALUE
     */
    public static int[] generateDataset(int size, long seed) {
        if (size < 0) {
            throw new IllegalArgumentException("Ukuran dataset tidak boleh negatif: " + size);
        }

        Random random = new Random(seed);
        int[] data = new int[size];
        int bound = (MAX_VALUE - MIN_VALUE) + 1; // 401 -> menghasilkan 0..400 inklusif

        for (int i = 0; i < size; i++) {
            data[i] = random.nextInt(bound) + MIN_VALUE;
        }
        return data;
    }

    /**
     * Mengambil subset sebanyak 'size' elemen pertama (prefix) dari dataset utama.
     * Mengembalikan salinan array baru agar dataset utama tidak berubah.
     *
     * @param masterDataset dataset utama sumber
     * @param size          jumlah elemen subset yang diinginkan
     * @return array baru berisi prefix sepanjang size
     */
    public static int[] getSubset(int[] masterDataset, int size) {
        if (masterDataset == null) {
            throw new IllegalArgumentException("Dataset utama tidak boleh null.");
        }
        if (size < 0 || size > masterDataset.length) {
            throw new IllegalArgumentException(
                    "Ukuran subset tidak valid: " + size + " (maksimal " + masterDataset.length + ")"
            );
        }

        int[] subset = new int[size];
        for (int i = 0; i < size; i++) {
            subset[i] = masterDataset[i];
        }
        return subset;
    }

    /**
     * Mencari nilai minimum pada array.
     */
    public static int getMin(int[] data) {
        validateNonEmpty(data);
        int min = data[0];
        for (int i = 1; i < data.length; i++) {
            if (data[i] < min) {
                min = data[i];
            }
        }
        return min;
    }

    /**
     * Mencari nilai maksimum pada array.
     */
    public static int getMax(int[] data) {
        validateNonEmpty(data);
        int max = data[0];
        for (int i = 1; i < data.length; i++) {
            if (data[i] > max) {
                max = data[i];
            }
        }
        return max;
    }

    /**
     * Membuat ringkasan teks berisi beberapa elemen awal array.
     */
    public static String getPreview(int[] data, int previewCount) {
        if (data == null || data.length == 0) {
            return "[]";
        }
        int limit = Math.min(Math.max(previewCount, 0), data.length);
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < limit; i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(data[i]);
        }
        if (limit < data.length) {
            sb.append(", ...");
        }
        sb.append("]");
        return sb.toString();
    }

    /**
     * Menampilkan metadata dataset: jumlah elemen, nilai min, max, dan contoh data awal.
     */
    public static void printDatasetInfo(int[] data, int previewCount) {
        if (data == null) {
            System.out.println("Dataset: null");
            return;
        }
        if (data.length == 0) {
            System.out.println("Dataset kosong (0 elemen).");
            return;
        }

        int min = getMin(data);
        int max = getMax(data);
        System.out.println("=== Metadata Dataset (Studi Kasus: IPK x 100) ===");
        System.out.printf("Seed Default   : %d%n", DEFAULT_SEED);
        System.out.printf("Jumlah Elemen  : %d%n", data.length);
        System.out.printf("Nilai Minimum  : %d (IPK %.2f)%n", min, min / 100.0);
        System.out.printf("Nilai Maksimum : %d (IPK %.2f)%n", max, max / 100.0);
        System.out.printf("Contoh %d Awal : %s%n", Math.min(previewCount, data.length), getPreview(data, previewCount));
    }

    private static void validateNonEmpty(int[] data) {
        if (data == null || data.length == 0) {
            throw new IllegalArgumentException("Dataset tidak boleh null atau kosong.");
        }
    }

    /**
     * Pengujian mandiri cepat untuk memverifikasi seluruh Acceptance Criteria Issue #2.
     */
    public static void main(String[] args) {
        int[] master1 = generateMasterDataset();
        int[] master2 = generateMasterDataset();

        // 1. Cek ukuran
        boolean sizeOk = (master1.length == DEFAULT_SIZE);

        // 2. Cek rentang nilai 0..400
        int min = getMin(master1);
        int max = getMax(master1);
        boolean rangeOk = (min >= MIN_VALUE && max <= MAX_VALUE);

        // 3. Cek reproducibility (dua pemanggilan seed 42 harus identik)
        boolean reproducibleOk = true;
        for (int i = 0; i < master1.length; i++) {
            if (master1[i] != master2[i]) {
                reproducibleOk = false;
                break;
            }
        }

        // 4. Cek kesesuaian prefix subset (100, 1000, 5000, 10000)
        boolean prefixOk = true;
        for (int size : STANDARD_SIZES) {
            int[] subset = getSubset(master1, size);
            if (subset.length != size) {
                prefixOk = false;
                break;
            }
            for (int i = 0; i < size; i++) {
                if (subset[i] != master1[i]) {
                    prefixOk = false;
                    break;
                }
            }
        }

        // 5. Cek defensive copy (mengubah subset tidak mengubah master)
        int[] copyTest = getSubset(master1, 100);
        int originalFirst = master1[0];
        copyTest[0] = -999;
        boolean copyOk = (master1[0] == originalFirst);

        printDatasetInfo(master1, 10);
        System.out.println("\n=== Verifikasi Issue #2 (DataGenerator) ===");
        System.out.println("Ukuran 10.000 elemen : " + (sizeOk ? "PASS" : "FAIL"));
        System.out.println("Rentang nilai 0..400 : " + (rangeOk ? "PASS" : "FAIL"));
        System.out.println("Reproducible seed 42 : " + (reproducibleOk ? "PASS" : "FAIL"));
        System.out.println("Prefix subset cocok  : " + (prefixOk ? "PASS" : "FAIL"));
        System.out.println("Defensive copy aman  : " + (copyOk ? "PASS" : "FAIL"));
    }
}