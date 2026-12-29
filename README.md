# iTama — iPhone Experience for Android

Launcher Android bergaya iOS dengan Java. iTama mengganti pengalaman Home Screen Android melalui launcher default; sistem operasi dan layanan inti tetap Android.

**By Tama-ID**

## Target kompatibilitas

- Minimum Android: Android 10 (API 29)
- Bahasa utama: Java 17
- Compile SDK: 34
- Target SDK: 34
- Application ID: `com.tama.itama`

## Fitur dalam proyek

- Home Screen bergaya iPhone
- Dock dan ikon aplikasi
- Jam dan tanggal
- Pengaturan wallpaper
- Panel dan pintasan bergaya iOS
- Aplikasi pendamping bergaya iOS (fitur dan aksesnya mengikuti izin Android)
- Pemilih dokumen berbasis Android Storage Access Framework
- Pemilihan foto yang mendukung akses foto terbatas Android 14+

## Build APK melalui GitHub Actions

1. Unggah isi repositori ke GitHub.
2. Buka tab **Actions**.
3. Jalankan workflow **Rakit APK iTama** atau push ke branch `main`.
4. Unduh artifact `iTama-APK` setelah workflow selesai.

## Catatan kompatibilitas dan privasi

- Jadikan iTama sebagai aplikasi Home/launcher default melalui pengaturan Android.
- Beberapa fitur bergantung pada perangkat, sensor, aplikasi sistem, izin, dan kebijakan produsen.
- Akses SMS, foto, musik, aktivitas fisik, serta daftar aplikasi hanya bekerja jika izin yang relevan tersedia dan disetujui.
- Launcher meminta visibilitas aplikasi melalui deklarasi intent launcher di `<queries>`; izin luas `QUERY_ALL_PACKAGES` tidak digunakan.
- Aplikasi File menggunakan pemilih dokumen Android sehingga tidak meminta akses seluruh penyimpanan.
- Fitur SMS memerlukan izin khusus dan dapat dibatasi oleh kebijakan Android/Google Play; aplikasi Pesan bawaan tetap dapat digunakan untuk mengirim atau membalas SMS.
- iTama bukan iOS dan tidak mengganti Android System UI, firmware, atau sistem operasi perangkat.

## Status

Versi 1.2.0 — berisi perbaikan kompatibilitas penyimpanan, foto, kamera, dan pemutaran musik. Lihat [COMPATIBILITY_TESTS.md](COMPATIBILITY_TESTS.md) untuk batasan dan daftar pengujian yang wajib dilakukan. Versi ini belum boleh dianggap terverifikasi sebelum build CI dan pengujian perangkat fisik selesai. Build berhasil bukan pengganti pengujian di perangkat fisik.
