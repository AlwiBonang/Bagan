# DESIGN: Bagan

Dokumen desain UI/UX dan teknis. Pasangan dari PRD.md (ID fitur merujuk ke sana).

## 1. Prinsip desain

1. **Kanvas adalah produk.** Kontrol muncul saat dibutuhkan, lalu menyingkir.
2. **Satu ibu jari cukup.** Aksi utama ada di bagian bawah layar HP.
3. **Konteks, bukan menu.** Pilihan yang tampil mengikuti apa yang dipilih.
4. **Tenang.** Permukaan datar, garis tipis, satu warna aksen.
5. **Tanpa emoji, satu set ikon, tanpa tumpukan kartu generik.**

## 2. Design token

### Warna

| Token | Terang | Gelap | Pakai |
|---|---|---|---|
| `bg.canvas` | `#F4F5F7` | `#111316` | Area di luar halaman |
| `bg.surface` | `#FFFFFF` | `#1A1D21` | Toolbar, sheet |
| `bg.subtle` | `#ECEEF1` | `#24282E` | Field, chip |
| `line` | `#DCDFE4` | `#31363D` | Pemisah |
| `text.primary` | `#16181C` | `#EDEFF2` | Teks utama |
| `text.secondary` | `#5A616B` | `#A2A9B4` | Teks bantu |
| `accent` | `#0B6E69` | `#4CC3BA` | Aksi utama, seleksi |
| `on.accent` | `#FFFFFF` | `#06302D` | Teks di atas aksen |
| `danger` | `#B3261E` | `#F2867F` | Hapus |

Warna diagram milik pengguna tidak diubah oleh tema, kecuali opsi "kanvas gelap adaptif".

### Tipografi

Font Inter; JetBrains Mono untuk XML dan kode.

| Gaya | Ukuran/tinggi | Bobot |
|---|---|---|
| Judul layar | 22/28 sp | 600 |
| Judul panel | 16/24 sp | 600 |
| Isi | 14/20 sp | 400 |
| Label | 12/16 sp | 500 |

### Ruang, bentuk, gerak

- Kelipatan 4 dp: 4, 8, 12, 16, 24, 32.
- Radius: 8 dp (kontrol), 12 dp (toolbar mengambang), 20 dp (sudut atas sheet).
- Bayangan hanya untuk elemen mengambang di atas kanvas.
- Animasi 150 ms (kontrol), 250 ms (sheet). Hormati pengaturan "kurangi animasi".
- Ikon: Phosphor Regular 24 dp; versi Fill hanya untuk status aktif.

## 3. Tata letak

### HP

```
+----------------------------------+
| <  Nama berkas  o   Undo Redo  : |  top bar 56dp
+----------------------------------+
|                                  |
|             KANVAS        [100%] |
|                                  |
|     [aksi konteks mengambang]    |
|                                  |
+----------------------------------+
| Hal 1 | Hal 2 | +                |  tab halaman
| Pilih Shape Garis Teks Gambar +  |  dock 64dp
+----------------------------------+
```

Titik di samping nama berkas berarti belum tersimpan.

### Tablet dan lanskap (lebar >= 840 dp)

```
+------+-------------+--------------------+-----------+
| Rail | Shape       |       KANVAS       | Inspector |
| 72dp | 280dp       |                    | 320dp     |
+------+-------------+--------------------+-----------+
```

Panel kiri dan kanan bisa diciutkan. Lebar 600-839 dp: hanya satu panel samping terbuka.

## 4. Layar

| Layar | Isi |
|---|---|
| Beranda | Pencarian, tab Terbaru / Favorit / Folder, grid thumbnail, tombol "Baru" |
| Templat | Chip kategori, grid pratinjau, "Diagram kosong" di posisi pertama |
| Editor | Lihat bagian 3 |
| Picker shape | Bottom sheet 3 tinggi (intip, setengah, penuh): pencarian, terakhir dipakai, kategori, grid 4 kolom |
| Inspector | Tab Gaya / Teks / Susun / Data |
| Layer | Daftar seret-urut dengan tombol tampil dan kunci |
| Ekspor | Format, opsi, pratinjau, tombol Bagikan dan Simpan |
| Riwayat versi | Linimasa, pratinjau, Pulihkan |
| Pengaturan | Tampilan, editor, bahasa, penyimpanan, lisensi |

### Status yang wajib dirancang

- **Kosong:** "Belum ada diagram" dengan tombol Baru dan Buka berkas.
- **Memuat:** kerangka editor native tampil dulu, kanvas menyusul.
- **Gagal buka:** sebutkan penyebab, tawarkan buka sebagai XML atau pilih berkas lain.
- **Gagal simpan:** banner tetap, draf aman di lokal, tombol "Simpan ke tempat lain".
- **Berkas berubah di luar:** pilih Muat ulang, Timpa, atau Simpan salinan.

## 5. Interaksi

| Gestur / input | Hasil |
|---|---|
| Ketuk | Pilih |
| Ketuk dua kali shape | Edit teks |
| Ketuk dua kali kanvas | Sisip cepat |
| Tekan lama elemen | Menu konteks |
| Tekan lama kanvas lalu seret | Pilih area |
| Seret panah arah | Sambung atau buat shape baru |
| Cubit / dua jari | Zoom / geser |
| Ketuk dua jari / tiga jari | Undo / redo |
| Stylus | Gambar atau pilih (bisa diatur), telapak diabaikan |
| Ctrl+Z, Ctrl+C, Ctrl+V, Ctrl+D, Delete, panah | Sama dengan draw.io |

Semua gestur punya padanan tombol. Handle seleksi terlihat 12 dp dengan area sentuh 48 dp.

**Bilah konteks**

- Shape: warna, teks, duplikat, hapus, lainnya.
- Garis: jenis garis, kepala panah, label, hapus.
- Multi-seleksi: rata, distribusi, grup, hapus.

## 6. Arsitektur

```
Compose UI
   |
ViewModel (StateFlow)
   |
Domain: use case
   |                     |
Repository           EditorBridge
(Room, SAF,             | pesan JSON
 DataStore)             v
                  WebView: host.html
                    iframe: draw.io + bridge.js
```

### Teknologi

| Bagian | Pilihan |
|---|---|
| Bahasa, UI | Kotlin, Jetpack Compose, Material 3 dengan token sendiri |
| Arsitektur | MVVM satu arah, Coroutines, Hilt |
| Data | Room (indeks, versi), DataStore (pengaturan) |
| Web | `androidx.webkit`: WebViewAssetLoader, WebMessageListener |
| Editor | `src/main/webapp` dari jgraph/drawio, dikunci pada satu tag rilis |
| Build | Gradle, GitHub Actions |

### Modul

```
app/
core/model  core/data  core/designsystem
editor/bridge  editor/web (aset draw.io)
feature/home  feature/editor  feature/export  feature/settings
```

## 7. Jembatan editor

Editor dimuat dalam mode embed dari aset lokal:

```
https://appassets.androidplatform.net/assets/drawio/index.html
  ?embed=1&proto=json&offline=1&configure=1
```

**Protokol embed bawaan**

| Arah | Pesan | Guna |
|---|---|---|
| Editor ke app | `configure`, `init` | Siap dikonfigurasi dan dimuati |
| App ke editor | `configure`, `load` | Kirim tema, font, XML |
| Editor ke app | `autosave`, `save` | XML terbaru |
| App ke editor | `export` | Minta PNG/SVG |

**Perintah tambahan (`bridge.js`)** untuk toolbar native. Protokol embed tidak mencakup ini, jadi skripnya memanggil API internal (`EditorUi`, `graph`):

```json
{"id":"42","type":"command","name":"undo","args":{}}
{"type":"state","selection":{"count":1,"kind":"vertex","style":{}},
 "canUndo":true,"canRedo":false,"zoom":1.0,"page":0}
```

Catatan untuk M0:

- `offline=1` melewati pemuatan plugin, jadi `bridge.js` disertakan langsung dalam aset dan cara mengaitkannya ke `EditorUi` harus dibuktikan dulu.
- Panel bawaan draw.io disembunyikan; dialog yang belum punya versi native diberi CSS sesuai token.
- API internal tidak berversi. Semua pemanggilan dikumpulkan di satu berkas.

## 8. Data dan penyimpanan

```
Document(id, uri, name, format, modifiedAt, hash, favorite, folderId, thumbPath, deletedAt)
Version(id, documentId, createdAt, path, size, label)
Draft(documentId, path, updatedAt)
Template(id, name, category, path, builtIn)
Library(id, name, path, enabled)
```

**Alur simpan**

1. Perubahan di editor memicu `autosave`.
2. Tunda 1 detik, tulis draf secara atomik (berkas sementara lalu ganti nama).
3. Tulis ke URI asal. SAF tidak menjamin penulisan atomik, jadi draf disimpan sampai hasil tulis diverifikasi.
4. Versi dibuat saat dibuka, saat simpan manual, dan tiap 10 menit jika ada perubahan (maksimal 50).

## 9. Ekspor

| Format | Cara |
|---|---|
| PNG, SVG, XML | Pesan `export` atau XML langsung |
| JPG | Konversi dari PNG di native |
| PDF | Render halaman di WebView terpisah lalu `PrintDocumentAdapter`; buktikan di M0 |

## 10. Keamanan

- Blokir semua navigasi dan permintaan jaringan di WebView; tautan dibuka di browser setelah konfirmasi.
- `allowFileAccess = false`; aset hanya lewat WebViewAssetLoader.
- WebMessageListener dibatasi ke satu origin; jangan pakai `addJavascriptInterface`.
- Berkas impor dianggap tidak tepercaya: batasi ukuran, validasi XML, nonaktifkan skrip dalam label.
- Token sinkronisasi (v2) dienkripsi dengan Android Keystore.

## 11. Pengujian

| Jenis | Cakupan |
|---|---|
| Unit | Repository, autosave, parser pesan |
| Kompatibilitas | Kumpulan `.drawio` acuan: buka, simpan, bandingkan model |
| UI | Compose test dan screenshot terang/gelap, HP/tablet |
| Perangkat | Android 8, 12, dan terbaru; RAM 3-4 GB |
| Ketahanan | Matikan proses saat menyimpan; hentikan renderer WebView |

## 12. Instruksi untuk AI coding / developer

- Kerjakan per milestone, mulai M0. Jangan lanjut sebelum kriteria selesai terpenuhi.
- Jangan ubah sumber draw.io; semua penyesuaian di `bridge.js`, konfigurasi, dan CSS.
- Jangan pakai nama atau logo draw.io. Sertakan lisensi Apache 2.0 dan atribusi.
