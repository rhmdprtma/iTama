<div align="center">

# 📱 iTama

### iPhone Experience for Android

Launcher Android bergaya iOS, ditulis dengan Java.
Tampilannya iPhone, fungsinya tetap Android.

[![Download iTama](https://img.shields.io/badge/⬇️_Download_iTama-v1.4.0-007AFF?style=for-the-badge)](https://github.com/rhmdprtma/iTama/releases/latest)
[![Android](https://img.shields.io/badge/Android-10%2B-30D158?style=for-the-badge&logo=android&logoColor=white)](https://github.com/rhmdprtma/iTama/releases/latest)
[![Java](https://img.shields.io/badge/Java-17-FF9F0A?style=for-the-badge&logo=openjdk&logoColor=white)](#)

**[⬇️ Download APK terbaru](https://github.com/rhmdprtma/iTama/releases/latest)** · [Lihat semua versi](https://github.com/rhmdprtma/iTama/releases) · [Hasil tes kompatibilitas](COMPATIBILITY_TESTS.md)

</div>

---

## ✨ Fitur

- 📱 **Mode iPhone**: saklar di Pengaturan. Aktifkan untuk menjadikan iTama tampilan utama, nonaktifkan untuk kembali ke tampilan Android asli.
- 🏠 **Home Screen bergaya iOS**: ikon, dock, dan tata letak ala iPhone.
- ⚙️ **Pengaturan ala iOS**: profil, Wi-Fi, Bluetooth, Wallpaper, dan lainnya, terhubung ke pengaturan Android asli.
- 🖼️ **Wallpaper sendiri**: ganti latar Home Screen dari galeri.
- 🏷️ **Nama aplikasi**: bisa ditampilkan atau disembunyikan.
- 👁️ **Sembunyikan aplikasi**: tekan lama ikon untuk menghapusnya dari Home Screen, tampilkan lagi kapan saja dari Pengaturan.
- 🔔 **Badge notifikasi** dan widget bergaya iOS.
- 💬 **Pesan ala iMessage**: SMS asli kamu, ditampilkan dengan gaya iPhone.

## ⬇️ Cara Install

1. Tap tombol **Download iTama** di atas.
2. Download file `iTama-v1.4.0.apk`.
3. Buka file-nya, izinkan install dari sumber ini kalau diminta.
4. Buka iTama, masuk **Pengaturan**, aktifkan **Mode iPhone**.
5. Pilih **iTama** pada pop-up Android. Selesai, HP kamu jadi iPhone. 🍎

> Mau balik ke tampilan Android? Buka Pengaturan iTama, nonaktifkan **Mode iPhone**, lalu pilih launcher bawaan HP kamu.

## ⚠️ Muncul tulisan "Aplikasi diblokir" saat memasang?

Tenang, iTama aman. Tulisan itu muncul dari Google Play Protect, dan ini alasannya:

iTama punya aplikasi **Pesan** bawaan yang menampilkan SMS asli kamu dengan tampilan ala iPhone. Untuk itu iTama butuh izin membaca SMS. Google secara otomatis memblokir aplikasi dari luar Play Store yang meminta izin SMS, karena izin itu sering disalahgunakan aplikasi penipuan pencuri kode OTP.

iTama tidak mengirim SMS kamu ke mana pun. Semua kode iTama terbuka dan bisa diperiksa siapa saja di repo ini, termasuk bagian yang membaca SMS di `MessagesActivity.java`.

### Cara memasang

1. Buka **Play Store**, ketuk foto profil kamu.
2. Ketuk **Play Protect**, lalu ketuk ikon gir ⚙️.
3. Matikan **Pindai aplikasi dengan Play Protect**.
4. Pasang iTama seperti biasa.
5. Setelah iTama terpasang, **nyalakan lagi** Play Protect-nya dengan cara yang sama.

> Langkah 5 penting ya, supaya HP kamu tetap terlindungi dari aplikasi lain.

## 📋 Syarat

| | |
| --- | --- |
| Android | 10 ke atas (API 29+) |
| Ukuran | Ringan, satu file APK |
| Root | Tidak perlu |

## 🔄 Update

Download versi terbaru lalu install menimpa versi lama, data tidak hilang.
Pengguna versi sebelum v1.3.0 perlu uninstall dulu sekali saja, karena mulai v1.3.0 iTama memakai tanda tangan resmi.

## 🛠️ Dibangun Dengan

- Java 17, tanpa framework launcher pihak ketiga
- Android SDK 34
- GitHub Actions untuk build dan rilis otomatis

## 👤 Pembuat

**Tama-ID** ([@rhmdprtma](https://github.com/rhmdprtma))

---

<div align="center">

Dibuat dengan ☕ dan Java. Bukan produk Apple, tidak berafiliasi dengan Apple Inc.

</div>
