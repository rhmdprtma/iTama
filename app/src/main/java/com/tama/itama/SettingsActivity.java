package com.tama.itama;

import android.app.Activity;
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
        if (prefs != null) bangunLayar();
    }

    private void bangunLayar() {
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor((gelap() ? Color.BLACK : Color.parseColor("#F2F2F7")));

        LinearLayout kolom = new LinearLayout(this);
        kolom.setOrientation(LinearLayout.VERTICAL);
        kolom.setPadding(dp(20), dp(54), dp(20), dp(40));

        LinearLayout barisAtas = new LinearLayout(this);
        barisAtas.setOrientation(LinearLayout.HORIZONTAL);
        barisAtas.setGravity(Gravity.CENTER_VERTICAL);

        TextView kembali = new TextView(this);
        kembali.setText("‹  Kembali");
        kembali.setTextColor(Color.parseColor("#007AFF"));
        kembali.setTextSize(17);
        kembali.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        kembali.setOnClickListener(v -> finish());
        barisAtas.addView(kembali);
        kolom.addView(barisAtas);

        TextView judul = new TextView(this);
        judul.setText("Pengaturan");
        judul.setTextColor(teks());
        judul.setTextSize(34);
        judul.setTypeface(Typeface.DEFAULT_BOLD);
        judul.setPadding(0, dp(10), 0, dp(16));
        kolom.addView(judul);

        // Kartu profil
        LinearLayout profil = new LinearLayout(this);
        profil.setOrientation(LinearLayout.HORIZONTAL);
        profil.setGravity(Gravity.CENTER_VERTICAL);
        profil.setPadding(dp(16), dp(14), dp(16), dp(14));
        profil.setBackground(kartuPutih());
        profil.setOnClickListener(v -> toast("Akun iTama bung"));

        TextView avatar = new TextView(this);
        avatar.setText("T");
        avatar.setTextColor(Color.WHITE);
        avatar.setTextSize(26);
        avatar.setTypeface(Typeface.DEFAULT_BOLD);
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
        teksProfil.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView namaProfil = new TextView(this);
        namaProfil.setText("Tama");
        namaProfil.setTextColor(teks());
        namaProfil.setTextSize(20);
        namaProfil.setTypeface(Typeface.DEFAULT_BOLD);
        teksProfil.addView(namaProfil);
        TextView ketProfil = new TextView(this);
        ketProfil.setText("Akun dan tampilan iTama");
        ketProfil.setTextColor(Color.parseColor("#8E8E93"));
        ketProfil.setTextSize(13);
        teksProfil.addView(ketProfil);
        profil.addView(teksProfil);
        profil.addView(panah());
        kolom.addView(profil);

        // Jaringan
        LinearLayout grup1 = grup();
        grup1.addView(baris("✈️", "#FF9F0A", "Mode Pesawat", "",
                v -> buka(Settings.ACTION_AIRPLANE_MODE_SETTINGS)));
        grup1.addView(garis());
        grup1.addView(baris("🛜", "#0A84FF", "Wi-Fi", "",
                v -> buka(Settings.ACTION_WIFI_SETTINGS)));
        grup1.addView(garis());
        grup1.addView(baris("🔵", "#0A84FF", "Bluetooth", "",
                v -> buka(Settings.ACTION_BLUETOOTH_SETTINGS)));
        grup1.addView(garis());
        grup1.addView(baris("📶", "#30D158", "Seluler", "",
                v -> buka(Settings.ACTION_DATA_ROAMING_SETTINGS)));
        kolom.addView(grup1);

        // Pemberitahuan dan bunyi
        LinearLayout grup2 = grup();
        grup2.addView(baris("🔔", "#FF453A", "Pemberitahuan", "",
                v -> buka("android.settings.NOTIFICATION_SETTINGS")));
        grup2.addView(garis());
        grup2.addView(baris("🔊", "#FF453A", "Bunyi & Haptik", "",
                v -> buka(Settings.ACTION_SOUND_SETTINGS)));
        grup2.addView(garis());
        grup2.addView(baris("🌙", "#5E5CE6", "Fokus", "",
                v -> buka(Settings.ACTION_SETTINGS)));
        grup2.addView(garis());
        grup2.addView(baris("⏳", "#5E5CE6", "Durasi Layar", "",
                v -> buka(Settings.ACTION_SETTINGS)));
        kolom.addView(grup2);

        // Umum
        LinearLayout grup3 = grup();
        grup3.addView(baris("⚙️", "#8E8E93", "Umum", "",
                v -> buka(Settings.ACTION_SETTINGS)));
        grup3.addView(garis());
        grup3.addView(baris("🎛️", "#8E8E93", "Pusat Kontrol", "",
                v -> toast("Buka dari layar utama bung")));
        grup3.addView(garis());
        grup3.addView(baris("☀️", "#0A84FF", "Tampilan & Kecerahan", "",
                v -> buka(Settings.ACTION_DISPLAY_SETTINGS)));
        grup3.addView(garis());
        grup3.addView(baris("🖼️", "#64D2FF", "Wallpaper", "Ganti",
                v -> pilihWallpaper()));
        grup3.addView(garis());
        grup3.addView(baris("♿", "#0A84FF", "Aksesibilitas", "",
                v -> buka(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        kolom.addView(grup3);

        // iTama
        LinearLayout grup4 = grup();
        boolean modeIphone = isModeIphoneAktif();
        grup4.addView(baris("📱", "#30D158", "Mode iPhone",
                modeIphone ? "Aktif" : "Nonaktif",
                v -> ubahModeIphone(modeIphone)));
        grup4.addView(garis());
        boolean tampilNama = prefs.getBoolean("tampil_nama", true);
        grup4.addView(baris("🏷️", "#30D158", "Nama Aplikasi",
                tampilNama ? "Tampil" : "Sembunyi", v -> {
                    prefs.edit().putBoolean("tampil_nama", !tampilNama).apply();
                    bangunLayar();
                }));
        grup4.addView(garis());
        grup4.addView(baris("👁️", "#BF5AF2", "Tampilkan Lagi Aplikasi",
                "", v -> {
                    prefs.edit()
                            .putStringSet("sembunyi", new HashSet<>())
                            .putStringSet("tersembunyi", new HashSet<>())
                            .apply();
                    toast("Semua aplikasi ditampilkan lagi bung");
                }));
        grup4.addView(garis());
        grup4.addView(baris("🔋", "#30D158", "Baterai", "",
                v -> buka(Settings.ACTION_BATTERY_SAVER_SETTINGS)));
        grup4.addView(garis());
        grup4.addView(baris("💾", "#8E8E93", "Penyimpanan", "",
                v -> buka(Settings.ACTION_INTERNAL_STORAGE_SETTINGS)));
        grup4.addView(garis());
        grup4.addView(baris("🔒", "#0A84FF", "Privasi & Keamanan", "",
                v -> buka(Settings.ACTION_PRIVACY_SETTINGS)));
        kolom.addView(grup4);

        // Tentang + kembali asli
        LinearLayout grup5 = grup();
        grup5.addView(baris("ℹ️", "#8E8E93", "Tentang", "iTama",
                v -> toast("iTama, beneran jadi iPhone bung")));
        grup5.addView(garis());
        grup5.addView(baris("↩️", "#FF453A", "Kembali ke Tampilan Asli", "",
                v -> kembaliTampilanAsli()));
        kolom.addView(grup5);

        ScrollView gulir = new ScrollView(this);
        gulir.addView(kolom);
        root.addView(gulir, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        setContentView(root);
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
                    && !rm.isRoleHeld(
                    android.app.role.RoleManager.ROLE_HOME)) {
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

    private View saklar(boolean nyala, View.OnClickListener aksi) {
        FrameLayout jalur = new FrameLayout(this);
        GradientDrawable latar = new GradientDrawable();
        latar.setCornerRadius(dp(16));
        latar.setColor(Color.parseColor(nyala ? "#34C759" : gelap() ? "#39393D" : "#E9E9EA"));
        jalur.setBackground(latar);
        View bulat = new View(this);
        GradientDrawable putih = new GradientDrawable();
        putih.setShape(GradientDrawable.OVAL);
        putih.setColor(Color.WHITE);
        bulat.setBackground(putih);
        bulat.setElevation(dp(3));
        FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(dp(27), dp(27));
        p.gravity = Gravity.CENTER_VERTICAL | (nyala ? Gravity.RIGHT : Gravity.LEFT);
        p.setMargins(dp(2), 0, dp(2), 0);
        jalur.addView(bulat, p);
        jalur.setLayoutParams(new LinearLayout.LayoutParams(dp(51), dp(31)));
        jalur.setOnClickListener(aksi);
        return jalur;
    }

    private LinearLayout grup() {
        LinearLayout g = new LinearLayout(this);
        g.setOrientation(LinearLayout.VERTICAL);
        g.setBackground(kartuPutih());
        g.setClipToOutline(true);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(22), 0, 0);
        g.setLayoutParams(lp);
        return g;
    }

    private GradientDrawable kartuPutih() {
        GradientDrawable d = new GradientDrawable();
        d.setCornerRadius(dp(16));
        d.setColor(gelap() ? Color.parseColor("#1C1C1E") : Color.WHITE);
        return d;
    }

    private View garis() {
        View g = new View(this);
        g.setBackgroundColor(Color.parseColor(gelap() ? "#38383A" : "#E5E5EA"));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(1));
        lp.setMargins(dp(64), 0, 0, 0);
        g.setLayoutParams(lp);
        return g;
    }

    private TextView panah() {
        TextView p = new TextView(this);
        p.setText("›");
        p.setTextColor(Color.parseColor("#C7C7CC"));
        p.setTextSize(24);
        return p;
    }

    private LinearLayout baris(String emoji, String warna, String nama,
                               String keterangan, View.OnClickListener aksi) {
        LinearLayout b = new LinearLayout(this);
        b.setOrientation(LinearLayout.HORIZONTAL);
        b.setGravity(Gravity.CENTER_VERTICAL);
        b.setPadding(dp(14), dp(10), dp(14), dp(10));
        b.setOnClickListener(aksi);
        android.util.TypedValue sorot = new android.util.TypedValue();
        getTheme().resolveAttribute(android.R.attr.selectableItemBackground, sorot, true);
        b.setBackgroundResource(sorot.resourceId);

        TextView ikon = new TextView(this);
                ikon.setTextSize(17);
        ikon.setGravity(Gravity.CENTER);
        ikon.setBackground(new IkonBaris(nama, Color.parseColor(warna)));
        b.addView(ikon, new LinearLayout.LayoutParams(dp(34), dp(34)));

        TextView namaTeks = new TextView(this);
        namaTeks.setText(nama);
        namaTeks.setTextColor(teks());
        namaTeks.setTextSize(16);
        namaTeks.setPadding(dp(14), 0, 0, 0);
        namaTeks.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        b.addView(namaTeks);

        if (!keterangan.isEmpty()) {
            TextView ket = new TextView(this);
            ket.setText(keterangan);
            ket.setTextColor(Color.parseColor("#8E8E93"));
            ket.setTextSize(15);
            ket.setPadding(0, 0, dp(8), 0);
            b.addView(ket);
        }

        boolean adaSaklar = nama.equals("Mode iPhone") || nama.equals("Nama Aplikasi");
        if (adaSaklar) {
            b.removeViewAt(b.getChildCount() - 1);
            b.addView(saklar(keterangan.equals("Aktif") || keterangan.equals("Tampil"), aksi));
        } else {
            b.addView(panah());
        }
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
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PILIH_WALLPAPER && resultCode == RESULT_OK
                && data != null && data.getData() != null) {
            Uri uri = data.getData();
            try {
                getContentResolver().takePersistableUriPermission(uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION);
            } catch (Exception e) {
            }
            prefs.edit().putString("wallpaper_uri", uri.toString()).apply();
            toast("Wallpaper diganti bung");
        }
        if (requestCode == MINTA_MODE_IPHONE) {
            bangunLayar();
        }
    }

    private void toast(String pesan) {
        Toast.makeText(this, pesan, Toast.LENGTH_SHORT).show();
    }

    private int dp(int nilai) {
        return Math.round(nilai * getResources().getDisplayMetrics().density);
    }
}
