<div align="center">

# 🧪 iTama Compatibility Tests

### Kompatibilitas dan pemeriksaan rilis

[[Versi](https://img.shields.io/badge/Versi-v1.4.0-007AFF?style=for-the-badge)](https://github.com/rhmdprtma/iTama/releases/latest)
[[Android](https://img.shields.io/badge/Android-10%2B-30D158?style=for-the-badge&logo=android&logoColor=white)](#)
[[Build](https://img.shields.io/badge/Build-GitHub_Actions-FF9F0A?style=for-the-badge&logo=githubactions&logoColor=white)](https://github.com/rhmdprtma/iTama/actions)

[⬅️ Kembali ke README](README.md) · [⬇️ Download iTama](https://github.com/rhmdprtma/iTama/releases/latest)

</div>

---

## ⚙️ Konfigurasi Build

| Pengaturan | Nilai |
| --- | --- |
| Minimum SDK | 29 (Android 10) |
| Compile SDK | 34 |
| Target SDK | 34 |
| Java | 17 |
| Application ID | `com.tama.itama` |
| Build dan rilis | GitHub Actions, APK ditandatangani keystore resmi |

## 🆕 Perubahan per Versi

### v1.4.0
- Saklar **Mode iPhone** di Pengaturan: aktifkan untuk menjadikan iTama tampilan utama, nonaktifkan untuk kembali ke tampilan Android asli.
- Ikon bawaan yang dihapus tidak muncul lagi setelah aplikasi dibuka ulang.
- **Tampilkan Lagi Aplikasi** sekarang memulihkan semua ikon, termasuk ikon bawaan.
- File rilis bernama `iTama-v1.4.0.apk`.

### v1.3.0
- APK rilis ditandatangani dengan keystore resmi Tama-ID, sehingga update berikutnya bisa langsung ditimpa.
- Pengguna versi sebelum v1.3.0 perlu uninstall dulu sekali saja.

### v1.2.0
- Akses file diganti ke Android Storage Access Framework.
- Penanganan akses foto sebagian di Android 14+.
- Izin baca/tulis URI dan penyelesaian media untuk kamera eksternal.
- Pemutaran musik asinkron dengan pembersihan player yang lebih aman.
- Izin luas `QUERY_ALL_PACKAGES` dihapus; pencarian aplikasi dideklarasikan lewat `<queries>`.
- Izin kamera runtime untuk senter, memilih kamera yang benar-benar punya flash.
- Tampilan launcher tidak lagi dibangun dua kali saat Activity pertama kali jalan.
- Versi pada pemeriksaan update diperbaiki ke `v1.2.0`.

## 📱 Matriks Tes Perangkat

Pemeriksaan ini harus dijalankan di HP asli atau emulator sebelum rilis disebut stabil:

- [ ] **Android 10 (API 29)**: jadikan iTama Home utama; buka aplikasi; pilih wallpaper; jelajahi dokumen; buka foto dan musik.
- [ ] **Android 11–12 (API 30–32)**: ulangi tes launcher dan penyimpanan; periksa perilaku izin ditolak lalu diberikan lagi.
- [ ] **Android 13 (API 33)**: berikan dan cabut izin foto dan audio; periksa daftar media.
- [ ] **Android 14 (API 34)**: tes akses foto penuh dan akses foto terpilih secara terpisah.
- [ ] **Android 15–16**: periksa startup launcher, tata letak tepi layar, pencarian aplikasi, notifikasi, dan pintasan pengaturan sistem.
- [ ] Tes senter di HP ber-flash dan HP tanpa flash.
- [ ] Tes ambil foto dengan minimal dua aplikasi kamera berbeda.
- [ ] Tes musik: putar, jeda/lanjut, berikutnya/sebelumnya, dan selesai.
- [ ] Tes restart HP, pemilihan launcher utama, kembali dari Pengaturan, dan pemulihan memori rendah.
- [ ] Periksa logcat: crash, pengecualian izin, dan kebocoran Activity/MediaPlayer.

## 🚧 Batas Platform

- iTama adalah launcher Android, bukan iOS. Ia tidak bisa mengganti firmware Android, System UI bawaan pabrik, atau komponen lock screen istimewa di HP non-root biasa.
- Wi-Fi, Bluetooth, mode pesawat, data seluler, rotasi, dan beberapa pengaturan terlindungi membuka layar pengaturan Android sendiri, karena Android tidak mengizinkan launcher pihak ketiga mengubahnya langsung.
- Akses kotak masuk SMS tunduk pada aturan izin terbatas Android dan kebijakan Google Play. Pengganti SMS penuh membutuhkan peran default-SMS beserta komponen wajibnya.
- Perilaku tiap HP tetap bergantung pada pabrikan, versi Android, dan perangkat keras yang tersedia.

## ✅ Status Verifikasi

| Pemeriksaan | Status |
| --- | --- |
| Struktur manifest dan kode sumber | ✅ Diperiksa |
| Build APK rilis di GitHub Actions | ✅ Berhasil, APK `iTama-v1.4.0.apk` terbit |
| Tes matriks perangkat di atas | ⏳ Belum dijalankan satu per satu |

Rilis dianggap terverifikasi penuh setelah matriks tes perangkat selesai dijalankan.

---

<div align="center">

[⬅️ Kembali ke README](README.md) · Dibuat oleh **Tama-ID**

</div>
