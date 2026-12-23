package tubes.util;

import java.util.HashMap;
import java.util.Map;
import tubes.model.SortResult;

/**
 * Kumpulan method utilitas reusable untuk operasi array pada modul sorting,
 * searching, self-test, dan benchmark (tanpa menggunakan Arrays.sort).
 */
public class ArrayUtils {

    /**
     * Membuat salinan baru dari array sumber (defensive copy) agar array asli tidak berubah.
     */
    public static int[] copyArray(int[] source) {
        if (source == null) {
            return null;
        }
        int[] copy = new int[source.length];
        for (int i = 0; i < source.length; i++) {
            copy[i] = source[i];
        }
        return copy;
    }

    /**
     * Memeriksa apakah array terurut menaik (ascending).
     * Mengembalikan true untuk array kosong, 1 elemen, maupun data duplikat yang terurut.
     */
    public static boolean isSortedAscending(int[] data) {
        if (data == null) {
            return false;
        }
        for (int i = 1; i < data.length; i++) {
            if (data[i - 1] > data[i]) {
                return false;
            }
        }
        return true;
    }

    /**
     * Memeriksa apakah array terurut menurun (descending).
     */
    public static boolean isSortedDescending(int[] data) {
        if (data == null) {
            return false;
        }
        for (int i = 1; i < data.length; i++) {
            if (data[i - 1] < data[i]) {
                return false;
            }
        }
        return true;
    }

    /**
     * Mengembalikan salinan baru array dengan urutan dibalik (descending dari ascending)
     * tanpa mengubah array sumber.
     */
    public static int[] reverseCopy(int[] source) {
        if (source == null) {
            return null;
        }
        int[] reversed = new int[source.length];
        for (int i = 0; i < source.length; i++) {
            reversed[i] = source[source.length - 1 - i];
        }
        return reversed;
    }

    /**
     * Membalik urutan elemen array secara in-place.
     */
    public static void reverseInPlace(int[] data) {
        if (data == null || data.length <= 1) {
            return;
        }
        int left = 0;
        int right = data.length - 1;
        while (left < right) {
            int temp = data[left];
            data[left] = data[right];
            data[right] = temp;
            left++;
            right--;
        }
    }

    /**
     * Memverifikasi apakah dua array memiliki isi elemen (multiset) yang sama persis,
     * terlepas dari urutannya. Berguna untuk validasi hasil sorting.
     */
    public static boolean hasSameElements(int[] a, int[] b) {
        if (a == null || b == null || a.length != b.length) {
            return false;
        }
        Map<Integer, Integer> freq = new HashMap<>();
        for (int val : a) {
            freq.put(val, freq.getOrDefault(val, 0) + 1);
        }
        for (int val : b) {
            Integer count = freq.get(val);
            if (count == null || count == 0) {
                return false;
            }
            if (count == 1) {
                freq.remove(val);
            } else {
                freq.put(val, count - 1);
            }
        }
        return freq.isEmpty();
    }

    /**
     * Membentuk teks cuplikan elemen awal array secara aman untuk array kosong maupun besar.
     */
    public static String getPreview(int[] data, int previewCount) {
        if (data == null) {
            return "null";
        }
        if (data.length == 0) {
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
            sb.append(", ... (total ").append(data.length).append(" elemen)");
        }
        sb.append("]");
        return sb.toString();
    }

    /**
     * Mencetak cuplikan elemen array ke konsol dengan label tertentu.
     */
    public static void printPreview(String label, int[] data, int previewCount) {
        System.out.println(label + ": " + getPreview(data, previewCount));
    }

    /**
     * Pengujian mandiri untuk memverifikasi Acceptance Criteria Issue #3.
     */
    public static void main(String[] args) {
        int[] source = {10, 20, 20, 35, 50};

        // 1. Cek defensive copy
        int[] copy = copyArray(source);
        copy[0] = 999;
        boolean copyOk = (source[0] == 10 && copy[0] == 999);

        // 2. Cek validasi ascending (kosong, 1 elemen, duplikat terurut, tidak terurut)
        boolean ascOk = isSortedAscending(new int[]{})
                && isSortedAscending(new int[]{42})
                && isSortedAscending(source)
                && !isSortedAscending(new int[]{10, 30, 20});

        // 3. Cek reverseCopy tidak mengubah array sumber
        int[] desc = reverseCopy(source);
        boolean descOk = isSortedDescending(desc) && isSortedAscending(source);

        // 4. Cek kesamaan multiset elemen
        boolean multisetOk = hasSameElements(source, desc)
                && !hasSameElements(source, new int[]{10, 20, 35, 35, 50});

        // 5. Cek model SortResult
        SortResult dummy = new SortResult("TestSort", 125_000L, 45L, true, source);
        boolean modelOk = dummy.isSortedValid()
                && dummy.getComparisons() == 45L
                && dummy.getExecutionTimeNs() == 125_000L;

        printPreview("Contoh Preview", source, 3);
        System.out.println("Contoh SortResult : " + dummy);
        System.out.println("\n=== Verifikasi Issue #3 (ArrayUtils & SortResult) ===");
        System.out.println("Defensive copy aman        : " + (copyOk ? "PASS" : "FAIL"));
        System.out.println("Validasi ascending & edge  : " + (ascOk ? "PASS" : "FAIL"));
        System.out.println("Reverse copy tanpa mutasi  : " + (descOk ? "PASS" : "FAIL"));
        System.out.println("Validasi multiset elemen   : " + (multisetOk ? "PASS" : "FAIL"));
        System.out.println("Model SortResult berfungsi : " + (modelOk ? "PASS" : "FAIL"));
    }
}