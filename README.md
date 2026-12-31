# NadaKreasi

NadaKreasi adalah aplikasi musik Linux dari Kreasi Apps. Aplikasi ini dibangun di atas modul `engine` Auvalys (GPL-3.0) dengan UI desktop Compose, pemutar mpv, nama dan ikon sendiri, dan tanpa server Auvalys.

## Fitur

- Beranda, Jelajahi, pencarian, album, artis, dan playlist tanpa login YouTube
- Antrean, radio, shuffle, repeat, favorit, playlist lokal, riwayat, dan antrean persisten
- Lirik tersinkron multi-sumber
- Unduhan offline ke `~/Music/NadaKreasi`, diputar dari file lokal lebih dulu
- Equalizer 10 band mpv dengan preset dan custom tersimpan
- Filter musik AI aktif secara bawaan, bisa dimatikan
- Tema terang/gelap, ukuran UI Kecil/Normal/Besar, sidebar bisa di-scroll
- MPRIS, notifikasi lagu, autostart opsional, dan satu instance
- Paket `.deb` Linux Mint/Ubuntu amd64 dengan JRE terbundel

## Memasang

Unduh `.deb` dari halaman Releases, lalu:

```bash
sudo apt install ./nadakreasi_0.2.1_amd64.deb
```

Paket bergantung pada `mpv`, `libnotify-bin`, dan `xdg-utils`; apt memasangnya otomatis.

## Membangun dari source

Butuh JDK 17 atau lebih baru dan Gradle 9.7.1.

```bash
gradle :desktop:test
gradle :desktop:packageDeb
```

Hasil paket berada di `desktop/build/compose/binaries/main/deb/`.

Detail Linux, data lokal, dan batas fitur ada di [`docs/LINUX.md`](docs/LINUX.md).

## Lisensi dan kredit

NadaKreasi diterbitkan di bawah GPL-3.0; lihat [`LICENSE`](LICENSE) dan [`NOTICE.md`](NOTICE.md).

- Engine Auvalys oleh DAPZ.DEV
- Mirror source Auvalys oleh LehzzTeam
- Metrolist dan SongRec (GPL-3.0)
- yt-dlp (Unlicense)
- NadaKreasi desktop oleh Kreasi Apps

Nama dan logo Auvalys adalah merek DAPZ.DEV. NadaKreasi memakai nama dan ikon sendiri dan tidak memakai server Auvalys.
