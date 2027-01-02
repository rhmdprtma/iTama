package com.tama.itama;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class HubActivity extends Activity {

    private LinearLayout isi;
    private LinearLayout bar;
    private ScrollView gulir;
    private int tabAktif = 0; // 0 Beranda, 1 Profil, 2 Pengaturan, 3 Pembaruan
    private boolean keStatistik = false;
    private boolean pengumumanBaru = false;
    private String pengumumanTerakhir = null;
    private static final String URL_PENGUMUMAN =
            "https://raw.githubusercontent.com/rhmdprtma/iTama/main/pengumuman.txt";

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

    private GradientDrawable gradasi(String a, String b, int radius) {
        GradientDrawable d = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{Color.parseColor(a), Color.parseColor(b)});
        d.setCornerRadius(dp(radius));
        return d;
    }

    private ImageView logoIT(int ukuran) {
        ImageView iv = new ImageView(this);
        int id = getResources().getIdentifier(
                "ic_launcher", "drawable", getPackageName());
        if (id != 0) iv.setImageResource(id);
        iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
        iv.setLayoutParams(new LinearLayout.LayoutParams(dp(ukuran), dp(ukuran)));
        return iv;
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

    private SharedPreferences simpan() {
        return getSharedPreferences("itama", MODE_PRIVATE);
    }

    private String namaPengguna() {
        return simpan().getString("nama", "Bung Tama");
    }

    private boolean izinOverlay() {
        return Settings.canDrawOverlays(this);
    }

    private boolean izinNotifikasi() {
        String daftar = Settings.Secure.getString(
                getContentResolver(), "enabled_notification_listeners");
        return daftar != null && daftar.contains(getPackageName());
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#050A1F"));

        gulir = new ScrollView(this);
        isi = new LinearLayout(this);
        isi.setOrientation(LinearLayout.VERTICAL);
        isi.setPadding(dp(20), dp(56), dp(20), dp(24));
        gulir.addView(isi);
        root.addView(gulir, new LinearLayout.LayoutParams(-1, 0, 1f));

        bar = new LinearLayout(this);
        root.addView(bar);
        setContentView(root);
        pindahTab(0);
        cekPengumuman();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Tab Profil jangan dibangun ulang, biar ketikan ganti nama nggak ilang.
        if (isi != null && tabAktif != 1) pindahTab(tabAktif);
    }

    private void pindahTab(int tab) {
        tabAktif = tab;
        isi.removeAllViews();
        if (tab == 0) tampilBeranda();
        else if (tab == 1) tampilProfil();
        else if (tab == 2) tampilPengaturan();
        else tampilPembaruan();
        gambarBar();
        if (!keStatistik) gulir.scrollTo(0, 0);
    }

    // ---------- BERANDA ----------
    private void tampilBeranda() {
        LinearLayout kepala = new LinearLayout(this);
        kepala.setGravity(Gravity.CENTER_VERTICAL);
        kepala.addView(logoIT(54));

        LinearLayout nama = new LinearLayout(this);
        nama.setOrientation(LinearLayout.VERTICAL);
        nama.setPadding(dp(14), 0, 0, 0);
        nama.addView(teks("iTama", 28, Color.WHITE, true));
        nama.addView(teks("Selamat datang kembali 👋", 14,
                Color.parseColor("#8E9BB5"), false));
        kepala.addView(nama, new LinearLayout.LayoutParams(0, -2, 1f));

        // Lonceng: titik biru nyala kalo ada pengumuman baru
        FrameLayout loncengKotak = new FrameLayout(this);
        TextView lonceng = teks("🔔", 20, Color.WHITE, false);
        lonceng.setGravity(Gravity.CENTER);
        lonceng.setBackground(latar(Color.parseColor("#101736"), 999));
        loncengKotak.addView(lonceng,
                new FrameLayout.LayoutParams(dp(44), dp(44)));
        if (pengumumanBaru) {
            View titik = new View(this);
            titik.setBackground(latar(Color.parseColor("#0A84FF"), 999));
            FrameLayout.LayoutParams pt =
                    new FrameLayout.LayoutParams(dp(10), dp(10));
            pt.gravity = Gravity.TOP | Gravity.END;
            titik.setLayoutParams(pt);
            loncengKotak.addView(titik);
        }
        loncengKotak.setOnClickListener(v -> {
            pengumumanBaru = false;
            if (pengumumanTerakhir != null) {
                simpan().edit()
                        .putString("pengumuman_dilihat", pengumumanTerakhir)
                        .apply();
            }
            pindahTab(3);
        });
        kepala.addView(loncengKotak,
                new LinearLayout.LayoutParams(dp(44), dp(44)));
        isi.addView(kepala);

        // Banner gradien dengan iT gede miring
        LinearLayout banner = new LinearLayout(this);
        banner.setGravity(Gravity.CENTER_VERTICAL);
        banner.setPadding(dp(20), dp(20), dp(20), dp(20));
        GradientDrawable g = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{Color.parseColor("#1C2B5E"),
                        Color.parseColor("#5E5CE6"),
                        Color.parseColor("#BF5AF2")});
        g.setCornerRadius(dp(24));
        banner.setBackground(g);
        LinearLayout.LayoutParams pb = new LinearLayout.LayoutParams(-1, -2);
        pb.setMargins(0, dp(24), 0, 0);
        banner.setLayoutParams(pb);

        LinearLayout kiri = new LinearLayout(this);
        kiri.setOrientation(LinearLayout.VERTICAL);
        TextView label = teks("✦ iTama " + versi(), 12, Color.WHITE, true);
        label.setBackground(latar(Color.argb(70, 255, 255, 255), 999));
        label.setPadding(dp(12), dp(6), dp(12), dp(6));
        kiri.addView(label, new LinearLayout.LayoutParams(-2, -2));
        TextView judulBanner = teks("iTama", 30, Color.WHITE, true);
        judulBanner.setPadding(0, dp(14), 0, 0);
        kiri.addView(judulBanner);
        TextView isiBanner = teks(
                "Nikmati fitur terbaru, tampilan lebih cepat, dan pengalaman yang lebih personal.",
                14, Color.argb(225, 255, 255, 255), false);
        isiBanner.setPadding(0, dp(6), dp(10), dp(16));
        kiri.addView(isiBanner);
        TextView tombol = teks("Lihat Detail  →", 15,
                Color.parseColor("#1C2B5E"), true);
        tombol.setGravity(Gravity.CENTER);
        tombol.setBackground(latar(Color.WHITE, 999));
        tombol.setPadding(dp(18), dp(10), dp(18), dp(10));
        tombol.setOnClickListener(v -> startActivity(
                new Intent(this, AboutActivity.class)));
        kiri.addView(tombol, new LinearLayout.LayoutParams(-2, -2));
        banner.addView(kiri, new LinearLayout.LayoutParams(0, -2, 1f));

        ImageView itGede = logoIT(118);
        itGede.setRotation(-8f);
        banner.addView(itGede);
        isi.addView(banner);

        isi.addView(judulBagian("Fitur Utama", null));
        isi.addView(barisKartu(
                kartu("🪪", "#0A84FF", "Profil Saya",
                        "Kelola data & preferensi akun Anda",
                        v -> pindahTab(1)),
                kartu("📊", "#BF5AF2", "Statistik",
                        "Perangkat, versi & status izin",
                        v -> {
                            keStatistik = true;
                            pindahTab(1);
                        })));
        isi.addView(barisKartu(
                kartu("🛡️", "#30D158", "Keamanan",
                        "Atur izin & akses aplikasi",
                        v -> pindahTab(2)),
                kartu("❓", "#FF9F0A", "Bantuan",
                        "Detail aplikasi & dukungan",
                        v -> startActivity(new Intent(this, AboutActivity.class)))));

        isi.addView(judulBagian("Status iTama", null));
        isi.addView(barisAktivitas("👤", "#0A84FF", namaPengguna(),
                "Pengguna iTama " + versi(), v -> pindahTab(1)));
        isi.addView(barisAktivitas(
                izinNotifikasi() ? "🔔" : "⚠️",
                izinNotifikasi() ? "#30D158" : "#FF9F0A",
                izinNotifikasi() ? "Notifikasi aktif" : "Notifikasi belum aktif",
                izinNotifikasi() ? "Island bisa baca musik & notifikasi"
                        : "Ketuk buat ngidupin",
                v -> pindahTab(2)));
        isi.addView(barisAktivitas(
                izinOverlay() ? "🏝️" : "⚠️",
                izinOverlay() ? "#BF5AF2" : "#FF9F0A",
                izinOverlay() ? "Dynamic Island siap" : "Island belum boleh melayang",
                izinOverlay() ? "Siap digunakan" : "Ketuk buat ngizinin",
                v -> pindahTab(2)));
    }

    // ---------- PROFIL ----------
    private void tampilProfil() {
        isi.addView(teks("Profil", 32, Color.WHITE, true));
        TextView sub = teks("Ini halaman lu bung", 15,
                Color.parseColor("#8E9BB5"), false);
        sub.setPadding(0, dp(6), 0, dp(24));
        isi.addView(sub);

        LinearLayout kartuProfil = new LinearLayout(this);
        kartuProfil.setOrientation(LinearLayout.VERTICAL);
        kartuProfil.setGravity(Gravity.CENTER_HORIZONTAL);
        kartuProfil.setBackground(gradasi("#1C2B5E", "#5E5CE6", 24));
        kartuProfil.setPadding(dp(20), dp(28), dp(20), dp(28));
        kartuProfil.addView(logoIT(84));
        TextView namaBesar = teks(namaPengguna(), 24, Color.WHITE, true);
        namaBesar.setPadding(0, dp(14), 0, 0);
        kartuProfil.addView(namaBesar);
        kartuProfil.addView(teks("Pengguna iTama " + versi(), 14,
                Color.argb(210, 255, 255, 255), false));
        isi.addView(kartuProfil);

        isi.addView(judulBagian("Ganti Nama", null));
        EditText kotakNama = new EditText(this);
        kotakNama.setText(namaPengguna());
        kotakNama.setHint("Nama lu");
        kotakNama.setHintTextColor(Color.parseColor("#5A6B8C"));
        kotakNama.setTextColor(Color.WHITE);
        kotakNama.setTextSize(16);
        kotakNama.setSingleLine(true);
        kotakNama.setBackground(latar(Color.parseColor("#101736"), 16));
        kotakNama.setPadding(dp(18), dp(16), dp(18), dp(16));
        isi.addView(kotakNama, new LinearLayout.LayoutParams(-1, -2));

        TextView simpanNama = teks("Simpan Nama", 16, Color.WHITE, true);
        simpanNama.setGravity(Gravity.CENTER);
        simpanNama.setBackground(latar(Color.parseColor("#0A84FF"), 16));
        simpanNama.setPadding(0, dp(15), 0, dp(15));
        LinearLayout.LayoutParams ps = new LinearLayout.LayoutParams(-1, -2);
        ps.setMargins(0, dp(12), 0, 0);
        simpanNama.setLayoutParams(ps);
        simpanNama.setOnClickListener(v -> {
            String baru = kotakNama.getText().toString().trim();
            if (baru.isEmpty()) {
                Toast.makeText(this, "Namanya jangan kosong bung",
                        Toast.LENGTH_SHORT).show();
                return;
            }
            simpan().edit().putString("nama", baru).apply();
            Toast.makeText(this, "Siap, halo " + baru + " 👋",
                    Toast.LENGTH_SHORT).show();
            pindahTab(1);
        });
        isi.addView(simpanNama);

        isi.addView(judulBagian("Statistik", null));
        isi.addView(baris("📱", Build.MANUFACTURER + " " + Build.MODEL,
                "Android " + Build.VERSION.RELEASE, null));
        isi.addView(baris("🍎", "iTama " + versi(),
                "Versi yang lagi lu pake", null));
        isi.addView(baris("🏝️", "Dynamic Island",
                izinOverlay() ? "Izin melayang aktif" : "Izin melayang belum aktif",
                v -> pindahTab(2)));
        isi.addView(baris("🔔", "Notifikasi dan Musik",
                izinNotifikasi() ? "Akses notifikasi aktif"
                        : "Akses notifikasi belum aktif",
                v -> pindahTab(2)));

        if (keStatistik) {
            keStatistik = false;
            gulir.post(() -> gulir.fullScroll(View.FOCUS_DOWN));
        }
    }

    // ---------- PEMBARUAN & PENGUMUMAN ----------
    private void cekPengumuman() {
        new Thread(() -> {
            String hasil = ambilPengumuman();
            if (hasil == null) return;
            pengumumanTerakhir = hasil;
            String sudahDilihat =
                    simpan().getString("pengumuman_dilihat", "");
            if (!hasil.equals(sudahDilihat)) {
                pengumumanBaru = true;
                runOnUiThread(() -> {
                    if (tabAktif == 0) pindahTab(0);
                });
            }
        }).start();
    }

    private String ambilPengumuman() {
        try {
            HttpURLConnection c = (HttpURLConnection)
                    new URL(URL_PENGUMUMAN).openConnection();
            c.setConnectTimeout(5000);
            c.setReadTimeout(5000);
            BufferedReader r = new BufferedReader(
                    new InputStreamReader(c.getInputStream(), "UTF-8"));
            StringBuilder sb = new StringBuilder();
            String barisTeks;
            while ((barisTeks = r.readLine()) != null) {
                sb.append(barisTeks).append("\n");
            }
            r.close();
            return sb.toString().trim();
        } catch (Exception e) {
            return null;
        }
    }

    private void tampilPembaruan() {
        isi.addView(teks("Pembaruan", 32, Color.WHITE, true));
        TextView sub = teks("Pengumuman dari pembuat iTama", 15,
                Color.parseColor("#8E9BB5"), false);
        sub.setPadding(0, dp(6), 0, dp(24));
        isi.addView(sub);

        isi.addView(baris("🍎", "iTama " + versi(),
                "Versi yang lagi terpasang di HP lu", null));
        isi.addView(judulBagian("Pengumuman", null));
        LinearLayout tempat = new LinearLayout(this);
        tempat.setOrientation(LinearLayout.VERTICAL);
        tempat.addView(baris("⏳", "Lagi ngambil pengumuman...",
                "Sebentar ya bung", null));
        isi.addView(tempat);

        new Thread(() -> {
            String hasil = ambilPengumuman();
            runOnUiThread(() -> {
                if (tabAktif != 3) return;
                tempat.removeAllViews();
                if (hasil == null || hasil.isEmpty()) {
                    tempat.addView(baris("📭", "Belum bisa ngambil pengumuman",
                            "Cek koneksi internet lu bung", null));
                    return;
                }
                pengumumanTerakhir = hasil;
                simpan().edit()
                        .putString("pengumuman_dilihat", hasil).apply();
                for (String blok : hasil.split("\n\\s*\n")) {
                    String judul = "", isiPesan = "", tanggal = "";
                    for (String l : blok.split("\n")) {
                        if (l.startsWith("judul:"))
                            judul = l.substring(6).trim();
                        else if (l.startsWith("isi:"))
                            isiPesan = l.substring(4).trim();
                        else if (l.startsWith("tanggal:"))
                            tanggal = l.substring(8).trim();
                    }
                    if (!judul.isEmpty()) {
                        tempat.addView(baris("📣", judul,
                                isiPesan + (tanggal.isEmpty()
                                        ? "" : "\n" + tanggal), null));
                    }
                }
            });
        }).start();

        isi.addView(judulBagian("Lainnya", null));
        isi.addView(baris("⬅️", "Balik ke Beranda",
                "Kembali ke halaman utama Hub", v -> pindahTab(0)));
    }

    // ---------- PENGATURAN ----------
    private void tampilPengaturan() {
        isi.addView(teks("Pengaturan", 32, Color.WHITE, true));
        TextView sub = teks("Atur iTama biar makin pro", 15,
                Color.parseColor("#8E9BB5"), false);
        sub.setPadding(0, dp(6), 0, dp(24));
        isi.addView(sub);

        isi.addView(judulBagian("Keamanan & Izin", null));
        isi.addView(baris(izinOverlay() ? "✅" : "🏝️",
                "Tampil di Atas Aplikasi Lain",
                izinOverlay() ? "Sudah diizinkan" : "Ketuk buat ngizinin island",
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
        isi.addView(baris(izinNotifikasi() ? "✅" : "🔔",
                "Akses Notifikasi",
                izinNotifikasi() ? "Sudah diizinkan"
                        : "Ketuk, cari iTama, idupin",
                v -> {
                    try {
                        startActivity(new Intent(
                                Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS));
                    } catch (Exception e) {
                        Toast.makeText(this, "Nggak bisa buka pengaturannya",
                                Toast.LENGTH_SHORT).show();
                    }
                }));

        isi.addView(judulBagian("iTama", null));
        isi.addView(baris("⚙️", "Pengaturan Launcher",
                "Wallpaper, island, dan lainnya", v -> bukaPengaturan()));
        isi.addView(baris("🏠", "Layar Utama",
                "Buka launcher iPhone-nya", v -> startActivity(
                        new Intent(this, MainActivity.class))));
        isi.addView(baris("👤", "Profil Saya",
                namaPengguna(), v -> pindahTab(1)));

        isi.addView(judulBagian("Tentang", null));
        isi.addView(baris("🍎", "iTama " + versi(),
                "Ketuk buat lihat detail dan QRIS", v -> startActivity(
                        new Intent(this, AboutActivity.class))));
        isi.addView(baris("🔄", "Ulangi Sambutan",
                "Tampilin layar halo lagi sekali", v -> {
                    simpan().edit().putBoolean("sudah_setup", false).apply();
                    startActivity(new Intent(this, WelcomeActivity.class));
                    finish();
                }));
    }

    // ---------- KOMPONEN ----------
    private void bukaPengaturan() {
        startActivity(new Intent(this, SettingsActivity.class));
    }

    private LinearLayout judulBagian(String s, String kanan) {
        LinearLayout baris = new LinearLayout(this);
        baris.setGravity(Gravity.CENTER_VERTICAL);
        baris.setPadding(0, dp(28), 0, dp(14));
        baris.addView(teks(s, 20, Color.WHITE, true),
                new LinearLayout.LayoutParams(0, -2, 1f));
        if (kanan != null) {
            baris.addView(teks(kanan, 14, Color.parseColor("#0A84FF"), false));
        }
        return baris;
    }

    private LinearLayout barisKartu(View kiri, View kanan) {
        LinearLayout baris = new LinearLayout(this);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(0, 0, 0, dp(12));
        baris.setLayoutParams(p);
        baris.addView(kiri, new LinearLayout.LayoutParams(0, -2, 1f));
        baris.addView(new View(this), new LinearLayout.LayoutParams(dp(12), 1));
        baris.addView(kanan, new LinearLayout.LayoutParams(0, -2, 1f));
        return baris;
    }

    private LinearLayout kartu(String ikon, String warna, String judul,
                               String keterangan, View.OnClickListener aksi) {
        LinearLayout k = new LinearLayout(this);
        k.setOrientation(LinearLayout.VERTICAL);
        k.setBackground(latar(Color.parseColor("#101736"), 20));
        k.setPadding(dp(16), dp(16), dp(16), dp(16));
        k.setOnClickListener(aksi);

        LinearLayout atas = new LinearLayout(this);
        atas.setGravity(Gravity.CENTER_VERTICAL);
        TextView kotak = teks(ikon, 20, Color.WHITE, false);
        kotak.setGravity(Gravity.CENTER);
        kotak.setBackground(latar(Color.parseColor(warna), 12));
        atas.addView(kotak, new LinearLayout.LayoutParams(dp(44), dp(44)));
        atas.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 1f));
        atas.addView(teks("›", 22, Color.parseColor("#3D4E73"), false));
        k.addView(atas);

        TextView j = teks(judul, 16, Color.WHITE, true);
        j.setPadding(0, dp(12), 0, 0);
        k.addView(j);
        TextView ket = teks(keterangan, 13, Color.parseColor("#8E9BB5"), false);
        ket.setPadding(0, dp(4), 0, 0);
        k.addView(ket);
        return k;
    }

    private LinearLayout barisAktivitas(String ikon, String warna, String judul,
                                        String keterangan,
                                        View.OnClickListener aksi) {
        LinearLayout baris = new LinearLayout(this);
        baris.setGravity(Gravity.CENTER_VERTICAL);
        baris.setBackground(latar(Color.parseColor("#101736"), 18));
        baris.setPadding(dp(16), dp(14), dp(16), dp(14));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(0, 0, 0, dp(10));
        baris.setLayoutParams(p);
        baris.setOnClickListener(aksi);
        TextView kotak = teks(ikon, 18, Color.WHITE, false);
        kotak.setGravity(Gravity.CENTER);
        kotak.setBackground(latar(Color.parseColor(warna), 12));
        baris.addView(kotak, new LinearLayout.LayoutParams(dp(42), dp(42)));
        LinearLayout nama = new LinearLayout(this);
        nama.setOrientation(LinearLayout.VERTICAL);
        nama.setPadding(dp(14), 0, 0, 0);
        nama.addView(teks(judul, 15, Color.WHITE, true));
        nama.addView(teks(keterangan, 13, Color.parseColor("#8E9BB5"), false));
        baris.addView(nama, new LinearLayout.LayoutParams(0, -2, 1f));
        baris.addView(teks("›", 22, Color.parseColor("#3D4E73"), false));
        return baris;
    }

    private LinearLayout baris(String ikon, String judul,
                               String keterangan, View.OnClickListener aksi) {
        LinearLayout baris = new LinearLayout(this);
        baris.setGravity(Gravity.CENTER_VERTICAL);
        baris.setBackground(latar(Color.parseColor("#101736"), 18));
        baris.setPadding(dp(16), dp(14), dp(16), dp(14));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(0, 0, 0, dp(10));
        baris.setLayoutParams(p);
        if (aksi != null) baris.setOnClickListener(aksi);
        baris.addView(teks(ikon, 20, Color.WHITE, false));
        LinearLayout nama = new LinearLayout(this);
        nama.setOrientation(LinearLayout.VERTICAL);
        nama.setPadding(dp(14), 0, 0, 0);
        nama.addView(teks(judul, 15, Color.WHITE, true));
        nama.addView(teks(keterangan, 13, Color.parseColor("#8E9BB5"), false));
        baris.addView(nama, new LinearLayout.LayoutParams(0, -2, 1f));
        if (aksi != null) {
            baris.addView(teks("›", 22, Color.parseColor("#3D4E73"), false));
        }
        return baris;
    }

    private void gambarBar() {
        bar.removeAllViews();
        bar.setBackgroundColor(Color.parseColor("#070D24"));
        bar.setPadding(0, dp(10), 0, dp(18));
        bar.addView(tab("🏠", "Beranda", 0),
                new LinearLayout.LayoutParams(0, -2, 1f));
        bar.addView(tab("👤", "Profil", 1),
                new LinearLayout.LayoutParams(0, -2, 1f));
        bar.addView(tab("⚙️", "Pengaturan", 2),
                new LinearLayout.LayoutParams(0, -2, 1f));
    }

    private LinearLayout tab(String ikon, String nama, int nomor) {
        boolean aktif = tabAktif == nomor;
        LinearLayout t = new LinearLayout(this);
        t.setOrientation(LinearLayout.VERTICAL);
        t.setGravity(Gravity.CENTER);
        int warna = aktif ? Color.parseColor("#0A84FF")
                : Color.parseColor("#8E9BB5");
        TextView i = teks(ikon, 22, warna, false);
        i.setGravity(Gravity.CENTER);
        t.addView(i);
        TextView n = teks(nama, 12, warna, aktif);
        n.setGravity(Gravity.CENTER);
        n.setPadding(0, dp(4), 0, 0);
        t.addView(n);
        t.setOnClickListener(v -> pindahTab(nomor));
        return t;
    }
}
