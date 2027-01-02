package com.tama.itama;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class HealthActivity extends Activity implements SensorEventListener {

    private boolean gelap;
    private int BG, TEKS, ABU, KARTU;
    private final int MERAH_MUDA = Color.parseColor("#FF2D55");

    private SensorManager sensorManager;
    private TextView langkahView, jarakView, kaloriView, airView;
    private TextView tidurView, jantungView;
    private SharedPreferences prefs;
    private String kunciHari;
    private int tab = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("kesehatan", MODE_PRIVATE);
        kunciHari = new SimpleDateFormat("yyyy-MM-dd",
                Locale.getDefault()).format(new Date());
        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);

        gelap = (getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        BG = gelap ? Color.BLACK : Color.parseColor("#F2F2F7");
        TEKS = gelap ? Color.WHITE : Color.BLACK;
        ABU = Color.parseColor("#8E8E93");
        KARTU = gelap ? Color.parseColor("#1C1C1E") : Color.WHITE;

        bangun();

        if (Build.VERSION.SDK_INT >= 29
                && checkSelfPermission(Manifest.permission.ACTIVITY_RECOGNITION)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{
                    Manifest.permission.ACTIVITY_RECOGNITION}, 1);
        } else {
            mulaiSensor();
        }
    }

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

    private void bangun() {
        FrameLayout bingkai = new FrameLayout(this);
        bingkai.setBackgroundColor(BG);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(48), dp(20), dp(110));

        String[] judulTab = {"Ringkasan", "Berbagi", "Jelajahi"};
        LinearLayout atas = new LinearLayout(this);
        atas.setGravity(Gravity.CENTER_VERTICAL);
        atas.addView(teks(judulTab[tab], 34, TEKS, true),
                new LinearLayout.LayoutParams(0, -2, 1));
        // Foto profil bulat
        TextView profil = teks("T", 17, Color.WHITE, true);
        profil.setGravity(Gravity.CENTER);
        GradientDrawable bulat = new GradientDrawable();
        bulat.setShape(GradientDrawable.OVAL);
        bulat.setColor(Color.parseColor("#5E5CE6"));
        profil.setBackground(bulat);
        atas.addView(profil, new LinearLayout.LayoutParams(dp(38), dp(38)));
        root.addView(atas);

        EditText cari = new EditText(this);
        cari.setHint("⌕  Cari");
        cari.setHintTextColor(ABU);
        cari.setTextColor(TEKS);
        cari.setTextSize(16);
        cari.setSingleLine(true);
        cari.setBackground(latar(gelap ? Color.parseColor("#1C1C1E")
                : Color.parseColor("#E3E3E8"), 100));
        cari.setPadding(dp(18), dp(10), dp(18), dp(10));
        LinearLayout.LayoutParams cariP = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        cariP.topMargin = dp(12);
        cariP.bottomMargin = dp(8);
        root.addView(cari, cariP);

        ScrollView gulir = new ScrollView(this);
        gulir.setVerticalScrollBarEnabled(false);
        LinearLayout isi = new LinearLayout(this);
        isi.setOrientation(LinearLayout.VERTICAL);
        gulir.addView(isi);
        root.addView(gulir, new LinearLayout.LayoutParams(-1, 0, 1));

        if (tab == 0) isiRingkasan(isi);
        else if (tab == 1) isiBerbagi(isi);
        else isiJelajahi(isi);

        bingkai.addView(root);
        bingkai.addView(tabBar(judulTab));
        setContentView(bingkai);
        tampilAir();
        tampilTidurJantung();
    }

    private LinearLayout tabBar(String[] judulTab) {
        LinearLayout bawah = new LinearLayout(this);
        bawah.setBackground(latar(KARTU, 100));
        bawah.setPadding(dp(8), dp(6), dp(8), dp(6));
        FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT);
        p.gravity = Gravity.BOTTOM;
        p.setMargins(dp(16), 0, dp(16), dp(26));
        bawah.setLayoutParams(p);

        String[] ikon = {"♥", "👥", "▦"};
        for (int i = 0; i < 3; i++) {
            final int idx = i;
            LinearLayout sel = new LinearLayout(this);
            sel.setOrientation(LinearLayout.VERTICAL);
            sel.setGravity(Gravity.CENTER);
            sel.setPadding(0, dp(6), 0, dp(6));
            if (tab == i) sel.setBackground(latar(gelap
                    ? Color.parseColor("#3A3A3C")
                    : Color.parseColor("#E5E5EA"), 100));
            int warna = tab == i ? MERAH_MUDA : ABU;
            TextView ik = teks(ikon[i], 18, warna, false);
            ik.setGravity(Gravity.CENTER);
            TextView nama = teks(judulTab[i], 10, warna, false);
            nama.setGravity(Gravity.CENTER);
            sel.addView(ik);
            sel.addView(nama);
            sel.setOnClickListener(v -> {
                tab = idx;
                bangun();
                mulaiSensor();
            });
            bawah.addView(sel, new LinearLayout.LayoutParams(0, -2, 1));
        }
        return bawah;
    }

    private void isiRingkasan(LinearLayout isi) {
        LinearLayout barisJudul = new LinearLayout(this);
        barisJudul.setGravity(Gravity.CENTER_VERTICAL);
        barisJudul.setPadding(0, dp(10), 0, dp(10));
        barisJudul.addView(teks("Favorit", 20, TEKS, true),
                new LinearLayout.LayoutParams(0, -2, 1));
        barisJudul.addView(teks("Edit", 16, MERAH_MUDA, false));
        isi.addView(barisJudul);

        langkahView = kartu(isi, "👣  Langkah", "Memuat...",
                Color.parseColor("#FF9500"));
        jarakView = kartu(isi, "📍  Jarak Jalan + Lari", "-",
                Color.parseColor("#FF9500"));
        kaloriView = kartu(isi, "🔥  Energi Aktif", "-",
                Color.parseColor("#FF3B30"));
        tidurView = kartu(isi, "☾  Tidur", "Ketuk untuk isi",
                Color.parseColor("#5E5CE6"));
        jantungView = kartu(isi, "♥  Detak Jantung", "Ketuk untuk isi",
                MERAH_MUDA);
        airView = kartu(isi, "💧  Air Minum", "0 gelas",
                Color.parseColor("#0A84FF"));

        tidurView.setOnClickListener(v -> isiTidur());
        jantungView.setOnClickListener(v -> isiJantung());

        LinearLayout tombolAir = new LinearLayout(this);
        TextView kurang = tombolTeks("− Kurang");
        kurang.setOnClickListener(v -> ubahAir(-1));
        tombolAir.addView(kurang, new LinearLayout.LayoutParams(0, -2, 1));
        TextView tambah = tombolTeks("+ Segelas");
        tambah.setOnClickListener(v -> ubahAir(1));
        tombolAir.addView(tambah, new LinearLayout.LayoutParams(0, -2, 1));
        isi.addView(tombolAir);
    }

    private void isiBerbagi(LinearLayout isi) {
        TextView judul = teks("Bagikan dengan Orang Lain", 20, TEKS, true);
        judul.setPadding(0, dp(16), 0, dp(8));
        isi.addView(judul);
        isi.addView(teks("Lihat data kesehatan keluarga dan teman, "
                + "dan bagikan data lu ke mereka dengan aman.",
                16, ABU, false));
        TextView tombol = tombolTeks("Bagikan dengan Seseorang");
        tombol.setTextColor(Color.WHITE);
        tombol.setBackground(latar(MERAH_MUDA, 14));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        p.topMargin = dp(20);
        isi.addView(tombol, p);
    }

    private void isiJelajahi(LinearLayout isi) {
        String[][] kategori = {
                {"♥", "Aktivitas"}, {"♥", "Pengukuran Tubuh"},
                {"☾", "Tidur"}, {"♥", "Jantung"},
                {"🍎", "Nutrisi"}, {"🧘", "Kesadaran"},
                {"👂", "Pendengaran"}, {"💊", "Obat"}};
        LinearLayout kartu = new LinearLayout(this);
        kartu.setOrientation(LinearLayout.VERTICAL);
        kartu.setBackground(latar(KARTU, 16));
        LinearLayout.LayoutParams kartuP = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        kartuP.topMargin = dp(12);
        isi.addView(kartu, kartuP);
        for (int i = 0; i < kategori.length; i++) {
            LinearLayout baris = new LinearLayout(this);
            baris.setGravity(Gravity.CENTER_VERTICAL);
            baris.setPadding(dp(16), dp(14), dp(16), dp(14));
            baris.addView(teks(kategori[i][0], 18, MERAH_MUDA, false));
            baris.addView(teks("   " + kategori[i][1], 17, TEKS, false),
                    new LinearLayout.LayoutParams(0, -2, 1));
            baris.addView(teks("›", 22, ABU, false));
            kartu.addView(baris);
            if (i < kategori.length - 1) {
                View garis = new View(this);
                garis.setBackgroundColor(gelap
                        ? Color.parseColor("#2C2C2E")
                        : Color.parseColor("#E5E5EA"));
                LinearLayout.LayoutParams gp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, dp(1));
                gp.leftMargin = dp(52);
                kartu.addView(garis, gp);
            }
        }
    }

    private TextView tombolTeks(String s) {
        TextView t = teks(s, 16, Color.parseColor("#0A84FF"), false);
        t.setGravity(Gravity.CENTER);
        t.setPadding(dp(12), dp(12), dp(12), dp(12));
        t.setBackground(latar(KARTU, 14));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        p.setMargins(dp(4), dp(4), dp(4), dp(20));
        t.setLayoutParams(p);
        return t;
    }

    private TextView kartu(LinearLayout induk, String label,
                           String nilai, int warna) {
        LinearLayout kotak = new LinearLayout(this);
        kotak.setOrientation(LinearLayout.VERTICAL);
        kotak.setPadding(dp(16), dp(14), dp(16), dp(14));
        kotak.setBackground(latar(KARTU, 16));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, dp(12));
        kotak.setLayoutParams(lp);

        LinearLayout atas = new LinearLayout(this);
        atas.addView(teks(label, 15, warna, true),
                new LinearLayout.LayoutParams(0, -2, 1));
        atas.addView(teks("Hari ini  ›", 13, ABU, false));
        kotak.addView(atas);

        TextView nilaiView = teks(nilai, 30, TEKS, false);
        nilaiView.setPadding(0, dp(4), 0, 0);
        kotak.addView(nilaiView);
        induk.addView(kotak);
        return nilaiView;
    }

    private void isiTidur() {
        String[] pilihan = {"5 jam", "6 jam", "7 jam", "8 jam", "9 jam"};
        new AlertDialog.Builder(this)
                .setTitle("Tidur Semalam")
                .setItems(pilihan, (d, i) -> {
                    prefs.edit().putString("tidur_" + kunciHari,
                            pilihan[i]).apply();
                    tampilTidurJantung();
                }).show();
    }

    private void isiJantung() {
        EditText input = new EditText(this);
        input.setHint("misal 72");
        input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        new AlertDialog.Builder(this)
                .setTitle("Detak Jantung (BPM)")
                .setView(input)
                .setPositiveButton("Simpan", (d, w) -> {
                    String isi = input.getText().toString().trim();
                    if (!isi.isEmpty()) {
                        prefs.edit().putString("jantung_" + kunciHari,
                                isi + " BPM").apply();
                        tampilTidurJantung();
                    }
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void tampilTidurJantung() {
        if (tidurView != null) {
            tidurView.setText(prefs.getString("tidur_" + kunciHari,
                    "Ketuk untuk isi"));
        }
        if (jantungView != null) {
            jantungView.setText(prefs.getString("jantung_" + kunciHari,
                    "Ketuk untuk isi"));
        }
    }

    private void ubahAir(int delta) {
        int gelas = prefs.getInt("air_" + kunciHari, 0) + delta;
        if (gelas < 0) gelas = 0;
        prefs.edit().putInt("air_" + kunciHari, gelas).apply();
        tampilAir();
    }

    private void tampilAir() {
        if (airView != null) {
            airView.setText(prefs.getInt("air_" + kunciHari, 0) + " gelas");
        }
    }

    private void mulaiSensor() {
        if (langkahView == null) return;
        Sensor sensor = sensorManager.getDefaultSensor(
                Sensor.TYPE_STEP_COUNTER);
        if (sensor == null) {
            langkahView.setText("Sensor nggak ada");
            return;
        }
        sensorManager.registerListener(this, sensor,
                SensorManager.SENSOR_DELAY_UI);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
            String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            mulaiSensor();
        } else if (langkahView != null) {
            langkahView.setText("Izin ditolak bung");
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (langkahView == null) return;
        float total = event.values[0];
        float awalHari = prefs.getFloat("langkah_awal_" + kunciHari, -1);
        if (awalHari < 0 || total < awalHari) {
            awalHari = total;
            prefs.edit().putFloat("langkah_awal_" + kunciHari, awalHari)
                    .apply();
        }
        int langkah = (int) (total - awalHari);
        langkahView.setText(String.format(Locale.getDefault(),
                "%,d langkah", langkah).replace(',', '.'));
        jarakView.setText(String.format(Locale.getDefault(),
                "%.2f km", langkah * 0.00075).replace('.', ','));
        kaloriView.setText(Math.round(langkah * 0.04) + " kkal");
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) { }

    @Override
    protected void onDestroy() {
        sensorManager.unregisterListener(this);
        super.onDestroy();
    }
}
