# Bagan (percobaan M0)

Editor draw.io offline di dalam aplikasi Android. Lihat `docs/PRD.md` dan `docs/DESIGN.md`.

## Build lewat GitHub Actions

1. Buat repository baru di GitHub.
2. Di Termux, dari folder ini:

       git init -b main
       git add .
       git commit -m "M0: editor offline"
       git remote add origin https://github.com/NAMA/REPO.git
       git push -u origin main

3. Buka tab **Actions**, tunggu "Build APK" selesai, unduh artifact `bagan-apk`, ekstrak, pasang.

Folder `.github` tersembunyi; pastikan ikut ter-commit.
Tiap build debug ditandatangani kunci yang berbeda, jadi hapus versi lama sebelum memasang yang baru.
Menghapus aplikasi ikut menghapus draf: simpan diagram ke berkas dulu.

## Sudah ada

- Editor offline (tanpa izin internet), tombol urungkan/ulangi native
- Baru, buka (`.drawio`, `.xml`, `.drawio.png`, `.drawio.svg`), simpan, ekspor PNG
- Draf otomatis dan pemulihan

## Belum ada

- Antarmuka Compose, beranda, picker shape native (M1 dan M2); panel di editor masih bawaan draw.io
- Ekspor PDF. Menu ekspor bawaan draw.io kemungkinan tidak bekerja di WebView; pakai tombol ekspor di bar atas

## Daftar uji di HP

- [ ] Editor muncul dalam mode pesawat
- [ ] Tambah shape, sambungkan, ubah warna
- [ ] Urungkan dan ulangi
- [ ] Simpan, tutup, buka lagi
- [ ] Matikan aplikasi tanpa menyimpan, draf kembali
- [ ] Ekspor PNG
- [ ] Sisip gambar dari galeri

Jika layar kosong, kirim log Actions atau `logcat` dengan filter `chromium`.

draw.io (c) JGraph, lisensi Apache 2.0. Proyek ini tidak berafiliasi dengan draw.io.
