# Analisis Kompleksitas & Validasi Algoritma

Studi kasus proyek ini adalah **Manajemen Nilai Mahasiswa** menggunakan dataset sintetis yang *reproducible* (`DataGenerator`, `seed = 42`, rentang nilai `0..400` merepresentasikan IPK 0.00–4.00) dengan empat ukuran standar: `n = 100`, `1.000`, `5.000`, dan `10.000`.

---

## 1. Validasi & Analisis Kompleksitas Sorting (Issue #6)

### 1.1 Hasil Validasi Fungsional (24 Kombinasi)
Pengujian otomatis melalui `tubes.test.SelfTest` memverifikasi seluruh **24 kombinasi sorting** (2 algoritma × 4 ukuran × 3 kondisi: `Random`, `Ascending`, `Descending`) serta seluruh *edge case* (array kosong, 1 elemen, 2 elemen terbalik, semua elemen identik, dan data banyak duplikat):
- **Status validasi terurut (`isSortedAscending`):** 24/24 **PASS**
- **Integritas elemen (`hasSameElements`):** 24/24 **PASS** (tidak ada elemen hilang atau berubah)
- **Konsistensi antar algoritma:** Output `InsertionSort` identik 100% dengan `ShellSort` pada seluruh ukuran dan kondisi
- **Keamanan input:** Array sumber tidak termutasi karena *defensive copy* dilakukan sebelum timer dimulai

### 1.2 Tabel Kompleksitas Teoretis Sorting

| Algoritma | Best Case | Average Case | Worst Case | Space Complexity | Stabil? | Catatan Implementasi |
| :--- | :---: | :---: | :---: | :---: | :---: | :--- |
| **Insertion Sort** | $O(n)$ | $O(n^2)$ | $O(n^2)$ | $O(1)$ in-place* | Ya | Perbandingan dihitung tiap pengecekan `data[j] > key` |
| **Shell Sort** | $O(n \log n)$ | $\approx O(n^{1.25})$ – $O(n^{1.5})$ | $O(n^2)$ | $O(1)$ in-place* | Tidak | Menggunakan *gap sequence* **Shell Original (`n/2, n/4, ..., 1`)** |

*\*Di luar alokasi salinan array $O(n)$ pada wrapper agar array sumber tidak termutasi selama benchmark.*

### 1.3 Analisis Karakteristik & Perbandingan Empiris (`n = 10.000`)

| Algoritma | Skenario | Avg Waktu (ms) | Avg Perbandingan | Valid |
| :--- | :--- | :---: | :---: | :---: |
| Insertion Sort | Random | `5.3522` | `24988433.00` | PASS |
| Insertion Sort | Ascending | `0.0129` | `9999.00` | PASS |
| Insertion Sort | Descending | `13.9441` | `49879669.00` | PASS |
| Shell Sort | Random | `1.0280` | `233903.00` | PASS |
| Shell Sort | Ascending | `0.1079` | `120005.00` | PASS |
| Shell Sort | Descending | `0.1813` | `156785.00` | PASS |

**Temuan Utama Sorting:**
1. **Sensitivitas Insertion Sort terhadap urutan awal:** Pada kondisi `Ascending`, `InsertionSort` mencapai batas optimal $O(n)$ dengan tepat $n - 1$ perbandingan (`9.999` perbandingan; `0.0129 ms`), bahkan lebih cepat daripada `ShellSort` (`0.1079 ms`; `120.005` perbandingan) yang tetap harus melewati seluruh iterasi *gap*. Sebaliknya, pada kondisi `Random` (`24.988.433` perbandingan; `5.3522 ms`) dan `Descending` (`49.879.669` perbandingan; `13.9441 ms`), bebannya melonjak secara kuadratik ($O(n^2)$).
2. **Keunggulan Shell Sort pada data besar:** Dengan *gap* `n/2, n/4, ..., 1`, `ShellSort` memindahkan elemen jauh lebih awal sehingga pada `n = 10.000` hanya membutuhkan `233.903` perbandingan pada kondisi `Random` (`1.0280 ms`, sekitar **5,2× lebih cepat**) dan `156.785` perbandingan pada kondisi `Descending` (`0.1813 ms`, sekitar **77× lebih cepat**) dibandingkan `InsertionSort`.
3. **Pengaruh duplikat pada rentang 0..400:** Karena rentang nilai hanya 401 nilai unik pada `10.000` elemen, banyak nilai yang sama. Kondisi `data[j] > key` (bukan `>=`) menjaga sifat *stable* Insertion Sort sekaligus menekan sedikit jumlah perbandingan dan pergeseran pada kasus `Descending` (`49.879.669` vs batas teoretis tanpa duplikat $\frac{n(n-1)}{2} = 49.995.000$).

---

## 2. Validasi & Analisis Kompleksitas Searching (Issue #11)

### 2.1 Hasil Validasi Fungsional (32 Kombinasi)
Pengujian otomatis melalui `tubes.test.SelfTest` memverifikasi seluruh **32 kombinasi utama searching** (2 algoritma × 4 ukuran × 4 skenario target: `Target Awal`, `Target Tengah`, `Target Akhir`, `Target Tidak Ada (401)`) ditambah target batas bawah (`-5`) dan seluruh *edge case* (array kosong, 1 elemen, 2 elemen, seluruh elemen identik, serta data duplikat):
- **Akurasi hasil pencarian:** 32/32 **PASS** (`sorted[idx] == target` saat ditemukan, dan indeks `-1` saat tidak ditemukan)
- **Keamanan *edge case*:** `InterpolationSearch` terbukti bebas dari *integer overflow* (menggunakan aritmetika `long`) dan bebas *division by zero* pada array berelemen identik (`sortedData[low] == sortedData[high]`)
- **Prasyarat data:** Seluruh pengujian dijalankan pada salinan dataset yang telah terurut menaik (*ascending*)

### 2.2 Tabel Kompleksitas Teoretis Searching

| Algoritma | Best Case | Average Case | Worst Case | Space Complexity | Prasyarat | Catatan Implementasi |
| :--- | :---: | :---: | :---: | :---: | :---: | :--- |
| **Interpolation Search** | $O(1)$ | $O(\log \log n)$* | $O(n)$ | $O(1)$ iteratif | Terurut ascending | Optimal pada distribusi seragam; memakai aritmetika `long` & guard `arr[low] == arr[high]` |
| **Fibonacci Search** | $O(1)$ | $O(\log n)$ | $O(\log n)$ | $O(1)$ iteratif | Terurut ascending | Hanya memakai penjumlahan & pengurangan (tanpa pembagian); stabil di segala distribusi |

*\*Kompleksitas rata-rata $O(\log \log n)$ berlaku bila distribusi nilai data terurut mendekati seragam (uniform).*

### 2.3 Analisis Karakteristik & Perbandingan Empiris (`n = 10.000`)

| Algoritma | Skenario Target | Avg Waktu (ns) | Avg Perbandingan | Valid |
| :--- | :--- | :---: | :---: | :---: |
| Interpolation Search | Target Awal | `240.00` | `3.00` | PASS |
| Interpolation Search | Target Tengah | `540.00` | `9.00` | PASS |
| Interpolation Search | Target Akhir | `240.00` | `3.00` | PASS |
| Interpolation Search | Target Tidak Ada (401) | `160.00` | `2.00` | PASS |
| Fibonacci Search | Target Awal | `1140.00` | `7.00` | PASS |
| Fibonacci Search | Target Tengah | `1540.00` | `9.00` | PASS |
| Fibonacci Search | Target Akhir | `940.00` | `6.00` | PASS |
| Fibonacci Search | Target Tidak Ada (401) | `1880.00` | `19.00` | PASS |

**Temuan Utama Searching:**
1. **Kecepatan estimasi Interpolation Search pada dataset seragam:** Karena dataset IPK dibangkitkan secara acak seragam (`0..400`), rumus interpolasi linear dapat memperkirakan indeks target dengan sangat akurat—pada `Target Awal` dan `Target Akhir` hanya butuh `3.00` perbandingan (`240.00 ns`), serta `9.00` perbandingan (`540.00 ns`) pada `Target Tengah`. Untuk target di luar rentang (`401`), pencarian langsung berhenti pada pengecekan batas awal (`target > sortedData[high]`) dengan hanya `2.00` perbandingan (`160.00 ns`).
2. **Stabilitas Fibonacci Search:** `FibonacciSearch` membagi rentang secara konsisten mengikuti deret bilangan Fibonacci sehingga jumlah perbandingannya selalu terkendali di kisaran $O(\log n)$: `6.00`–`9.00` perbandingan (`940.00`–`1540.00 ns`) untuk target yang ada dan `19.00` perbandingan (`1880.00 ns`) pada kasus terburuk `Target Tidak Ada (401)`, tanpa risiko degradasi ke $O(n)$ pada data yang distribusinya tidak seragam.
3. **Trade-off praktis:** Jika distribusi data diketahui seragam dan terurut (seperti sebaran nilai terdistribusi rata), `InterpolationSearch` unggul secara waktu maupun jumlah perbandingan. Jika distribusi data tidak terjamin seragam atau ingin performa *worst-case* yang selalu konsisten tanpa operasi pembagian, `FibonacciSearch` adalah pilihan yang lebih aman.

---

## 3. Kesimpulan Umum Pemilihan Algoritma

- **Pengurutan data besar / acak / terbalik:** Pilih **Shell Sort** dibanding Insertion Sort karena selisih performanya sangat signifikan mulai `n = 1.000` ke atas. **Insertion Sort** tetap unggul hanya pada data sangat kecil atau data yang sudah hampir terurut (dan saat sifat *stable* dibutuhkan).
- **Pencarian pada data terurut:** Pilih **Interpolation Search** bila data berdistribusi seragam, atau **Fibonacci Search** bila membutuhkan jaminan batas atas $O(\log n)$ yang stabil tanpa operasi pembagian.