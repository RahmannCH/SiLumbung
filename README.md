<p align="center">
  <img src="docs/readme/readme-banner.svg" alt="Banner SiLumbung" width="100%" />
</p>

<h1 align="center">SiLumbung</h1>

<p align="center">
  <strong>Prototipe referensi UAS Algoritma dan Struktur Data untuk satu gudang pangan.</strong><br>
  <em>Java 17, mode konsol dan GUI Swing, seluruh data sintetis.</em>
</p>

## Konteks

SiLumbung v3 adalah prototipe akademik, bukan sistem operasi gudang nyata. Source inti ini merupakan referensi berbantuan AI. Dosen mewajibkan mahasiswa menulis dan memahami sendiri struktur intinya, jadi repo ini dibaca sebagai bahan belajar dan pembanding, bukan bukti kontribusi final. Anggota kedua tim belum dicantumkan pada README lama dan sengaja tidak dikarang di sini.

## Konsep yang Dipelajari

Tujuh struktur data buatan sendiri dipakai pada peran yang berbeda:

| Struktur | Peran di SiLumbung |
|---|---|
| Singly linked list | Inventaris batch dan ledger |
| Circular linked list | Rotasi giliran relawan |
| Custom stack | Undo transaksi |
| Custom queue | Antrean request dan BFS graf |
| Binary search tree | Pencarian donatur |
| Weighted graph | Jaringan lokasi, BFS, dan Dijkstra |
| Min heap | Pemilihan batch FEFO, yang kedaluwarsa lebih dulu keluar lebih dulu |

Ditambah operasi rekursif untuk dua rekap, evaluasi kebijakan FIFO lawan FEFO, dan satu lapisan service yang memvalidasi lalu commit semua aksi konsol maupun GUI.

## Fitur

- Statistik awal skenario demo: 24 batch, 12 request, 4 relawan, graf 10 simpul dan 15 sisi.
- Preview alokasi FEFO sebelum commit, lalu undo yang menandai ledger sebagai REVERSED.
- Donasi uang, pengadaan dengan inspeksi PASS atau PENDING, dan penyesuaian stok tercatat.
- Tutup dan buka jalan pada graf, cek keterjangkauan dengan BFS, dan visualisasi rute di GUI.
- Arsip batch habis tanpa kehilangan riwayat.
- Perbandingan FIFO dan FEFO pada skenario dua batch. Angka perbandingannya hasil skenario uji, bukan klaim dampak lapangan.

## Menjalankan

Prasyarat: Java 17 atau lebih baru. Compile dari source butuh JDK, bukan hanya JRE.

```bash
git clone https://github.com/RahmannCH/SiLumbung.git
cd SiLumbung
java -jar SiLumbung.jar          # mode konsol
java -jar SiLumbung.jar --gui    # mode GUI Swing
```

Di Windows tersedia `run-console.bat` dan `run-gui.bat`. Compile ulang memakai `build.bat` atau `sh build.sh`.

Input konsol berupa field dipisahkan koma. GUI menyediakan dialog field untuk aksi yang sama.

## Contoh Skenario Demo

Urutan berikut tertulis pada README lama sebagai skenario yang dapat diulang dari data awal:

1. Preview FEFO untuk request R001 sejumlah 15 paket mengambil B004 sebanyak 5, B002 sebanyak 8, dan B003 sebanyak 2, dengan rute 17 menit. Sesudah commit stok beras berubah 35 menjadi 20, antrean 12 menjadi 11, dan giliran berpindah ke V002. Undo mengembalikan ketiganya.
2. Donasi uang dengan input `C001,D010,200000,BUKTI1` menambah buku kas tanpa mengubah stok.
3. Menutup jalan `G,H` membuat BFS ke H bernilai false, membuka kembali `H,G` membuatnya true lagi.

<p align="center">
  <img src="docs/readme/01-dashboard-gui.svg" alt="Dashboard GUI SiLumbung" width="100%" />
</p>

*Dashboard GUI Swing: stok layak 179 paket, saldo simulasi Rp0, 12 permintaan menunggu, 4 batch mendekati kedaluwarsa.*

<p align="center">
  <img src="docs/readme/02-preview-fefo.svg" alt="Preview FEFO SiLumbung" width="100%" />
</p>

*Preview FEFO untuk request R001 sebelum commit.*

<p align="center">
  <img src="docs/readme/03-visualisasi-rute.svg" alt="Visualisasi rute SiLumbung" width="100%" />
</p>

*Visualisasi graf rute minimum dari gudang G ke J, 17 menit.*

<p align="center">
  <img src="docs/readme/04-konsol-skenario.svg" alt="Skenario konsol SiLumbung" width="100%" />
</p>

*Skenario konsol yang sama: statistik awal, preview FEFO, commit distribusi, lalu statistik sesudahnya.*

## Struktur Source

```text
SiLumbung/
├── src/          # Source Java, paket uas.silumbung
├── data/         # Data awal sintetis
├── docs/         # Blueprint, workflow implementasi, audit v3
├── tests/        # Bahan verifikasi
├── SiLumbung.jar # Hasil build yang bisa dijalankan
├── build.bat / build.sh
└── run-console.* / run-gui.*
```

`docs/BLUEPRINT_REBUILD.md` adalah spesifikasi awal. Rincian aktual dan deviasinya ada di `docs/WORKFLOW_IMPLEMENTASI.md`, auditnya di `docs/AUDIT_V3.md`.

## Verifikasi

```bash
java -cp build uas.silumbung.Verification
java -cp build uas.silumbung.GuiVerification   # butuh display, Linux headless memakai xvfb-run
```

Dijalankan ulang pada 27 Desember 2026 dengan JDK 21: compile source dan tests lulus, Verification mencetak TOTAL PASS 82, dan GuiVerification di bawah Xvfb mencetak PASS untuk preview, distribusi, undo, pembaruan statistik, donasi uang, buku kas, navigasi dan tabel kas, render graf, 9 navigasi, dashboard dua ukuran, serta tabel master penerima dan antrean. Itu uji terarah lewat handler, bukan uji semua klik dan dialog.

## Status dan Batasan

- Status: prototipe referensi UAS v3, arsip akademik.
- Data dibaca ulang saat startup dan perubahan hanya hidup di memori. Tidak ada database, penyimpanan lintas sesi, atau pemulihan crash.
- CSV sederhana tanpa quoting, SKU dari 4 kode tetap, master lokasi tetap, seed kas kosong.
- Jangan dipakai untuk operasi pangan atau uang nyata. Tidak ada pembayaran nyata dan tidak ada jaminan bebas cacat.
- Identitas anggota kedua belum dilengkapi pemilik repo.

## Lisensi

Belum ditetapkan. Ini tugas berdua, jadi lisensi menunggu kesepakatan kedua anggota.
