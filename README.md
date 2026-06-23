# Mini Search Engine (Java Swing) — Tugas Besar Struktur Data

Aplikasi desktop sederhana yang mensimulasikan cara kerja search engine: dokumen
diindeks, lalu pencarian kata kunci akan menampilkan dokumen paling relevan,
diurutkan berdasarkan skor TF-IDF.

## Struktur Data yang Digunakan (sesuai requirement tugas)

| Requirement                | Implementasi                          | Lokasi File |
|----------------------------|----------------------------------------|-------------|
| HashMap (keyword -> document) | Inverted index: `HashMap<String, Set<Integer>>` memetakan setiap kata ke ID dokumen yang mengandungnya | `index/InvertedIndex.java` |
| Tree (ranking/sorting)     | Binary Search Tree custom, node dikunci oleh skor TF-IDF. Reverse in-order traversal menghasilkan urutan skor tertinggi -> terendah | `structure/RankingBST.java` |
| Fast (hashing)             | Lookup dokumen yang mengandung sebuah kata = O(1) lewat HashMap | `index/InvertedIndex.java` |
| Relevant (ranking)         | Skor TF-IDF dihitung lalu diurutkan lewat RankingBST | `index/TFIDFEngine.java` + `structure/RankingBST.java` |
| Output: Simple TF-IDF      | TF = frekuensi term / total term dokumen; IDF = log((N+1)/(df+1)) + 1; TF-IDF = TF × IDF | `index/TFIDFEngine.java` |
| Output: Autocomplete       | Trie menyimpan seluruh vocabulary, `getSuggestions(prefix)` mengembalikan kata-kata yang berawalan sama | `structure/Trie.java` |
| Bonus: Search history      | LinkedList dipakai seperti stack, pencarian terbaru selalu di atas | `history/SearchHistory.java` |
| Bonus: Keyword suggestions | Trie juga melacak frekuensi pemakaian tiap kata (`recordUsage`), sehingga saran kata diurutkan dari yang paling sering dicari | `structure/Trie.java` |

## Fitur

1. **Tab Dokumen** — tambah dokumen secara manual (judul + isi) atau muat dari file `.txt`. Daftar dokumen yang sudah masuk ke index ditampilkan di sebelah kanan, lengkap dengan tombol hapus.
2. **Tab Cari** — ketik kata kunci, akan muncul saran autocomplete secara live. Tekan "Cari" atau Enter untuk menjalankan pencarian. Hasil pencarian ditampilkan dalam tabel, sudah terurut dari paling relevan. Klik 2x sebuah baris hasil untuk melihat rincian perhitungan TF-IDF per kata.
3. **Tab Riwayat** — menampilkan semua kata kunci yang pernah dicari (maksimal 20 terakhir). Klik 2x salah satu untuk mencari ulang.

Aplikasi sudah diisi 5 dokumen contoh tentang struktur data saat pertama dijalankan, supaya bisa langsung didemokan tanpa harus input manual dulu.

## Cara Menjalankan

### Opsi 1 — lewat terminal (tanpa IDE)

Pastikan JDK sudah terpasang (`javac -version` harus muncul versi, minimal Java 11).

```bash
# dari folder project (yang berisi folder src/)
javac -d bin $(find src -name "*.java")
java -cp bin com.miniengine.Main
```

Atau pakai script yang sudah disediakan:

```bash
chmod +x compile.sh run.sh
./compile.sh
./run.sh
```

### Opsi 2 — lewat IDE (IntelliJ IDEA / Eclipse / NetBeans)

1. Buka IDE, pilih **Open/Import Project**, arahkan ke folder `mini-search-engine`.
2. Tandai folder `src` sebagai **Source Root** (biasanya otomatis terdeteksi).
3. Jalankan (Run) class `com.miniengine.Main`.

## Struktur Folder

```
mini-search-engine/
├── src/com/miniengine/
│   ├── Main.java                  -> entry point aplikasi
│   ├── model/Document.java        -> representasi satu dokumen
│   ├── index/InvertedIndex.java   -> HashMap keyword -> dokumen
│   ├── index/TFIDFEngine.java     -> hitung TF, IDF, TF-IDF
│   ├── structure/RankingBST.java  -> Tree untuk ranking hasil
│   ├── structure/Trie.java        -> Trie untuk autocomplete & saran kata
│   ├── history/SearchHistory.java -> riwayat pencarian
│   └── ui/MainFrame.java          -> seluruh tampilan GUI (Swing)
├── compile.sh
├── run.sh
└── README.md
```

## Ide Pengembangan Lanjutan (opsional, kalau ingin nilai plus)

- Ganti tokenizer dengan stemmer Bahasa Indonesia (misal library Sastrawi versi Java) supaya kata berimbuhan seperti "menyimpan" dan "simpan" dianggap sama.
- Simpan index ke file (serialization / JSON) supaya dokumen tidak hilang setiap aplikasi ditutup.
- Tambahkan highlight kata kunci pada cuplikan hasil pencarian.
- Pakai algoritma fuzzy matching (Levenshtein distance) untuk fitur "did you mean" saat kata kunci salah ketik.

## Catatan untuk Presentasi/Sidang

Poin-poin yang bisa kamu jelaskan saat demo/sidang:
- Kenapa HashMap dipilih untuk inverted index → kompleksitas O(1) untuk pencarian dokumen yang mengandung sebuah kata, dibanding O(n) kalau pakai array/list biasa.
- Kenapa BST dipilih untuk ranking → setiap pencarian baru membentuk BST baru dari kandidat dokumen, lalu reverse in-order traversal otomatis menghasilkan urutan dari skor tertinggi ke terendah, tanpa perlu sorting algorithm terpisah (Collections.sort).
- Kenapa Trie dipilih untuk autocomplete → pencarian semua kata berawalan sama jauh lebih efisien dibanding mengecek satu per satu seluruh vocabulary dengan `startsWith()`.
