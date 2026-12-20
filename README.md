# SiLumbung v3 - prototipe referensi UAS Algoritma & Struktur Data
Muhammad Nur Rahman; anggota kedua: [nama dan NIM]. Java 17+, satu gudang, seluruh data sintetis. Source inti ini merupakan referensi berbantuan AI; dosen mewajibkan mahasiswa menulis dan memahami sendiri struktur inti. Kerjakan ulang dan dokumentasikan kontribusi yang sebenarnya.

## Jalankan
Ekstrak ZIP, buka folder yang berisi `data`, `src`, dan `SiLumbung.jar`. Klik `run-console.bat` atau `run-gui.bat` di Windows, atau `java -jar SiLumbung.jar [--gui]`. Untuk compile dari source gunakan `build.bat` atau `sh build.sh` (JDK, bukan hanya JRE). Semua fitur konsol/GUI menuju `SiLumbungService.action`. Input konsol berupa field dipisahkan koma; GUI menyediakan dialog field. Data dibaca ulang saat startup, perubahan hanya dalam memori; tidak ada pembayaran nyata.

## Skenario demo yang dapat diulang
1. Mulai baru. Statistik: 24 batch, 12 request, 4 relawan, 10 simpul/15 sisi. Preview FEFO: R001 15 paket, B004=5 B002=8 B003=2, rute 17 menit. Commit, cek stok beras 35→20, antrean 12→11, giliran V002. Undo: kembali ke 35,12,V001; ledger menandai REVERSED.
2. Donasi uang: `C001,D010,200000,BUKTI1`. Buku kas Rp200000, stok tetap.
3. Pengadaan PASS: `PU001,Toko Pangan,BUKTI2,B025,BERAS_1KG,10,12000,2027-01-20`. Konfirmasi inspeksi. Saldo Rp80000, beras +10 paket. Pembelian berikutnya `PU002,Toko Pangan,BUKTI3,B026,BERAS_1KG,8,12000,2027-01-20` ditolak. Cari donatur D010: pembelian tidak tercatat sebagai donasi pangan donor.
4. Tutup jalan `G,H`, BFS H false, buka kembali `H,G`, BFS true. Rute J dapat ditampilkan lewat visualisasi rute. Evaluasi menunjukkan FIFO 10 tersalur/10 expired dan FEFO 20/0 pada skenario dua batch, bukan klaim dampak lapangan.
5. Uji pending: `B026,D010,BISKUIT,2,2026-12-15,2026-12-20,PENDING`; inspeksi `B026,PASS`. Penyesuaian stok `B026,1,Kemasan rusak` tercatat. Setelah batch habis, gunakan Arsip batch untuk memindahkannya dari list aktif tanpa kehilangan riwayat. Pengadaan PENDING juga tersedia; baru dapat dialokasikan setelah inspeksi PASS.

## Peta source
`SinglyLinkedList` inventaris dan ledger; `CircularLinkedList` rotasi; `CustomStack` undo; `CustomQueue` antrean dan BFS; `BinarySearchTree` donor; `WeightedGraph` adjacency/BFS/Dijkstra; `RecursiveOperations` dua rekap; `FoodMinHeap` FEFO; `PolicyEvaluation` eksperimen independen; `SiLumbungService` validasi dan commit; `Main` konsol; `SwingUI` GUI; `GraphPanel` visual rute. `docs/BLUEPRINT_REBUILD.md` adalah spesifikasi awal; rincian aktual dan deviasi di `docs/WORKFLOW_IMPLEMENTASI.md`.

## Verifikasi
`java -cp build uas.silumbung.Verification` dari root; pengujian GUI memerlukan display: `java -cp build uas.silumbung.GuiVerification` (Linux headless: xvfb-run). 82 pemeriksaan mesin lulus; log aktual di docs. Audit lengkap di docs/AUDIT_V3.md. GUI uji terarah melalui handler, navigasi semua sidebar, dashboard pada dua ukuran, tabel kas, penerima dan antrean, bukan semua klik/dialog. Data CSV sederhana tanpa quoting; semua SKU dari 4 kode tetap, seed cash kosong, master lokasi tetap. Jangan gunakan untuk operasi pangan atau uang nyata. Tidak ada jaminan bebas cacat; tidak ada penyimpanan lintas sesi, database atau pemulihan crash.
