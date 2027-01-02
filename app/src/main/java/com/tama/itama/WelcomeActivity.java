package com.tama.itama;

import android.app.Activity;
import android.app.role.RoleManager;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class WelcomeActivity extends Activity {

    private final Handler penangan = new Handler(Looper.getMainLooper());
    private final String[] halo = {"halo", "hello", "hola", "bonjour",
            "こんにちは", "你好", "ciao", "olá"};
    private int giliran = 0;
    private TextView tulisanHalo;
    private boolean berhenti = false;
    private boolean layarIzin = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Udah pernah setup, langsung Hub, halo nggak muncul lagi
        boolean sudahSetup = getSharedPreferences("itama", MODE_PRIVATE)
                .getBoolean("sudah_setup", false);
        if (sudahSetup) {
            startActivity(new Intent(this, HubActivity.class));
            finish();
            return;
        }
        tampilHalo();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Balik dari Pengaturan, gambar ulang biar centangnya update
        if (layarIzin) tampilIzin();
    }

    @Override
    protected void onDestroy() {
        berhenti = true;
        penangan.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private TextView teks(String s, int ukuran, int warna, boolean tebal) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(ukuran);
        t.setTextColor(warna);
        t.setGravity(Gravity.CENTER);
        if (tebal) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    private GradientDrawable latar(int warna, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(warna);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private String versi() {
        try {
            PackageInfo info = getPackageManager()
                    .getPackageInfo(getPackageName(), 0);
            return "v" + info.versionName;
        } catch (Exception e) {
            return "";
        }
    }

    // Layar pertama: halo ganti-ganti bahasa
    private void tampilHalo() {
        layarIzin = false;
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(dp(32), dp(80), dp(32), dp(48));
        root.setBackground(new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{Color.parseColor("#0B1026"),
                        Color.parseColor("#1C2B5E"),
                        Color.parseColor("#5E5CE6")}));

        root.addView(new View(this), new LinearLayout.LayoutParams(1, 0, 1f));

        tulisanHalo = teks("halo", 64, Color.WHITE, true);
        root.addView(tulisanHalo);
        TextView nama = teks("iTama  " + versi(), 17,
                Color.argb(200, 255, 255, 255), false);
        nama.setPadding(0, dp(14), 0, 0);
        root.addView(nama);

        root.addView(new View(this), new LinearLayout.LayoutParams(1, 0, 1f));

        TextView mulai = teks("Mulai", 17, Color.WHITE, true);
        mulai.setBackground(latar(Color.parseColor("#0A84FF"), 16));
        mulai.setPadding(0, dp(17), 0, dp(17));
        mulai.setOnClickListener(v -> {
            berhenti = true;
            tampilIzin();
        });
        root.addView(mulai, new LinearLayout.LayoutParams(-1, -2));

        TextView info = teks("Geser ke atas buat mulai", 14,
                Color.argb(180, 255, 255, 255), false);
        info.setPadding(0, dp(16), 0, 0);
        root.addView(info);
        setContentView(root);
        gantiHalo();
    }

    private void gantiHalo() {
        penangan.postDelayed(() -> {
            if (berhenti || isDestroyed()) return;
            giliran = (giliran + 1) % halo.length;
            tulisanHalo.animate().alpha(0f).setDuration(300)
                    .withEndAction(() -> {
                        tulisanHalo.setText(halo[giliran]);
                        tulisanHalo.animate().alpha(1f)
                                .setDuration(300).start();
                    }).start();
            gantiHalo();
        }, 1800);
    }

    // Cek izin
    private boolean izinOverlay() {
        return Settings.canDrawOverlays(this);
    }

    private boolean izinNotifikasi() {
        String daftar = Settings.Secure.getString(
                getContentResolver(), "enabled_notification_listeners");
        return daftar != null && daftar.contains(getPackageName());
    }

    // Layar izin: muncul sekali pas tekan Mulai
    private void tampilIzin() {
        layarIzin = true;
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(24), dp(64), dp(24), dp(40));
        root.setBackgroundColor(Color.BLACK);

        TextView judul = teks("Izin Dulu Bung", 32, Color.WHITE, true);
        judul.setGravity(Gravity.START);
        root.addView(judul);
        TextView sub = teks("Biar Dynamic Island sama notifikasinya jalan",
                16, Color.parseColor("#8E8E93"), false);
        sub.setGravity(Gravity.START);
        sub.setPadding(0, dp(8), 0, dp(28));
        root.addView(sub);

        root.addView(barisIzin(izinOverlay(),
                "Tampil di Atas Aplikasi Lain",
                "Buat Dynamic Island melayang",
                v -> {
                    try {
                        startActivity(new Intent(
                                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                Uri.parse("package:" + getPackageName())));
                    } catch (Exception e) {
                        startActivity(new Intent(
                                Settings.ACTION_MANAGE_OVERLAY_PERMISSION));
                    }
                }));
        root.addView(barisIzin(izinNotifikasi(),
                "Akses Notifikasi",
                "Buat notifikasi dan musik di island",
                v -> {
                    try {
                        startActivity(new Intent(
                                Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS));
                        Toast.makeText(this, "Cari iTama terus idupin bung",
                                Toast.LENGTH_LONG).show();
                    } catch (Exception e) {
                        Toast.makeText(this, "Nggak bisa buka pengaturannya",
                                Toast.LENGTH_SHORT).show();
                    }
                }));

        root.addView(new View(this), new LinearLayout.LayoutParams(1, 0, 1f));

        boolean lengkap = izinOverlay() && izinNotifikasi();
        TextView lanjut = teks(lengkap ? "Lanjut" : "Lanjut Aja",
                17, Color.WHITE, true);
        lanjut.setBackground(latar(Color.parseColor("#0A84FF"), 16));
        lanjut.setPadding(0, dp(17), 0, dp(17));
        lanjut.setOnClickListener(v -> {
            layarIzin = false;
            tampilAtur();
        });
        root.addView(lanjut, new LinearLayout.LayoutParams(-1, -2));

        if (!lengkap) {
            TextView lewati = teks("Lewati, atur nanti di Pengaturan",
                    14, Color.parseColor("#8E8E93"), false);
            lewati.setPadding(0, dp(16), 0, 0);
            lewati.setOnClickListener(v -> {
                layarIzin = false;
                tampilAtur();
            });
            root.addView(lewati);
        }
        setContentView(root);
    }

    private LinearLayout barisIzin(boolean sudah, String judul,
                                   String keterangan,
                                   View.OnClickListener aksi) {
        return barisLangkah(sudah ? "✓" : "!", judul,
                sudah ? "Sudah diizinkan" : keterangan, aksi,
                sudah ? Color.parseColor("#30D158")
                        : Color.parseColor("#FF9F0A"));
    }

    // Layar kedua: atur iTama
    private void tampilAtur() {
        layarIzin = false;
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(24), dp(64), dp(24), dp(40));
        root.setBackgroundColor(Color.BLACK);

        TextView judul = teks("Atur iTama", 32, Color.WHITE, true);
        judul.setGravity(Gravity.START);
        root.addView(judul);
        TextView sub = teks("Tiga langkah biar HP lu berasa iPhone bung",
                16, Color.parseColor("#8E8E93"), false);
        sub.setGravity(Gravity.START);
        sub.setPadding(0, dp(8), 0, dp(28));
        root.addView(sub);

        root.addView(barisLangkah("1", "Aktifkan Mode iPhone",
                "Jadikan iTama layar utama",
                v -> aktifkanModeIphone()));
        root.addView(barisLangkah("2", "Pilih Wallpaper",
                "Biar layar utama makin mirip",
                v -> startActivity(new Intent(this, SettingsActivity.class))));
        root.addView(barisLangkah("3", "Semangati Developer",
                "QRIS buat yang bikin",
                v -> startActivity(new Intent(this, AboutActivity.class))));

        root.addView(new View(this), new LinearLayout.LayoutParams(1, 0, 1f));

        TextView selesai = teks("Selesai", 17, Color.WHITE, true);
        selesai.setBackground(latar(Color.parseColor("#0A84FF"), 16));
        selesai.setPadding(0, dp(17), 0, dp(17));
        selesai.setOnClickListener(v -> {
            // Tandai udah setup, halo nggak muncul lagi
            getSharedPreferences("itama", MODE_PRIVATE)
                    .edit().putBoolean("sudah_setup", true).apply();
            startActivity(new Intent(this, HubActivity.class));
            finish();
        });
        root.addView(selesai, new LinearLayout.LayoutParams(-1, -2));
        setContentView(root);
    }

    private LinearLayout barisLangkah(String nomor, String judul,
                                      String keterangan,
                                      View.OnClickListener aksi) {
        return barisLangkah(nomor, judul, keterangan, aksi,
                Color.parseColor("#0A84FF"));
    }

    private LinearLayout barisLangkah(String nomor, String judul,
                                      String keterangan,
                                      View.OnClickListener aksi,
                                      int warnaBulat) {
        LinearLayout baris = new LinearLayout(this);
        baris.setGravity(Gravity.CENTER_VERTICAL);
        baris.setBackground(latar(Color.parseColor("#1C1C1E"), 18));
        baris.setPadding(dp(18), dp(18), dp(18), dp(18));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(0, 0, 0, dp(14));
        baris.setLayoutParams(p);
        baris.setOnClickListener(aksi);

        TextView bulat = teks(nomor, 17, Color.WHITE, true);
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.OVAL);
        d.setColor(warnaBulat);
        bulat.setBackground(d);
        baris.addView(bulat, new LinearLayout.LayoutParams(dp(36), dp(36)));

        LinearLayout nama = new LinearLayout(this);
        nama.setOrientation(LinearLayout.VERTICAL);
        nama.setPadding(dp(16), 0, 0, 0);
        TextView j = teks(judul, 17, Color.WHITE, true);
        j.setGravity(Gravity.START);
        nama.addView(j);
        TextView k = teks(keterangan, 14,
                Color.parseColor("#8E8E93"), false);
        k.setGravity(Gravity.START);
        nama.addView(k);
        baris.addView(nama, new LinearLayout.LayoutParams(0, -2, 1));
        baris.addView(teks("›", 24, Color.parseColor("#48484A"), false));
        return baris;
    }

    private void aktifkanModeIphone() {
        if (android.os.Build.VERSION.SDK_INT >= 29) {
            RoleManager rm = (RoleManager) getSystemService(ROLE_SERVICE);
            if (rm != null && rm.isRoleAvailable(RoleManager.ROLE_HOME)
                    && !rm.isRoleHeld(RoleManager.ROLE_HOME)) {
                startActivityForResult(
                        rm.createRequestRoleIntent(RoleManager.ROLE_HOME), 1);
                return;
            }
        }
        try {
            startActivity(new Intent(Settings.ACTION_HOME_SETTINGS));
            Toast.makeText(this, "Pilih iTama di sini bung",
                    Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            startActivity(new Intent(this, MainActivity.class));
        }
    }
}
