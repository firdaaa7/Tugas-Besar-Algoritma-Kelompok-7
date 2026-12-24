# Tugas Besar Algoritma & Pemrograman — Kelompok 7

Implementasi mandiri, pengujian otomatis, dan analisis perbandingan performa algoritma **Sorting** (**Insertion Sort** vs **Shell Sort**) dan **Searching** (**Interpolation Search** vs **Fibonacci Search**) menggunakan bahasa Java.

Studi kasus yang digunakan adalah **Manajemen Nilai Mahasiswa** dengan dataset sintetis yang *reproducible* (`seed = 42`, rentang nilai `0..400` merepresentasikan IPK `0.00–4.00`) pada empat ukuran standar: `n = 100`, `1.000`, `5.000`, dan `10.000`.

---

## Anggota Tim & Pembagian Tugas

| GitHub Username | Peran & Modul Utama |
| :--- | :--- |
| **`firdaaa7`** | Project Lead, Infrastruktur Repo, `DataGenerator`, `BenchmarkResult`, `BenchmarkRunner`, `CsvExporter`, CLI `Main`, Grafik & Dokumentasi Final |
| **`yudhagtr1-gt`** | `ArrayUtils`, `SortResult`, `InsertionSort`, `ShellSort` (Gap Shell Original), Validasi & Analisis Kompleksitas Sorting |
| **`Marsciano`** | `SearchResult`, `InterpolationSearch`, `FibonacciSearch`, `SelfTest` Terpadu, Validasi & Analisis Kompleksitas Searching |

---

## Fitur Utama

- **Implementasi Murni dari Nol:** Seluruh algoritma sorting dan searching ditulis mandiri tanpa `Arrays.sort()` atau `Arrays.binarySearch()`, lengkap dengan penghitung jumlah perbandingan (*comparison counter*).
- **Dataset Reproducible & Aman:** Dibangkitkan melalui `DataGenerator` (`seed = 42`) dengan *defensive copy* sebelum pengukuran waktu agar array sumber tidak termutasi.
- **Self-Test Terpadu (`tubes.test.SelfTest`):** Validasi otomatis untuk `DataGenerator`, seluruh *edge case*, 24 kombinasi Sorting, dan 32 kombinasi Searching.
- **Benchmark Otomatis 56 Skenario (`tubes.benchmark.BenchmarkRunner`):** Menggunakan fase *warm-up* JVM (2 kali) dan pengukuran berulang (5 kali) dalam nanodetik dan milidetik.
- **Ekspor CSV & Visualisasi Grafik:** Otomatis mengekspor hasil ke `results/*.csv` dan menghasilkan grafik perbandingan ke `results/charts/*.png`.
- **Aplikasi CLI Interaktif (`tubes.Main`):** Menu terpadu untuk demo dataset, perbandingan sorting/searching, self-test, dan full benchmark.

---

## Struktur Proyek

```text
Tugas-Besar-Algoritma-Kelompok-7/
├── docs/
│   ├── analisis_kompleksitas.md      # Analisis teoretis & empiris Sorting + Searching
│   └── panduan_eksekusi.md           # Panduan lengkap kompilasi & eksekusi
├── results/
│   ├── benchmark_sorting.csv         # 24 skenario benchmark Sorting
│   ├── benchmark_searching.csv       # 32 skenario benchmark Searching
│   ├── benchmark_all.csv             # 56 skenario gabungan
│   └── charts/                       # 4 grafik perbandingan PNG
├── scripts/
│   └── generate_charts.py            # Skrip Python (matplotlib) pembuat grafik
└── src/tubes/
    ├── Main.java                     # Aplikasi CLI interaktif utama
    ├── benchmark/
    │   ├── BenchmarkRunner.java
    │   └── CsvExporter.java
    ├── data/
    │   └── DataGenerator.java
    ├── model/
    │   ├── BenchmarkResult.java
    │   ├── SearchResult.java
    │   └── SortResult.java
    ├── searching/
    │   ├── FibonacciSearch.java
    │   └── InterpolationSearch.java
    ├── sorting/
    │   ├── InsertionSort.java
    │   └── ShellSort.java
    ├── test/
    │   └── SelfTest.java
    └── util/
        └── ArrayUtils.java
```

---

## Cara Cepat Menjalankan

Pastikan **JDK 11+** sudah terpasang. Dari folder root proyek, jalankan perintah berikut di PowerShell/Terminal:

```powershell
# 1. Compile seluruh proyek
New-Item -ItemType Directory -Path out -Force | Out-Null
javac -d out -sourcepath src src/tubes/Main.java

# 2. Jalankan aplikasi CLI interaktif
java -cp out tubes.Main
```

Untuk panduan menjalankan tiap modul secara terpisah (SelfTest, BenchmarkRunner, CsvExporter, serta regenerasi grafik), lihat [`docs/panduan_eksekusi.md`](docs/panduan_eksekusi.md).

---

## Ringkasan Hasil Benchmark (`n = 10.000`)

### 1. Sorting (`Random`, `Ascending`, `Descending`)

| Algoritma | Skenario | Avg Waktu (ms) | Avg Perbandingan | Valid |
| :--- | :--- | :---: | :---: | :---: |
| Insertion Sort | Random | `5.3522` | `24,988,433` | PASS |
| Shell Sort | Random | `1.0280` | `233,903` | PASS |
| Insertion Sort | Ascending | `0.0129` | `9,999` | PASS |
| Shell Sort | Ascending | `0.1079` | `120,005` | PASS |
| Insertion Sort | Descending | `13.9441` | `49,879,669` | PASS |
| Shell Sort | Descending | `0.1813` | `156,785` | PASS |

![Perbandingan Waktu Eksekusi Sorting](results/charts/sorting_waktu_vs_ukuran.png)
![Perbandingan Jumlah Comparisons Sorting](results/charts/sorting_perbandingan_vs_ukuran.png)

### 2. Searching (Data Terurut Ascending, `n = 10.000`)

| Algoritma | Skenario Target | Avg Waktu (ns) | Avg Perbandingan | Valid |
| :--- | :--- | :---: | :---: | :---: |
| Interpolation Search | Target Awal | `240.00` | `3.0` | PASS |
| Fibonacci Search | Target Awal | `1140.00` | `7.0` | PASS |
| Interpolation Search | Target Tengah | `540.00` | `9.0` | PASS |
| Fibonacci Search | Target Tengah | `1540.00` | `9.0` | PASS |
| Interpolation Search | Target Akhir | `240.00` | `3.0` | PASS |
| Fibonacci Search | Target Akhir | `940.00` | `6.0` | PASS |
| Interpolation Search | Target Tidak Ada (401) | `160.00` | `2.0` | PASS |
| Fibonacci Search | Target Tidak Ada (401) | `1880.00` | `19.0` | PASS |

![Perbandingan Waktu Eksekusi Searching](results/charts/searching_waktu_n10000.png)
![Perbandingan Jumlah Comparisons Searching](results/charts/searching_perbandingan_n10000.png)

Pembahasan lengkap mengenai kompleksitas waktu/ruang dan interpretasi data tersedia di [`docs/analisis_kompleksitas.md`](docs/analisis_kompleksitas.md).