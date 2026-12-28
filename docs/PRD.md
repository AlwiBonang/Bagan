# PRD: Bagan, editor diagram untuk Android

Nama "Bagan" adalah nama kerja. Versi dokumen 1.0, 28 Desember 2026.

## 1. Ringkasan

Bagan adalah aplikasi Android untuk membuat dan mengedit diagram, dengan kemampuan setara app.diagrams.net (draw.io), antarmuka yang dirancang ulang untuk layar sentuh, dan tetap berfungsi penuh tanpa internet.

## 2. Keputusan utama

| Keputusan | Pilihan | Alasan |
|---|---|---|
| Mesin diagram | Editor draw.io dibundel di dalam aplikasi, dijalankan di WebView | Satu-satunya jalan realistis menuju fitur yang setara. Menulis ulang mesinnya secara native butuh waktu bertahun-tahun |
| Antarmuka | Native, Kotlin + Jetpack Compose | Tampilan modern dan gestur yang nyaman di HP |
| Format file | `.drawio` asli | Bisa dibuka bolak-balik dengan app.diagrams.net |
| Mode kerja | Offline-first, tanpa akun | Data pengguna tetap di perangkat |

## 3. Batasan "sama persis"

| Hal | Kondisi | Sikap Bagan |
|---|---|---|
| Nama dan logo draw.io | Merek terdaftar, tidak boleh dipakai | Nama, logo, dan ikon sendiri |
| Ikon dan stencil | Ada syarat tambahan di README draw.io (antara lain larangan untuk produk Atlassian) | Cantumkan atribusi, periksa lisensi tiap set pihak ketiga |
| Kolaborasi real-time | Tidak tersedia pada versi yang di-host sendiri | Di luar v1. Perlu server sendiri (v2) |
| Ekspor VSDX | Tidak tersedia di editor open source | Tidak dijanjikan. Impor Visio tetap didukung |
| Ekspor PDF | Editor memakai dialog cetak browser jika tidak ada server ekspor | Dibuat lewat jalur native Android |

## 4. Tujuan dan ukuran keberhasilan

| Tujuan | Ukuran |
|---|---|
| Kompatibel | 100% berkas uji `.drawio` terbuka dan tersimpan ulang tanpa elemen hilang |
| Cepat | Editor siap dalam < 3 detik (cold start, HP RAM 4 GB) |
| Lancar | Geser dan zoom >= 45 fps pada diagram 500 elemen |
| Aman dari kehilangan data | Autosave <= 2 detik setelah perubahan terakhir |
| Mudah dipakai | Pengguna baru membuat flowchart 5 node dalam < 2 menit |
| Stabil | Crash-free session >= 99,5% |

**Bukan tujuan v1:** iOS, akun dan server sendiri, kolaborasi real-time, plugin pihak ketiga, generator AI.

## 5. Pengguna

| Persona | Kebutuhan |
|---|---|
| Mahasiswa / pelajar | Flowchart, UML, ERD untuk tugas, ekspor PNG/PDF |
| Developer | Arsitektur, sequence diagram, Mermaid, SQL ke ERD |
| Network / DevOps | Topologi jaringan, ikon cloud, rak server |
| Analis bisnis | BPMN, org chart, swimlane |
| Pengguna tablet | Stylus, keyboard, mouse, layar lebar |

## 6. Kebutuhan fungsional

Prioritas: **P0** wajib untuk rilis pertama, **P1** wajib untuk v1.0, **P2** setelah v1.0.

### 6.1 File dan proyek

| ID | Fitur | P |
|---|---|---|
| F-01 | Buat, buka, simpan, simpan sebagai, ganti nama, duplikat, hapus | P0 |
| F-02 | Beranda: berkas terbaru, favorit, folder, pencarian, urutkan, thumbnail | P0 |
| F-03 | Autosave dan pemulihan draf setelah aplikasi mati | P0 |
| F-04 | Akses berkas lewat Storage Access Framework (termasuk Drive/OneDrive yang muncul di pemilih berkas) | P0 |
| F-05 | Buka berkas dari aplikasi lain (intent) dan bagikan | P0 |
| F-06 | Riwayat versi lokal (snapshot, pratinjau, pulihkan) | P1 |
| F-07 | Tempat sampah 30 hari | P1 |
| F-08 | Galeri templat per kategori dan templat buatan sendiri | P1 |
| F-09 | Sinkronisasi GitHub, GitLab, Dropbox | P2 |

### 6.2 Kanvas dan navigasi

| ID | Fitur | P |
|---|---|---|
| K-01 | Zoom cubit, geser dua jari, pas-ke-layar, persentase zoom | P0 |
| K-02 | Grid, snap, guide perataan, satuan dan ukuran halaman | P0 |
| K-03 | Multi-halaman: tambah, urutkan, duplikat, ganti nama | P0 |
| K-04 | Outline / minimap | P1 |
| K-05 | Penggaris, tampilan halaman, warna dan gambar latar | P1 |
| K-06 | Mode presentasi dan mode baca saja (lightbox) | P1 |

### 6.3 Shape dan library

| ID | Fitur | P |
|---|---|---|
| S-01 | Seluruh library bawaan: General, Flowchart, UML, ER, BPMN, jaringan, AWS, Azure, GCP, Cisco, rak, elektro, denah, mockup, dll. | P0 |
| S-02 | Pencarian shape, favorit, terakhir dipakai | P0 |
| S-03 | Aktif/nonaktifkan library | P0 |
| S-04 | Scratchpad | P1 |
| S-05 | Library kustom: buat, impor, ekspor | P1 |
| S-06 | Edit shape kustom (stencil XML) | P2 |
| S-07 | Sisip gambar dari galeri, kamera, atau URL; SVG | P0 |

### 6.4 Penyuntingan

| ID | Fitur | P |
|---|---|---|
| E-01 | Pilih tunggal, multi, area (lasso), pilih semua node/garis | P0 |
| E-02 | Pindah, ubah ukuran, putar, balik | P0 |
| E-03 | Potong, salin, tempel, duplikat, undo, redo | P0 |
| E-04 | Sambung otomatis lewat panah arah, titik koneksi, waypoint | P0 |
| E-05 | Gaya garis: lurus, ortogonal, melengkung, isometrik; kepala panah; animasi alir | P0 |
| E-06 | Grup, ungroup, masuk/keluar grup, kunci | P0 |
| E-07 | Urutan tumpuk, rata, distribusi, samakan ukuran | P0 |
| E-08 | Kontainer, swimlane, tabel (baris dan kolom), collapse/expand | P1 |
| E-09 | Gambar bebas dengan jari atau stylus, mode sketsa | P1 |
| E-10 | Cari dan ganti teks | P1 |

### 6.5 Format

| ID | Fitur | P |
|---|---|---|
| G-01 | Isian, gradien, garis, ketebalan, putus-putus, opasitas, bayangan, sudut bulat | P0 |
| G-02 | Teks: font, ukuran, warna, B/I/U, perataan, spasi, posisi label, wrap | P0 |
| G-03 | Palet, preset gaya, salin/tempel gaya, jadikan gaya default | P0 |
| G-04 | Font kustom | P1 |
| G-05 | Edit style string mentah | P1 |
| G-06 | Teks HTML dan rumus matematika (MathJax) | P1 |

### 6.6 Lanjutan

| ID | Fitur | P |
|---|---|---|
| L-01 | Layer: tambah, urutkan, sembunyikan, kunci, pindahkan elemen | P0 |
| L-02 | Tag dan filter tampilan | P1 |
| L-03 | Data/metadata shape, placeholder, tooltip | P1 |
| L-04 | Tautan dan aksi interaktif (ke halaman, URL, tampil/sembunyi) | P1 |
| L-05 | Layout otomatis: hierarki, pohon, organik, lingkaran | P1 |
| L-06 | Sisip dari Mermaid, PlantUML, CSV, SQL, teks | P1 |
| L-07 | Edit XML diagram | P1 |
| L-08 | Komentar lokal | P2 |

### 6.7 Impor dan ekspor

| ID | Fitur | P |
|---|---|---|
| X-01 | Buka `.drawio`, `.xml`, `.drawio.png`, `.drawio.svg` | P0 |
| X-02 | Ekspor PNG (skala, transparan, sertakan diagram, border) | P0 |
| X-03 | Ekspor SVG, JPG, XML | P0 |
| X-04 | Ekspor PDF (halaman aktif atau semua, ukuran kertas) dan cetak | P1 |
| X-05 | Impor Visio `.vsdx`/`.vsd`, Gliffy, Lucidchart, CSV | P1 |
| X-06 | Ekspor HTML dan URL | P2 |

### 6.8 Pengaturan

| ID | Fitur | P |
|---|---|---|
| P-01 | Tema terang, gelap, ikut sistem | P0 |
| P-02 | Bahasa Indonesia dan Inggris | P0 |
| P-03 | Pintasan keyboard, mouse, stylus (termasuk penolakan telapak) | P1 |
| P-04 | Konfigurasi editor (JSON), cadangkan dan pulihkan pengaturan | P2 |

## 7. Alur utama

1. **Buat:** Beranda > Baru > pilih templat atau kosong > editor > autosave.
2. **Edit berkas orang lain:** ketuk `.drawio` di pengelola berkas > buka di Bagan > edit > simpan ke lokasi asal.
3. **Bagikan:** editor > Bagikan > pilih format > pratinjau > kirim lewat share sheet.

## 8. Kebutuhan non-fungsional

- Android 8.0 (API 26) ke atas. HP, tablet, lipat, mode layar terbagi.
- Seluruh fitur P0 jalan di mode pesawat.
- Tidak ada analitik atau unggahan diagram tanpa persetujuan.
- WebView tidak boleh memuat halaman dari internet.
- Aksesibilitas: target sentuh 48 dp, label TalkBack pada UI native, kontras WCAG AA.
- Ukuran unduhan target < 80 MB (diukur pada M0).

## 9. Milestone

| M | Isi | Kriteria selesai |
|---|---|---|
| M0 | Spike: editor offline di WebView, jembatan native, ukur performa dan ukuran APK | Buka, edit, simpan di mode pesawat. Perintah undo dari tombol native bekerja |
| M1 | Beranda, SAF, autosave, pemulihan | F-01 sampai F-05 lolos uji |
| M2 | Editor native: toolbar, gestur, picker shape | K-01 sampai K-03, S-01 sampai S-03, E-01 sampai E-04 |
| M3 | Panel format, layer, halaman | Semua P0 bagian E, G, L |
| M4 | Ekspor dan impor | X-01 sampai X-05 |
| M5 | Fitur lanjutan P1 | Semua P1 |
| M6 | Tablet, aksesibilitas, performa, beta, rilis | Ukuran di bagian 4 tercapai |

Setiap milestone: build lolos di GitHub Actions, diuji di perangkat asli, lalu commit.

## 10. Risiko

| Risiko | Mitigasi |
|---|---|
| Sentuhan di editor web terasa canggung | Uji di M0; atur ulang ukuran handle dan gestur lewat jembatan |
| API internal draw.io berubah | Kunci satu versi rilis; upgrade terjadwal dengan uji regresi |
| Diagram besar boros memori | Batas peringatan, tes dengan 2.000 elemen, pulihkan proses WebView yang mati |
| Cakupan terlalu besar | Rilis bertahap menurut prioritas |

## 11. Pertanyaan terbuka

1. Nama final dan ikon aplikasi?
2. Gratis, sekali bayar, atau open source?
3. Sinkronisasi cloud mana yang paling dibutuhkan setelah v1?

## Referensi

- https://github.com/jgraph/drawio/wiki/FAQ
- https://www.drawio.com/docs/features/
