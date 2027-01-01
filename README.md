<p align="center">
  <img src="docs/banner.svg" alt="Arus untuk YouTube, TikTok, Instagram, dan Facebook di Android" width="100%">
</p>

<h1 align="center">Arus Downloader</h1>

<p align="center">
  <strong>Simpan video sebagai MP4 atau ambil audionya sebagai MP3.</strong><br>
  Tempel satu link atau unduh satu daftar ke folder yang sama.
</p>

<p align="center">
  <a href="https://github.com/Hiro778/arus-downloader/releases/download/v1.4/Arus-1.4-arm64.apk"><img src="https://img.shields.io/badge/Unduh_APK-v1.4-2055dd?style=for-the-badge&amp;logo=android&amp;logoColor=white" alt="Unduh APK Arus 1.4 untuk Android ARM64"></a>
  <br>
  <a href="https://github.com/Hiro778/arus-downloader/releases/tag/v1.4">Catatan rilis dan SHA-256</a>
</p>

<p align="center">
  <a href="build.gradle"><img alt="Versi aplikasi 1.4" src="https://img.shields.io/badge/versi-1.4-2055dd"></a>
  <img alt="Android 10 ke atas" src="https://img.shields.io/badge/Android-10%2B-168358?logo=android&amp;logoColor=white">
  <img alt="ARM64" src="https://img.shields.io/badge/ABI-arm64--v8a-3157aa">
  <a href="https://github.com/Hiro778/arus-downloader/stargazers"><img alt="GitHub stars" src="https://img.shields.io/github/stars/Hiro778/arus-downloader?style=flat"></a>
  <a href="https://github.com/Hiro778/arus-downloader/issues"><img alt="GitHub issues" src="https://img.shields.io/github/issues/Hiro778/arus-downloader"></a>
  <a href="LICENSE"><img alt="Lisensi MIT" src="https://img.shields.io/badge/lisensi-MIT-168358"></a>
</p>

<p align="center">
  <a href="#cara-pakai">Cara pakai</a> ·
  <a href="#facebook">Facebook</a> ·
  <a href="#instagram">Instagram</a> ·
  <a href="#mode-paralel">Mode paralel</a> ·
  <a href="#membatalkan-unduhan">Pembatalan</a> ·
  <a href="#spotify">Spotify</a> ·
  <a href="#riwayat">Riwayat</a> ·
  <a href="#membuat-apk">Membuat APK</a> ·
  <a href="#lisensi">Lisensi</a>
</p>

## Cara pakai

<img src="docs/beranda.png" align="right" width="235" alt="Beranda Arus 1.1 dengan YouTube dan MP4 terpilih, mode paralel, serta riwayat kosong">

Arus berjalan di perangkat **Android 10 atau lebih baru** dengan prosesor **ARM64**. [Unduh APK Arus 1.4](https://github.com/Hiro778/arus-downloader/releases/download/v1.4/Arus-1.4-arm64.apk), buka file yang diunduh, lalu ketuk **Instal**.

1. Salin link video dari YouTube, TikTok, Instagram, atau Facebook.
2. Buka Arus, pilih platform yang sesuai, lalu ketuk **Tempel**.
3. Pilih **MP4** untuk video atau **MP3** untuk audio.
4. Ketuk **Kualitas** dan pilih resolusi atau bitrate.
5. Ketuk **Unduh sekarang**. Setelah selesai, ketuk file di **Riwayat** untuk membukanya.

**Pilihan kualitas**

| Format | Pilihan |
| --- | --- |
| MP4 | Terbaik, 2160p, 1440p, 1080p, 720p, 480p, 360p |
| MP3 | 320, 256, 192, 128, 96 kbps |

Resolusi akhir mengikuti pilihan yang tersedia di sumber. Bitrate MP3 menentukan hasil konversi. Kualitas audio asli tetap membatasi hasilnya.

Untuk video, Arus memilih versi tanpa watermark jika tersedia. Watermark yang sudah tertanam di gambar bisa tetap terlihat.

<br clear="both">

## Facebook

Pilih **Facebook** dan tempel link Reel, Watch, atau postingan video publik. Pilih **MP4** untuk menyimpan video atau **MP3** untuk audionya. Atur kualitas, lalu ketuk **Unduh sekarang**.

Arus menerima link langsung serta link berbagi seperti `fb.watch`, `facebook.com/share/r/` dan `facebook.com/share/v/`. Jika link berbagi gagal, buka videonya di browser lalu salin alamat langsung. Link profil, video privat, dan konten yang perlu login tidak didukung.

Untuk beberapa video, aktifkan **Mode paralel** dan masukkan satu link Facebook per baris. Tekan **×** di samping satu link untuk membatalkannya tanpa menghentikan unduhan lain.

## Instagram

Pilih **Instagram**, tempel link Reel atau postingan video publik, lalu pilih **MP4** atau **MP3**. Arus mendukung link langsung seperti `https://www.instagram.com/reel/KODE/` dan `https://www.instagram.com/p/KODE/`. Ganti `KODE` dengan kode postingan. Jika link berbagi gagal, buka postingannya lalu salin alamat langsung.

Satu link mengambil satu video. Untuk carousel, Arus memakai nomor slide dari `img_index` di link. Jika tidak ada, Arus mencoba slide pertama. Pastikan slide yang dipilih berisi video. Foto, Story, profil, dan konten yang perlu login tidak didukung.

## Mode paralel

Misalnya, kamu ingin menyimpan **10 video TikTok ke satu folder**.

1. Pilih **TikTok** dan aktifkan **Mode paralel**.
2. Tempel 10 link HTTPS, satu per baris. Kamu juga bisa menekan **Tempel** berulang kali untuk menambahkan link.
3. Pilih **MP4** dan satu kualitas untuk seluruh antrean.
4. Ketuk **Unduh sekarang**. Arus memproses hingga tiga link sekaligus. Saat satu proses selesai, link berikutnya mulai diunduh.

Setiap antrean mendapat folder sendiri di `Download/Arus/`. Jika semua link berhasil, folder tersebut berisi 10 file. Untuk platform atau format lain, mulai antrean baru setelah antrean ini selesai.

## Membatalkan unduhan

- Ketuk **Batalkan unduhan** untuk satu link atau tombol **×** di samping link tertentu pada Riwayat.
- Untuk menghentikan seluruh antrean, ketuk **Batalkan semua** dan konfirmasi. File yang sudah selesai tetap tersimpan.
- Ketuk entri **Dibatalkan** untuk mengisi ulang link dan pengaturan, lalu ketuk **Unduh sekarang** untuk mencoba lagi.

## Spotify

1. Pilih **Spotify** dan tempel satu link lagu, album, playlist, acara, atau episode.
2. Ketuk **Buka di Spotify**. Jika aplikasi Spotify belum terpasang, Arus mencoba membuka link di browser.
3. Di aplikasi Spotify, ketuk **Unduh** untuk menyimpan konten secara offline. Untuk lagu tunggal, tambahkan dulu ke playlist.

Musik memerlukan Premium. Podcast bisa diunduh dengan akun gratis. Spotify mengelola unduhan, pembatalan, dan penyimpanan offline di aplikasinya. Arus tidak mengekspor lagu Spotify ke MP3. Lihat [panduan offline Spotify](https://support.spotify.com/us/article/Listen-offline/).

## Riwayat

- **Pantau progres** tiap link saat menunggu, mengunduh, mengonversi, atau menyimpan. Persentase muncul saat tersedia.
- **Buka file** dengan mengetuk unduhan yang selesai. Tekan lama untuk melihat detail dan lokasi folder.
- **Coba lagi** dengan mengetuk unduhan yang gagal. Arus mengisi ulang link dan pengaturannya. Periksa link, lalu ketuk **Unduh sekarang**.
- **Bersihkan** menghapus catatan riwayat dari aplikasi. File di penyimpanan tetap ada.

Jika unduhan gagal, pastikan platform sesuai, link bisa diakses, dan koneksi stabil. Video privat, pembatasan akses, atau perubahan pada layanan sumber dapat memengaruhi unduhan.

## Membuat APK

Siapkan Git, JDK 17, Android SDK Platform 35, dan Build Tools 35.0.0. Atur `ANDROID_HOME` ke direktori SDK atau isi `sdk.dir` di `local.properties`.

```sh
git clone https://github.com/Hiro778/arus-downloader.git
cd arus-downloader
```

**Windows PowerShell**

```powershell
.\gradlew.bat assembleDebug
```

**macOS atau Linux**

```sh
./gradlew assembleDebug
```

Build pertama membutuhkan internet. Gradle Wrapper menyiapkan Gradle 8.11.1. Tugas `prepareEngine` mengambil [yt-dlp 2026.12.12](https://github.com/yt-dlp/yt-dlp/releases/tag/2026.12.12) dan memeriksa SHA-256 sebelum pengemasan.

APK debug tersedia di `build/outputs/apk/debug/Arus-debug.apk`. Untuk memasangnya melalui ADB, hubungkan perangkat yang sudah mengizinkan USB debugging atau wireless debugging.

```sh
adb devices
adb install -r build/outputs/apk/debug/Arus-debug.apk
```

<details>
<summary>Menjalankan tes antarmuka di perangkat</summary>

Gunakan perangkat uji dengan Arus versi debug terpasang dan tanpa unduhan aktif. Di Windows, ganti `./gradlew` dengan `.\gradlew.bat`.

```sh
./gradlew assembleDebugAndroidTest
adb install -r -t build/outputs/apk/androidTest/debug/Arus-debug-androidTest.apk
adb shell am instrument -w id.arus.media.test/id.arus.media.UiCheck
```

Tes memeriksa pilihan sumber Spotify, pembatalan, input kosong, platform yang keliru, pilihan MP3, antrean simulasi 10 link, persentase transfer, dan tahap konversi. Hasil yang diharapkan adalah `result=PASS`. Tes tidak mengunduh media dari internet.

</details>

## Lisensi

Kode asli Arus Downloader menggunakan [lisensi MIT](LICENSE) © 2026 [Hiro778](https://github.com/Hiro778).

[yt-dlp](https://github.com/yt-dlp/yt-dlp), [youtubedl-android](https://github.com/JunkFood02/youtubedl-android), [FFmpeg](https://ffmpeg.org/) dan komponen pihak ketiga lainnya mengikuti lisensi masing-masing.

Gunakan Arus untuk konten milikmu atau yang diizinkan untuk diunduh. Arus merupakan proyek independen yang tidak berafiliasi dengan YouTube, TikTok, Spotify, Instagram, atau Facebook.
