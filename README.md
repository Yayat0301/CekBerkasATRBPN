# Cek Berkas ATR/BPN (Android WebView)

Proyek Android Studio awal untuk membungkus halaman resmi https://www.atrbpn.go.id/cari-berkas.

## Fitur
- Tampilan fullscreen dengan toolbar sederhana
- Tombol kembali dan refresh
- Riwayat pencarian lokal (maksimum 30; tidak menyimpan field password/hidden)
- Preferensi kantor pertanahan dicatat di localStorage jika formulir memakai elemen select bernama
- Toggle tema aplikasi; mode gelap pada konten web memakai filter visual
- Indikator loading dan halaman offline

## Build APK
1. Buka folder proyek ini dengan Android Studio versi yang mendukung Android Gradle Plugin 8.9.2.
2. Tunggu Gradle Sync dan pasang Android SDK Platform 35 jika diminta.
3. Pilih Build > Build Bundle(s) / APK(s) > Build APK(s).
4. APK debug akan berada di `app/build/outputs/apk/debug/app-debug.apk`.

## Catatan penting
- Ini bukan aplikasi resmi ATR/BPN dan tidak berafiliasi dengan Kementerian ATR/BPN.
- Situs dapat berubah, menolak WebView, memakai proteksi anti-bot, atau membuka alur eksternal; kompatibilitas perlu diuji di perangkat.
- Riwayat pencarian disimpan lokal di WebView pada perangkat. Hindari menyimpan atau membagikan perangkat jika data pencarian bersifat pribadi.
- Karena situs adalah milik pihak ketiga, penggunaan nama/logo ATR/BPN sebagai identitas aplikasi publik atau distribusi Play Store perlu izin. Jangan menyatakan aplikasi ini resmi.
- Mode gelap adalah filter visual lokal, bukan tema resmi situs.
- Untuk pengalaman resmi, ATR/BPN juga menyediakan aplikasi Sentuh Tanahku.

## Build otomatis hanya dengan HP (GitHub Actions)
1. Buat akun atau masuk ke GitHub melalui browser HP.
2. Buat repository baru, misalnya `CekBerkasATRBPN`.
3. Upload seluruh isi folder proyek ini ke repository (termasuk folder tersembunyi `.github/workflows`). Pastikan file `build-apk.yml` berada di `.github/workflows/`.
4. Buka tab **Actions**, pilih workflow **Build APK**, lalu tekan **Run workflow** jika build belum otomatis berjalan.
5. Setelah status selesai/centang hijau, buka hasil run dan unduh artifact **CekBerkasATRBPN-debug-apk**. Ekstrak ZIP artifact untuk mendapatkan `app-debug.apk`.
6. Buka APK di HP dan izinkan instalasi dari sumber tersebut jika Android meminta.

Build cloud ini menghasilkan APK debug untuk pengujian, bukan APK rilis bertanda tangan untuk Play Store.
