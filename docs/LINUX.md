# NadaKreasi untuk Linux

NadaKreasi adalah aplikasi desktop Linux dari Kreasi Apps yang dibangun di atas modul `engine` Auvalys. Nama dan ikon NadaKreasi adalah identitas Kreasi Apps; Auvalys dan logonya adalah merek DAPZ.DEV.

## Status

Versi `0.2.1` adalah MVP untuk Linux Mint/Ubuntu x86_64:

- Beranda dan Jelajahi
- Pencarian lagu, album, artis, dan playlist
- Halaman album, artis, dan playlist
- Pemutaran dengan mpv, antrean, radio, acak, dan ulangi
- Coba format stream cadangan dan refresh URL otomatis bila mpv gagal memutar
- Lirik tersinkron
- Favorit, playlist lokal, riwayat, dan antrean persisten
- MPRIS dan notifikasi lagu
- Satu instance dan autostart opsional
- Tema terang/gelap dan ukuran UI Kecil/Normal/Besar yang tersimpan
- Unduhan offline ke `~/Music/NadaKreasi`, diputar dari file lokal lebih dulu
- Equalizer 10 band mpv dengan preset Flat/Bass/Vokal/Dangdut/Pop/Rock/Jazz/Treble dan custom tersimpan
- Saring musik AI aktif secara bawaan untuk Beranda, Jelajahi, pencarian, detail, antrean, dan radio; bisa dimatikan dari sidebar
- Paket `.deb` dengan JRE terbundel

Fitur akun Auvalys, Dengar Bersama, Titik Temu, chat, Hi-Fi, dan cloud backup tidak diaktifkan karena servernya tidak termasuk dalam source ini. Login YouTube juga belum termasuk MVP.

## Memasang

Paket `.deb` membutuhkan:

- `mpv`
- `libnotify-bin` untuk notifikasi lagu
- `xdg-utils`

Di Linux Mint/Ubuntu:

```bash
sudo apt install ./nadakreasi_0.2.1_amd64.deb
```

Bila apt meminta dependensi tambahan, jalankan:

```bash
sudo apt --fix-broken install
```

## Membangun dari source

Butuh JDK 17 atau lebih baru dan Gradle 9.7.1.

Desktop saja, tanpa Android SDK:

```bash
gradle :desktop:compileKotlin
gradle :desktop:test
gradle :desktop:packageDeb
```

Hasil paket berada di:

```text
desktop/build/compose/binaries/main/deb/
```

Smoke test engine tanpa membuka UI:

```bash
gradle :desktop:run --args="--smoke-search Sheila On 7"
```


## Data lokal

NadaKreasi mengikuti XDG:

- Data: `$XDG_DATA_HOME/nadakreasi` atau `~/.local/share/nadakreasi`
- Konfigurasi: `$XDG_CONFIG_HOME/nadakreasi` atau `~/.config/nadakreasi`
- Cache: `$XDG_CACHE_HOME/nadakreasi` atau `~/.cache/nadakreasi`

Database lokal menyimpan favorit, playlist, riwayat, antrean, pengaturan, dan lirik tersimpan.

## Lisensi dan kredit

Kode turunan ini diterbitkan di bawah GPL-3.0. Lihat `LICENSE` dan `NOTICE.md`.

Kredit:

- Auvalys oleh DAPZ.DEV
- Mirror source oleh LehzzTeam
- NadaKreasi desktop oleh Kreasi Apps
