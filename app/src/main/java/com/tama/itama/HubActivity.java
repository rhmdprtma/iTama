package com.tama.itama;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class HubActivity extends Activity {

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.BLACK);

        ScrollView gulir = new ScrollView(this);
        LinearLayout isi = new LinearLayout(this);
        isi.setOrientation(LinearLayout.VERTICAL);
        isi.setPadding(dp(20), dp(56), dp(20), dp(24));
        gulir.addView(isi);
        root.addView(gulir, new LinearLayout.LayoutParams(-1, 0, 1f));

        // Kepala: logo, nama, lonceng
        LinearLayout kepala = new LinearLayout(this);
        kepala.setGravity(Gravity.CENTER_VERTICAL);
        TextView logo = teks("🍎", 30, Color.WHITE, false);
        logo.setGravity(Gravity.CENTER);
        GradientDrawable logoLatar = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{Color.parseColor("#0A84FF"),
                        Color.parseColor("#5E5CE6")});
        logoLatar.setCornerRadius(dp(16));
        logo.setBackground(logoLatar);
        kepala.addView(logo, new LinearLayout.LayoutParams(dp(54), dp(54)));

        LinearLayout nama = new LinearLayout(this);
        nama.setOrientation(LinearLayout.VERTICAL);
        nama.setPadding(dp(14), 0, 0, 0);
        nama.addView(teks("iTama", 28, Color.WHITE, true));
        nama.addView(teks("Selamat datang kembali 👋", 14,
                Color.parseColor("#8E8E93"), false));
        kepala.addView(nama, new LinearLayout.LayoutParams(0, -2, 1f));
        kepala.addView(teks("🔔", 22, Color.WHITE, false));
        isi.addView(kepala);

        // Banner versi
        LinearLayout banner = new LinearLayout(this);
        banner.setOrientation(LinearLayout.VERTICAL);
        banner.setPadding(dp(20), dp(20), dp(20), dp(20));
        GradientDrawable gradasi = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{Color.parseColor("#1C2B5E"),
                        Color.parseColor("#5E5CE6"),
                        Color.parseColor("#BF5AF2")});
        gradasi.setCornerRadius(dp(24));
        banner.setBackground(gradasi);
        LinearLayout.LayoutParams pb = new LinearLayout.LayoutParams(-1, -2);
        pb.setMargins(0, dp(24), 0, 0);
        banner.setLayoutParams(pb);
        banner.addView(teks("✦ Versi Terbaru   " + versi(), 13,
                Color.argb(220, 255, 255, 255), false));
        TextView judulBanner = teks("iTama " + versi(), 26,
                Color.WHITE, true);
        judulBanner.setPadding(0, dp(10), 0, 0);
        banner.addView(judulBanner);
        TextView isiBanner = teks(
                "Dynamic Island, wallpaper, dan rasa iPhone di HP lu bung.",
                15, Color.argb(220, 255, 255, 255), false);
        isiBanner.setPadding(0, dp(6), 0, dp(16));
        banner.addView(isiBanner);
        TextView tombol = teks("Lihat Detail  →", 15,
                Color.parseColor("#1C2B5E"), true);
        tombol.setGravity(Gravity.CENTER);
        tombol.setBackground(latar(Color.WHITE, 999));
        tombol.setPadding(dp(18), dp(10), dp(18), dp(10));
        tombol.setOnClickListener(v -> startActivity(
                new Intent(this, AboutActivity.class)));
        banner.addView(tombol, new LinearLayout.LayoutParams(-2, -2));
        isi.addView(banner);

        // Fitur utama
        TextView fitur = teks("Fitur Utama", 20, Color.WHITE, true);
        fitur.setPadding(0, dp(28), 0, dp(14));
        isi.addView(fitur);

        isi.addView(barisKartu(
                kartu("👤", "#0A84FF", "Profil Saya",
                        "Nama dan HP lu", null),
                kartu("🏝️", "#BF5AF2", "Dynamic Island",
                        "Musik dan notifikasi",
                        v -> bukaPengaturan())));
        isi.addView(barisKartu(
                kartu("🖼️", "#30D158", "Wallpaper",
                        "Biar makin mirip iPhone",
                        v -> bukaPengaturan()),
                kartu("🧡", "#FF9F0A", "Bantuan",
                        "QRIS buat developer",
                        v -> startActivity(
                                new Intent(this, AboutActivity.class)))));

        // Aktivitas terbaru
        TextView aktivitas = teks("Aktivitas Terbaru", 20,
                Color.WHITE, true);
        aktivitas.setPadding(0, dp(14), 0, dp(14));
        isi.addView(aktivitas);
        isi.addView(barisAktivitas("✅", "iTama siap digunakan",
                "Launcher dan island aktif"));
        isi.addView(barisAktivitas("⬇️", "Versi " + versi(),
                "Versi yang lagi lu pake"));

        // Bar bawah
        root.addView(barBawah());
        setContentView(root);
    }

    private void bukaPengaturan() {
        startActivity(new Intent(this, SettingsActivity.class));
    }

    private LinearLayout barisKartu(View kiri, View kanan) {
        LinearLayout baris = new LinearLayout(this);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(0, 0, 0, dp(12));
        baris.setLayoutParams(p);
        baris.addView(kiri, new LinearLayout.LayoutParams(0, -2, 1f));
        baris.addView(new View(this),
                new LinearLayout.LayoutParams(dp(12), 1));
        baris.addView(kanan, new LinearLayout.LayoutParams(0, -2, 1f));
        return baris;
    }

    private LinearLayout kartu(String ikon, String warna, String judul,
                               String keterangan,
                               View.OnClickListener aksi) {
        LinearLayout k = new LinearLayout(this);
        k.setOrientation(LinearLayout.VERTICAL);
        k.setBackground(latar(Color.parseColor("#1C1C1E"), 20));
        k.setPadding(dp(16), dp(16), dp(16), dp(16));
        if (aksi != null) k.setOnClickListener(aksi);
        else k.setOnClickListener(v -> Toast.makeText(this,
                "Segera hadir bung", Toast.LENGTH_SHORT).show());

        TextView kotak = teks(ikon, 20, Color.WHITE, false);
        kotak.setGravity(Gravity.CENTER);
        kotak.setBackground(latar(Color.parseColor(warna), 12));
        k.addView(kotak, new LinearLayout.LayoutParams(dp(44), dp(44)));
        TextView j = teks(judul, 16, Color.WHITE, true);
        j.setPadding(0, dp(12), 0, 0);
        k.addView(j);
        TextView ket = teks(keterangan, 13,
                Color.parseColor("#8E8E93"), false);
        ket.setPadding(0, dp(4), 0, 0);
        k.addView(ket);
        return k;
    }

    private LinearLayout barisAktivitas(String ikon, String judul,
                                        String keterangan) {
        LinearLayout baris = new LinearLayout(this);
        baris.setGravity(Gravity.CENTER_VERTICAL);
        baris.setBackground(latar(Color.parseColor("#1C1C1E"), 18));
        baris.setPadding(dp(16), dp(14), dp(16), dp(14));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(0, 0, 0, dp(10));
        baris.setLayoutParams(p);
        baris.addView(teks(ikon, 20, Color.WHITE, false));
        LinearLayout nama = new LinearLayout(this);
        nama.setOrientation(LinearLayout.VERTICAL);
        nama.setPadding(dp(14), 0, 0, 0);
        nama.addView(teks(judul, 15, Color.WHITE, true));
        nama.addView(teks(keterangan, 13,
                Color.parseColor("#8E8E93"), false));
        baris.addView(nama, new LinearLayout.LayoutParams(0, -2, 1f));
        baris.addView(teks("›", 22, Color.parseColor("#48484A"), false));
        return baris;
    }

    private LinearLayout barBawah() {
        LinearLayout bar = new LinearLayout(this);
        bar.setBackgroundColor(Color.parseColor("#0A0A0C"));
        bar.setPadding(0, dp(10), 0, dp(18));
        bar.addView(tab("🏠", "Beranda", true, null),
                new LinearLayout.LayoutParams(0, -2, 1f));
        bar.addView(tab("🔍", "Pencarian", false, v -> Toast.makeText(
                this, "Pencarian segera hadir bung",
                Toast.LENGTH_SHORT).show()),
                new LinearLayout.LayoutParams(0, -2, 1f));
        bar.addView(tab("👤", "Profil", false, v -> Toast.makeText(
                this, "Profil segera hadir bung",
                Toast.LENGTH_SHORT).show()),
                new LinearLayout.LayoutParams(0, -2, 1f));
        bar.addView(tab("⚙️", "Pengaturan", false,
                v -> bukaPengaturan()),
                new LinearLayout.LayoutParams(0, -2, 1f));
        return bar;
    }

    private LinearLayout tab(String ikon, String nama, boolean aktif,
                             View.OnClickListener aksi) {
        LinearLayout t = new LinearLayout(this);
        t.setOrientation(LinearLayout.VERTICAL);
        t.setGravity(Gravity.CENTER);
        int warna = aktif ? Color.parseColor("#0A84FF")
                : Color.parseColor("#8E8E93");
        TextView i = teks(ikon, 22, warna, false);
        i.setGravity(Gravity.CENTER);
        t.addView(i);
        TextView n = teks(nama, 12, warna, aktif);
        n.setGravity(Gravity.CENTER);
        n.setPadding(0, dp(4), 0, 0);
        t.addView(n);
        if (aksi != null) t.setOnClickListener(aksi);
        return t;
    }
}
