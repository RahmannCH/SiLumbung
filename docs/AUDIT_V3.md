# Audit teknis SiLumbung v3
Tanggal audit: 18 Desember 2026 (WITA). Basis: paket v2 dan brief UAS 11 halaman. Semua data dan transaksi sintetis.

## Temuan, tindakan dan regresi
| Temuan | Tindakan | Verifikasi |
|---|---|---|
| Delete linked list hanya diuji terpisah | Arsip batch habis menggunakan delete dan append; ID tetap dicadangkan, referensi donor tetap dibaca | Arsip, reuse ID, stok positif |
| Inspeksi pembelian hanya PASS | Pengadaan PENDING, kas berkurang saat pembelian, stok tidak layak sampai PASS | Pengadaan pending dan inspeksi |
| PASS tidak dapat dikarantina | PASS -> FAIL, FAIL tidak dibuka kembali | Karantina, penolakan reaktivasi |
| Inspeksi baru menerima batch kedaluwarsa | Tolak PASS pada tanggal kedaluwarsa atau sesudahnya; seed historis tetap dapat dibaca | Dua kasus tanggal |
| Nonaktif donor mengubah bentuk BST | replace pada node yang sama | Referensi root tidak berubah |
| Preview tergantung kapasitas undo | Hanya commit memeriksa stack penuh | Preview/commit tanpa mutasi |
| Heap menerima input invalid | Validasi sebelum mutasi, bersihkan referensi lama | Null dan ukuran invalid |
| Evaluator menerima tanggal mundur/permintaan negatif | Validasi panjang, urutan, SKU tunggal; agregat long | Dua regresi |
| Rute tidak ada menghasilkan null | Pesan operator eksplisit | Graf putus |
| Input kontrol dan terlalu panjang | Pembatasan 160 karakter per field dan alasan | Input tab ditolak |
| Konsol gagal startup tanpa konteks | Pesan tentang direktori data dan detail error | Kompilasi dan demo CLI |
| UI kurang membedakan aksi | Indikator baca/mutasi, dialog konfirmasi distribusi dan tindakan destruktif | Uji handler, belum semua dialog |
| Dashboard teks, sidebar tanpa state, kolom sempit | Metrik aktual, sidebar aktif, tabel bertipe dengan lebar isi, scroll dashboard | Screenshot 1260x800 dan 1000x680; navigasi sembilan modul |
| Graf koordinat tetap tanpa legenda | Skala panel dan legenda | Render graf seed |

## Pemetaan brief P09-P15
P09: total dan expiring, base case null. P10: insertFirst, insertLast, search, display, delete melalui arsip batch nol. P11: insert/delete/current/next pada rotasi relawan. P12: push/pop/peek/isEmpty/isFull/clear. P13: enqueue/dequeue/isEmpty/isFull/clear/print dan restoreFront untuk undo. P14: insert/search/min/max dan tiga traversal; delete dua anak. P15: adjacency list, BFS custom queue dan Dijkstra PriorityQueue yang diizinkan. Pengayaan: heap FEFO, BST delete, Swing, deteksi graf tak terhubung. Dataset: 24 batch utama, 10 vertex/15 sisi. Satu kelas per file, package uas.silumbung, Java target 17. Tidak ada PPT pada paket sesuai pembaruan informasi mahasiswa. Brief tertulis tetap mencantumkan proposal/presentasi/log; konfirmasi kepada dosen jika ketentuan lisan berbeda.

## Bukti dan batasan
82 pemeriksaan mesin, 40 graf acak / 1.440 pasangan (Floyd-Warshall). Uji Swing pada EDT melalui handler dan tombol navigasi; bukan end-to-end semua modal. CLI menjalankan preview, commit dan undo melalui menu. Screenshot berasal dari aplikasi yang dirender. Tidak ada pengujian lapangan, transaksi uang nyata, database, persistensi, keamanan pangan otomatis, jaminan bebas bug, pemulihan crash, atau validasi Windows native. ID dan riwayat hanya berlaku dalam sesi. Pengadaan PENDING adalah pangan telah diterima, belum diperiksa; bukan pemesanan sebelum diterima. Pembatalan keuangan tidak tersedia. Program memakai model pengiriman hari yang sama dan relawan selalu tersedia. Pengujian menggunakan JDK 21 --release 17; uji ulang pada JDK 17 dan laptop mahasiswa. Data CSV sederhana tanpa kutip/koma di field. Semua log kontribusi, tautan GitHub dan video, serta identitas kedua harus diisi secara nyata. Kode merupakan referensi AI, struktur inti wajib ditulis dan dipahami mahasiswa.

## Referensi yang diperiksa
- Bappenas, 9 Juni 2021: https://lcdi-indonesia.id/bappenas-jabarkan-pentingnya-kelola-food-loss-and-waste-untuk-pembangunan-rendah-karbon-dan-ekonomi-sirkular/ (periode 2000-2019, 23-48 juta ton/tahun).
- Suárez dkk. (2024): https://doi.org/10.1016/j.orp.2024.100304 (FEFO, bukan replikasi optimisasi multiobjektif).
- FOI: https://foodbankindonesia.org/hubungi-kami/ (jalur uang/pangan).
- BPOM: https://pekanbaru.pom.go.id/berita/ayo-cek-klik-sebelum-belanja-2 (prinsip cek kemasan, label, izin edar sesuai ketentuan, kedaluwarsa).
- UN: https://sdgs.un.org/goals/goal2 dan https://sdgs.un.org/goals/goal12 (2.1 dan 12.3).
- Princeton: https://algs4.cs.princeton.edu/24pq/ ; https://algs4.cs.princeton.edu/32bst/ ; https://algs4.cs.princeton.edu/44sp/ (heap, BST, shortest path).
- Oracle: https://docs.oracle.com/en/java/javase/17/docs/api/java.desktop/javax/swing/package-summary.html (EDT).
- Format mengikuti permintaan mahasiswa (A4, margin kiri 4, atas/kanan/bawah 3 cm, TNR 12, spasi 1,5, teks hitam); pembanding Pedoman Karya Ilmiah Universitas Nusa Putra, bukan pedoman resmi ULM: https://pgsd.nusaputra.ac.id/wp-content/uploads/2025/03/Pedoman-Penulisan-Karya-Ilmiah-2023.pdf .
