package com.tama.itama;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.HashSet;

public class SettingsActivity extends Activity {

    private SharedPreferences prefs;
    private static final int PILIH_WALLPAPER = 7;
    private static final int MINTA_MODE_IPHONE = 8;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("itama", MODE_PRIVATE);
        bangunLayar();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (prefs != null) {
            if (prefs.getBoolean("island_nyala", false)
                    && (android.os.Build.VERSION.SDK_INT < 23
                    || Settings.canDrawOverlays(this))) {
                startService(new Intent(this, IslandService.class));
            }
            bangunLayar();
        }
    }

    private void bangunLayar() {
        LinearLayout kolom = new LinearLayout(this);
        kolom.setOrientation(LinearLayout.VERTICAL);
        kolom.setPadding(dp(20), dp(54), dp(20), dp(40));

        TextView judul = teks("Pengaturan", 34, teks(), true);
        kolom.addView(judul);

        EditText cari = new EditText(this);
        cari.setHint("⌕  Cari");
        cari.setHintTextColor(Color.GRAY);
        cari.setTextColor(teks());
        cari.setTextSize(16);
        cari.setSingleLine(true);
        cari.setBackground(latar(gelap()
                ? Color.parseColor("#1C1C1E")
                : Color.parseColor("#E3E3E8"), 100));
        cari.setPadding(dp(18), dp(11), dp(18), dp(11));
        LinearLayout.LayoutParams cariP = new LinearLayout.LayoutParams(-1, -2);
        cariP.setMargins(0, dp(12), 0, dp(18));
        kolom.addView(cari, cariP);

        // Kartu Akun Apple
        LinearLayout profil = new LinearLayout(this);
        profil.setGravity(Gravity.CENTER_VERTICAL);
        profil.setPadding(dp(16), dp(14), dp(16), dp(14));
        profil.setBackground(kartu());
        profil.setOnClickListener(v -> toast("Akun iTama bung"));
        TextView avatar = teks("T", 26, Color.WHITE, true);
        avatar.setGravity(Gravity.CENTER);
        GradientDrawable bgAvatar = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{Color.parseColor("#64D2FF"),
                        Color.parseColor("#0A84FF")});
        bgAvatar.setShape(GradientDrawable.OVAL);
        avatar.setBackground(bgAvatar);
        profil.addView(avatar, new LinearLayout.LayoutParams(dp(60), dp(60)));
        LinearLayout teksProfil = new LinearLayout(this);
        teksProfil.setOrientation(LinearLayout.VERTICAL);
        teksProfil.setPadding(dp(14), 0, 0, 0);
        teksProfil.addView(teks("Tama", 20, teks(), true));
        teksProfil.addView(teks("Akun Apple, iCloud, Media & Pembelian",
                13, Color.parseColor("#8E8E93"), false));
        profil.addView(teksProfil, new LinearLayout.LayoutParams(0, -2, 1f));
        profil.addView(panah());
        kolom.addView(profil);

        // Jaringan
        LinearLayout grup1 = grup();
        grup1.addView(barisSaklar("#FF9F0A", "Mode Pesawat", false,
                v -> buka(Settings.ACTION_AIRPLANE_MODE_SETTINGS)));
        grup1.addView(garis());
        grup1.addView(baris("#0A84FF", "Wi-Fi", "Tidak Terhubung",
                v -> buka(Settings.ACTION_WIFI_SETTINGS)));
        grup1.addView(garis());
        grup1.addView(baris("#0A84FF", "Bluetooth", "Nyala",
                v -> buka(Settings.ACTION_BLUETOOTH_SETTINGS)));
        grup1.addView(garis());
        grup1.addView(baris("#30D158", "Seluler", "",
                v -> buka(Settings.ACTION_DATA_ROAMING_SETTINGS)));
        grup1.addView(garis());
        grup1.addView(baris("#30D158", "Hotspot Pribadi", "Mati",
                v -> buka(Settings.ACTION_SETTINGS)));
        grup1.addView(garis());
        grup1.addView(baris("#0A84FF", "VPN", "Tidak Terhubung",
                v -> buka(Settings.ACTION_VPN_SETTINGS)));
        kolom.addView(grup1);

        // Pemberitahuan, suara, fokus
        LinearLayout grup2 = grup();
        grup2.addView(baris("#FF453A", "Pemberitahuan", "",
                v -> buka("android.settings.NOTIFICATION_SETTINGS")));
        grup2.addView(garis());
        grup2.addView(baris("#FF453A", "Suara & Haptik", "",
                v -> buka(Settings.ACTION_SOUND_SETTINGS)));
        grup2.addView(garis());
        grup2.addView(baris("#5E5CE6", "Fokus", "",
                v -> buka(Settings.ACTION_SETTINGS)));
        grup2.addView(garis());
        grup2.addView(baris("#5E5CE6", "Waktu Layar", "",
                v -> buka(Settings.ACTION_SETTINGS)));
        kolom.addView(grup2);

        // Umum dan tampilan
        LinearLayout grup3 = grup();
        grup3.addView(baris("#8E8E93", "Umum", "",
                v -> buka(Settings.ACTION_SETTINGS)));
        grup3.addView(garis());
        grup3.addView(baris("#0A84FF", "Aksesibilitas", "",
                v -> buka(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        grup3.addView(garis());
        grup3.addView(baris("#0A84FF", "Layar & Kecerahan", "",
                v -> buka(Settings.ACTION_DISPLAY_SETTINGS)));
        grup3.addView(garis());
        grup3.addView(baris("#64D2FF", "Wallpaper", "Ganti",
                v -> pilihWallpaper()));
        grup3.addView(garis());
        grup3.addView(baris("#1C1C1E", "StandBy", "",
                v -> toast("StandBy belum bisa bung")));
        grup3.addView(garis());
        grup3.addView(baris("#FFFFFF", "Apple Intelligence & Siri", "",
                v -> toast("Siri belum bisa bung")));
        grup3.addView(garis());
        grup3.addView(baris("#8E8E93", "Pencarian", "",
                v -> toast("Cari dari layar utama bung")));
        grup3.addView(garis());
        grup3.addView(baris("#8E8E93", "Pusat Kontrol", "",
                v -> toast("Buka dari layar utama bung")));
        kolom.addView(grup3);

        // Keamanan
        LinearLayout grup4 = grup();
        grup4.addView(baris("#30D158", "Face ID & Kode Sandi",
                prefs.getBoolean("face_id_aktif", false) ? "Nyala" : "Mati",
                v -> aturPin(false)));
        grup4.addView(garis());
        grup4.addView(baris("#FF453A", "Darurat SOS", "",
                v -> toast("Darurat SOS belum bisa bung")));
        grup4.addView(garis());
        grup4.addView(baris("#30D158", "Baterai", "",
                v -> buka(Settings.ACTION_BATTERY_SAVER_SETTINGS)));
        grup4.addView(garis());
        grup4.addView(baris("#0A84FF", "Privasi & Keamanan", "",
                v -> buka(Settings.ACTION_PRIVACY_SETTINGS)));
        kolom.addView(grup4);

        // Aplikasi bawaan
        LinearLayout grup5 = grup();
        grup5.addView(baris("#0A84FF", "Safari", "",
                v -> startActivity(new Intent(this, SafariActivity.class))));
        grup5.addView(garis());
        grup5.addView(baris("#0A84FF", "Mail", "",
                v -> startActivity(new Intent(this, MailActivity.class))));
        grup5.addView(garis());
        grup5.addView(baris("#8E8E93", "Kontak", "",
                v -> toast("Kontak belum bisa bung")));
        grup5.addView(garis());
        grup5.addView(baris("#FFFFFF", "Kalender", "",
                v -> startActivity(new Intent(this, CalendarActivity.class))));
        grup5.addView(garis());
        grup5.addView(baris("#8E8E93", "Kamera", "",
                v -> startActivity(new Intent(this, CameraActivity.class))));
        grup5.addView(garis());
        grup5.addView(baris("#FFFFFF", "Foto", "",
                v -> startActivity(new Intent(this, PhotosActivity.class))));
        grup5.addView(garis());
        grup5.addView(baris("#30D158", "Pesan", "",
                v -> toast("Pesan belum bisa bung")));
        grup5.addView(garis());
        grup5.addView(baris("#FFFFFF", "Kesehatan", "",
                v -> startActivity(new Intent(this, HealthActivity.class))));
        grup5.addView(garis());
        grup5.addView(baris("#000000", "Kebugaran", "",
                v -> toast("Kebugaran belum bisa bung")));
        grup5.addView(garis());
        grup5.addView(baris("#1C1C1E", "Dompet & Apple Pay", "",
                v -> toast("Dompet belum bisa bung")));
        grup5.addView(garis());
        grup5.addView(baris("#8E8E93", "Kata Sandi", "",
                v -> toast("Kata Sandi belum bisa bung")));
        grup5.addView(garis());
        grup5.addView(baris("#0A84FF", "Aplikasi", "",
                v -> buka(Settings.ACTION_APPLICATION_SETTINGS)));
        kolom.addView(grup5);

        // iTama
        LinearLayout grup6 = grup();
        boolean modeIphone = isModeIphoneAktif();
        grup6.addView(barisSaklar("#30D158", "Mode iPhone", modeIphone,
                v -> ubahModeIphone(modeIphone)));
        grup6.addView(garis());
        boolean islandNyala = prefs.getBoolean("island_nyala", false)
                && (android.os.Build.VERSION.SDK_INT < 23
                || Settings.canDrawOverlays(this));
        grup6.addView(barisSaklar("#000000", "Dynamic Island", islandNyala,
                v -> ubahIsland(islandNyala)));
        grup6.addView(garis());
        boolean tampilNama = prefs.getBoolean("tampil_nama", true);
        grup6.addView(barisSaklar("#30D158", "Nama Aplikasi", tampilNama,
                v -> {
                    prefs.edit().putBoolean("tampil_nama", !tampilNama).apply();
                    bangunLayar();
                }));
        grup6.addView(garis());
        grup6.addView(baris("#BF5AF2", "Tampilkan Lagi Aplikasi", "",
                v -> {
                    prefs.edit()
                            .putStringSet("sembunyi", new HashSet<>())
                            .putStringSet("tersembunyi", new HashSet<>())
                            .apply();
                    toast("Semua aplikasi ditampilkan lagi bung");
                }));
        grup6.addView(garis());
        grup6.addView(baris("#8E8E93", "Penyimpanan", "",
                v -> buka(Settings.ACTION_INTERNAL_STORAGE_SETTINGS)));
        grup6.addView(garis());
        grup6.addView(baris("#8E8E93", "Mengenai", "iTama",
                v -> startActivity(new Intent(this, AboutActivity.class))));
        grup6.addView(garis());
        grup6.addView(baris("#FF375F", "Semangati Developer", "QRIS",
                v -> startActivity(new Intent(this, AboutActivity.class))));
        grup6.addView(garis());
        TextView kembaliAsli = teks("Kembali ke Tampilan Asli", 16,
                Color.parseColor("#FF453A"), false);
        kembaliAsli.setPadding(dp(16), dp(14), dp(16), dp(14));
        kembaliAsli.setOnClickListener(v -> kembaliTampilanAsli());
        grup6.addView(kembaliAsli);
        kolom.addView(grup6);

        ScrollView gulir = new ScrollView(this);
        gulir.setVerticalScrollBarEnabled(false);
        gulir.setBackgroundColor(gelap() ? Color.BLACK
                : Color.parseColor("#F2F2F7"));
        gulir.addView(kolom);
        setContentView(gulir);
    }

    private void ubahIsland(boolean sekarangNyala) {
        if (sekarangNyala) {
            prefs.edit().putBoolean("island_nyala", false).apply();
            stopService(new Intent(this, IslandService.class));
            bangunLayar();
            return;
        }
        prefs.edit().putBoolean("island_nyala", true).apply();
        if (android.os.Build.VERSION.SDK_INT >= 23
                && !Settings.canDrawOverlays(this)) {
            Intent izin = new Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
            startActivity(izin);
            toast("Idupin izin melayangnya bung, terus balik ke sini");
            return;
        }
        startService(new Intent(this, IslandService.class));
        bangunLayar();
    }

    private boolean faceIdNyala() {
        return prefs.getBoolean("face_id_aktif", false);
    }

    private void aturPin(boolean konfirmasi) {
        EditText isi = new EditText(this);
        isi.setInputType(android.text.InputType.TYPE_CLASS_NUMBER
                | android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        isi.setHint("6 angka");
        new AlertDialog.Builder(this)
                .setTitle(konfirmasi ? "Masukkan Lagi Kode Sandi"
                        : "Buat Kode Sandi")
                .setView(isi)
                .setPositiveButton("Lanjut", (dialog, which) -> {
                    String pin = isi.getText().toString().trim();
                    if (pin.length() != 6) {
                        toast("Kode sandi harus 6 angka bung");
                        aturPin(konfirmasi);
                        return;
                    }
                    if (!konfirmasi) {
                        prefs.edit().putString("pin_sementara", pin).apply();
                        aturPin(true);
                    } else if (pin.equals(prefs.getString("pin_sementara", ""))) {
                        prefs.edit().putString("pin_kunci", pin)
                                .remove("pin_sementara").apply();
                        toast("Kode sandi tersimpan bung");
                        if (!faceIdNyala()) tawarkanFaceId();
                        bangunLayar();
                    } else {
                        toast("Kode sandi tidak sama, ulang bung");
                        aturPin(false);
                    }
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void tawarkanFaceId() {
        new AlertDialog.Builder(this)
                .setTitle("🙂 Face ID")
                .setMessage("Pakai Face ID buat buka iTama?")
                .setPositiveButton("Atur", (dialog, which) -> aturFaceId())
                .setNegativeButton("Nanti Saja", null)
                .show();
    }

    private void aturFaceId() {
        new AlertDialog.Builder(this)
                .setTitle("🙂 Atur Face ID")
                .setMessage("Posisikan wajah di dalam bingkai...\n\nMemindai...")
                .setPositiveButton("Selesai", (dialog, which) -> {
                    prefs.edit().putBoolean("face_id_aktif", true).apply();
                    bangunLayar();
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private boolean isModeIphoneAktif() {
        Intent home = new Intent(Intent.ACTION_MAIN);
        home.addCategory(Intent.CATEGORY_HOME);
        android.content.pm.ResolveInfo info = getPackageManager()
                .resolveActivity(home,
                        android.content.pm.PackageManager.MATCH_DEFAULT_ONLY);
        return info != null && info.activityInfo != null
                && getPackageName().equals(info.activityInfo.packageName);
    }

    private void ubahModeIphone(boolean sekarangAktif) {
        if (sekarangAktif) {
            kembaliTampilanAsli();
            return;
        }
        if (android.os.Build.VERSION.SDK_INT >= 29) {
            android.app.role.RoleManager rm =
                    (android.app.role.RoleManager)
                            getSystemService(android.app.role.RoleManager.class);
            if (rm != null && rm.isRoleAvailable(
                    android.app.role.RoleManager.ROLE_HOME)
                    && !rm.isRoleHeld(android.app.role.RoleManager.ROLE_HOME)) {
                startActivityForResult(rm.createRequestRoleIntent(
                        android.app.role.RoleManager.ROLE_HOME),
                        MINTA_MODE_IPHONE);
                return;
            }
        }
        try {
            startActivity(new Intent(Settings.ACTION_HOME_SETTINGS));
            toast("Pilih iTama di sini bung");
        } catch (Exception e) {
            buka(Settings.ACTION_SETTINGS);
        }
    }

    private boolean gelap() {
        return (getResources().getConfiguration().uiMode
                & android.content.res.Configuration.UI_MODE_NIGHT_MASK)
                == android.content.res.Configuration.UI_MODE_NIGHT_YES;
    }

    private int teks() { return gelap() ? Color.WHITE : Color.BLACK; }

    private TextView teks(String s, int ukuran, int warna, boolean tebal) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(ukuran);
        t.setTextColor(warna);
        if (tebal) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    private GradientDrawable latar(int warna, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setCornerRadius(dp(radius));
        d.setColor(warna);
        return d;
    }

    private View saklar(boolean nyala, View.OnClickListener aksi) {
        FrameLayout jalur = new FrameLayout(this);
        jalur.setBackground(latar(Color.parseColor(nyala ? "#34C759"
                : gelap() ? "#39393D" : "#E9E9EA"), 100));
        View bulat = new View(this);
        GradientDrawable putih = new GradientDrawable();
        putih.setShape(GradientDrawable.OVAL);
        putih.setColor(Color.WHITE);
        bulat.setBackground(putih);
        bulat.setElevation(dp(3));
        FrameLayout.LayoutParams p =
                new FrameLayout.LayoutParams(dp(27), dp(27));
        p.gravity = Gravity.CENTER_VERTICAL
                | (nyala ? Gravity.RIGHT : Gravity.LEFT);
        p.setMargins(dp(2), 0, dp(2), 0);
        jalur.addView(bulat, p);
        jalur.setLayoutParams(new LinearLayout.LayoutParams(dp(51), dp(31)));
        jalur.setOnClickListener(aksi);
        return jalur;
    }

    private LinearLayout grup() {
        LinearLayout g = new LinearLayout(this);
        g.setOrientation(LinearLayout.VERTICAL);
        g.setBackground(kartu());
        g.setClipToOutline(true);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(22), 0, 0);
        g.setLayoutParams(lp);
        return g;
    }

    private GradientDrawable kartu() {
        return latar(gelap() ? Color.parseColor("#1C1C1E") : Color.WHITE, 16);
    }

    private View garis() {
        View g = new View(this);
        g.setBackgroundColor(Color.parseColor(gelap() ? "#38383A" : "#E5E5EA"));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(1));
        lp.setMargins(dp(62), 0, 0, 0);
        g.setLayoutParams(lp);
        return g;
    }

    private TextView panah() {
        return teks("›", 24, Color.parseColor("#C7C7CC"), false);
    }

    private LinearLayout barisDasar(String warna, String nama,
                                    View.OnClickListener aksi) {
        LinearLayout b = new LinearLayout(this);
        b.setGravity(Gravity.CENTER_VERTICAL);
        b.setPadding(dp(14), dp(9), dp(14), dp(9));
        b.setOnClickListener(aksi);
        View ikon = new View(this);
        ikon.setBackground(new IkonBaris(nama, Color.parseColor(warna)));
        b.addView(ikon, new LinearLayout.LayoutParams(dp(30), dp(30)));
        TextView namaTeks = teks(nama, 16, teks(), false);
        namaTeks.setPadding(dp(14), 0, 0, 0);
        b.addView(namaTeks, new LinearLayout.LayoutParams(0, -2, 1f));
        return b;
    }

    private LinearLayout baris(String warna, String nama,
                               String keterangan, View.OnClickListener aksi) {
        LinearLayout b = barisDasar(warna, nama, aksi);
        if (!keterangan.isEmpty()) {
            TextView ket = teks(keterangan, 15,
                    Color.parseColor("#8E8E93"), false);
            ket.setPadding(0, 0, dp(8), 0);
            b.addView(ket);
        }
        b.addView(panah());
        return b;
    }

    private LinearLayout barisSaklar(String warna, String nama, boolean nyala,
                                     View.OnClickListener aksi) {
        LinearLayout b = barisDasar(warna, nama, aksi);
        b.addView(saklar(nyala, aksi));
        return b;
    }

    private void buka(String aksi) {
        try {
            startActivity(new Intent(aksi));
        } catch (Exception e) {
            try {
                startActivity(new Intent(Settings.ACTION_SETTINGS));
            } catch (Exception e2) {
                toast("Nggak bisa dibuka bung");
            }
        }
    }

    private void kembaliTampilanAsli() {
        try {
            startActivity(new Intent(Settings.ACTION_HOME_SETTINGS));
            toast("Pilih tampilan asli HP lu di sini bung");
        } catch (Exception e) {
            buka(Settings.ACTION_SETTINGS);
        }
    }

    private void pilihWallpaper() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.setType("image/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION
                | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        startActivityForResult(intent, PILIH_WALLPAPER);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode,
                                    Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PILIH_WALLPAPER && resultCode == RESULT_OK
                && data != null && data.getData() != null) {
            Uri uri = data.getData();
            try {
                getContentResolver().takePersistableUriPermission(uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION);
            } catch (Exception ignored) { }
            prefs.edit().putString("wallpaper_uri", uri.toString()).apply();
            toast("Wallpaper diganti bung");
        }
        if (requestCode == MINTA_MODE_IPHONE) bangunLayar();
    }

    private void toast(String pesan) {
        Toast.makeText(this, pesan, Toast.LENGTH_SHORT).show();
    }

    private int dp(int nilai) {
        return Math.round(nilai * getResources().getDisplayMetrics().density);
    }
}
