# NadaKreasi — Catatan Rilis v0.1.0 sampai v0.2.1

NadaKreasi adalah aplikasi musik Linux dari Kreasi Apps, dibangun di atas modul `engine` Auvalys (GPL-3.0) dengan UI desktop Compose, pemutar mpv, nama dan ikon sendiri, dan tanpa server Auvalys.

## v0.2.1 — Sidebar bisa di-scroll

- Menu kiri sekarang bisa di-scroll di jendela kecil.
- Ukuran UI dan mode terang/gelap tetap bisa dijangkau setelah menu Unduhan dan Equalizer ditambahkan.
- Data unduhan dan pengaturan dari v0.2.0 tetap dipertahankan sesudah upgrade.

## v0.2.0 — Unduhan offline dan equalizer

- Unduh lagu dari daftar lagu atau player bar, lengkap dengan indikator progres.
- File tersimpan di `~/Music/NadaKreasi`.
- Halaman Unduhan untuk memutar lagu offline, membuka folder, melihat ukuran/path, dan menghapus file.
- Lagu yang sudah terunduh diputar dari file lokal lebih dulu; bila file lokal gagal, NadaKreasi fallback ke stream.
- Equalizer 10 band mpv, 31 Hz sampai 16 kHz, rentang −12 sampai +12 dB.
- Preset Flat, Bass, Vokal, Dangdut, Pop, Rock, Jazz, dan Treble.
- Slider custom tersimpan dan perubahan equalizer langsung terdengar tanpa restart aplikasi.

## v0.1.2 — Fallback stream dan filter musik AI

- Bila format stream pertama gagal diputar mpv, NadaKreasi otomatis mencoba format cadangan.
- Bila semua format awal gagal, URL stream di-refresh sekali dengan mengecualikan format yang sudah dicoba.
- Riwayat dan notifikasi lagu dicatat setelah lagu benar-benar mulai diputar.
- Filter musik AI aktif secara bawaan untuk Beranda, Jelajahi, pencarian, detail, antrean, dan radio.
- Filter dapat dimatikan dari sidebar. Favorit dan playlist lokal tidak disentuh.
- Batas filter: lagu AI yang tidak mengaku di judul, artis, album, atau deskripsi masih bisa lolos karena YouTube Music tidak menyediakan flag resmi AI-generated pada metadata yang diterima NadaKreasi.

## v0.1.1 — UI lebih rapi dan ukuran UI

- Mode terang dan gelap dirapikan dengan palet oranye Kreasi Apps.
- Teks, ikon, kartu, dan baris lagu diseragamkan.
- Statistik artis yang dobel atau terpotong dibersihkan.
- Menu Ukuran UI: Kecil, Normal, dan Besar.
- Pilihan tema dan ukuran UI tersimpan.

## v0.1.0 — Rilis Linux pertama

- Beranda dan Jelajahi.
- Pencarian lagu, album, artis, dan playlist tanpa login YouTube.
- Halaman album, artis, dan playlist.
- Pemutaran dengan mpv, antrean, radio, shuffle, dan repeat.
- Lirik tersinkron multi-sumber dengan baris aktif mengikuti lagu.
- Favorit, playlist lokal, riwayat, dan antrean persisten.
- MPRIS untuk kontrol media desktop.
- Notifikasi lagu.
- Satu instance dan autostart opsional.
- Paket `.deb` Linux Mint/Ubuntu amd64 dengan JRE terbundel.

## Memasang

Unduh `nadakreasi_0.2.1_amd64.deb` dari halaman Releases, lalu:

```bash
sudo apt install ./nadakreasi_0.2.1_amd64.deb
```

Paket bergantung pada `mpv`, `libnotify-bin`, dan `xdg-utils`; apt memasangnya otomatis.

SHA-256 v0.2.1:

```text
875b670a79f5388025cd446953183fe9699ff481c14d8d27dabc936571f15838
```

## Batas dan kredit

Fitur akun Auvalys, Dengar Bersama, Titik Temu, chat, Hi-Fi, cloud backup, dan login YouTube tidak termasuk karena server Auvalys tidak termasuk dalam source ini.

NadaKreasi diterbitkan di bawah GPL-3.0.

Kredit:

- Engine Auvalys oleh DAPZ.DEV
- Mirror source Auvalys oleh LehzzTeam
- Metrolist dan SongRec (GPL-3.0)
- yt-dlp (Unlicense)
- NadaKreasi desktop oleh Kreasi Apps

Nama dan logo Auvalys adalah merek DAPZ.DEV. NadaKreasi memakai nama dan ikon sendiri.
