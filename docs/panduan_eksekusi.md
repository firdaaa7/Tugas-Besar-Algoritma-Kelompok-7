# Panduan Kompilasi & Eksekusi Proyek

Dokumen ini menjelaskan cara mengompilasi dan menjalankan seluruh modul pada repositori **Tugas Besar Algoritma & Pemrograman — Kelompok 7**.

---

## 1. Prasyarat Lingkungan

- **Java Development Kit (JDK):** Versi 11 atau lebih baru (`java -version` dan `javac -version` harus dikenali di terminal).
- **IDE (Opsional):** IntelliJ IDEA dengan folder `src/` ditandai sebagai *Sources Root*.
- **Python 3 + `matplotlib` (Opsional):** Hanya diperlukan jika ingin membuat ulang grafik dari file CSV.

---

## 2. Menjalankan Lewat Terminal (PowerShell / Windows)

Jalankan seluruh perintah berikut dari folder root proyek (`Tugas-Besar-Algoritma-Kelompok-7`).

### A. Kompilasi Seluruh Proyek
```powershell
New-Item -ItemType Directory -Path out -Force | Out-Null
javac -d out -sourcepath src src/tubes/Main.java
```

### B. Menjalankan Aplikasi CLI Interaktif (Direkomendasikan untuk Demo)
```powershell
java -cp out tubes.Main
```

Menu yang tersedia di `Main.java`:
1. **Lihat Informasi & Cuplikan Dataset:** Menampilkan statistik `min`, `max`, dan cuplikan elemen dataset `seed = 42` untuk ukuran `100`, `1.000`, `5.000`, atau `10.000`.
2. **Uji Perbandingan Sorting:** Membandingkan `InsertionSort` dan `ShellSort` secara langsung pada kondisi `Random`, `Ascending`, atau `Descending`.
3. **Uji Perbandingan Searching:** Membandingkan `InterpolationSearch` dan `FibonacciSearch` pada target standar (`Awal`, `Tengah`, `Akhir`, `401`) maupun input target manual.
4. **Jalankan Self-Test Terpadu:** Memverifikasi seluruh modul sekaligus (harus berakhir `STATUS AKHIR : PASS`).
5. **Jalankan Full Benchmark & Ekspor CSV:** Mengukur 56 skenario (24 Sorting + 32 Searching) dan menyimpan hasilnya ke `results/`.

---

## 3. Menjalankan Modul Secara Terpisah

Jika ingin menguji kelas tertentu secara mandiri tanpa masuk menu CLI:

| Tujuan | Perintah |
| :--- | :--- |
| Uji `DataGenerator` | `java -cp out tubes.data.DataGenerator` |
| Uji `InsertionSort` | `java -cp out tubes.sorting.InsertionSort` |
| Uji `ShellSort` | `java -cp out tubes.sorting.ShellSort` |
| Uji `InterpolationSearch` | `java -cp out tubes.searching.InterpolationSearch` |
| Uji `FibonacciSearch` | `java -cp out tubes.searching.FibonacciSearch` |
| Jalankan **Self-Test Terpadu** | `java -cp out tubes.test.SelfTest` |
| Jalankan **Benchmark (Tabel Konsol)** | `java -cp out tubes.benchmark.BenchmarkRunner` |
| Jalankan **Benchmark + Ekspor CSV** | `java -cp out tubes.benchmark.CsvExporter` |

*(Pastikan perintah kompilasi di Bagian 2A sudah dijalankan terlebih dahulu agar seluruh file `.class` tersedia di folder `out/`.)*

---

## 4. Menjalankan Lewat IntelliJ IDEA

1. Buka folder proyek di IntelliJ IDEA.
2. Pastikan folder `src` berwarna biru (*Sources Root*). Jika belum, klik kanan `src` → **Mark Directory as → Sources Root**.
3. Buka file `src/tubes/Main.java` (atau `SelfTest.java` / `BenchmarkRunner.java`), lalu klik ikon panah hijau **Run** di samping `public static void main`.

---

## 5. Regenerasi Grafik Benchmark (Python)

Apabila file CSV di folder `results/` diperbarui lewat menu benchmark, grafik PNG dapat dibuat ulang dengan perintah:

```powershell
python -m pip install matplotlib
python scripts/generate_charts.py
```

Empat file grafik akan otomatis diperbarui di dalam folder `results/charts/`:
- `sorting_waktu_vs_ukuran.png`
- `sorting_perbandingan_vs_ukuran.png`
- `searching_waktu_n10000.png`
- `searching_perbandingan_n10000.png`