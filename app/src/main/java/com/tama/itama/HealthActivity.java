package com.tama.itama;

import android.Manifest;
import android.app.Activity;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class HealthActivity extends Activity implements SensorEventListener {

    private SensorManager sensorManager;
    private TextView langkahView;
    private TextView jarakView;
    private TextView kaloriView;
    private TextView airView;
    private SharedPreferences prefs;
    private String kunciHari;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("kesehatan", MODE_PRIVATE);
        kunciHari = new SimpleDateFormat("yyyy-MM-dd",
                Locale.getDefault()).format(new Date());
        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#F2F2F7"));
        root.setPadding(dp(20), dp(48), dp(20), dp(20));

        TextView judul = new TextView(this);
        judul.setText("Kesehatan");
        judul.setTextSize(34);
        judul.setTextColor(Color.BLACK);
        judul.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(judul);

        TextView ringkasan = new TextView(this);
        ringkasan.setText("Ringkasan Hari Ini");
        ringkasan.setTextSize(20);
        ringkasan.setTextColor(Color.BLACK);
        ringkasan.setTypeface(Typeface.DEFAULT_BOLD);
        ringkasan.setPadding(0, dp(18), 0, dp(10));
        root.addView(ringkasan);

        ScrollView scroll = new ScrollView(this);
        LinearLayout isi = new LinearLayout(this);
        isi.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(isi);
        root.addView(scroll);

        langkahView = kartu(isi, "👣 Langkah", "Memuat...",
                Color.parseColor("#FF2D55"));
        jarakView = kartu(isi, "📍 Jarak Jalan + Lari", "-",
                Color.parseColor("#FF9500"));
        kaloriView = kartu(isi, "🔥 Kalori Aktif", "-",
                Color.parseColor("#FF3B30"));
        airView = kartu(isi, "💧 Air Minum", "0 gelas",
                Color.parseColor("#007AFF"));

        LinearLayout tombolAir = new LinearLayout(this);
        tombolAir.setPadding(0, dp(4), 0, dp(20));
        TextView kurang = tombolTeks("− Kurang");
        kurang.setOnClickListener(v -> ubahAir(-1));
        tombolAir.addView(kurang, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        TextView tambah = tombolTeks("+ Segelas");
        tambah.setOnClickListener(v -> ubahAir(1));
        tombolAir.addView(tambah, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        isi.addView(tombolAir);

        setContentView(root);
        tampilAir();

        if (Build.VERSION.SDK_INT >= 29
                && checkSelfPermission(
                        Manifest.permission.ACTIVITY_RECOGNITION)
                        != PackageManager.PERMISSION_GRANTED) {
            langkahView.setText("Izinkan dulu ya bung");
            requestPermissions(new String[]{
                    Manifest.permission.ACTIVITY_RECOGNITION}, 1);
        } else {
            mulaiSensor();
        }
    }

    private TextView tombolTeks(String s) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(16);
        t.setTextColor(Color.parseColor("#007AFF"));
        t.setGravity(android.view.Gravity.CENTER);
        t.setPadding(dp(12), dp(12), dp(12), dp(12));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.WHITE);
        bg.setCornerRadius(dp(12));
        t.setBackground(bg);
        return t;
    }

    private TextView kartu(LinearLayout induk, String label,
            String nilai, int warna) {
        LinearLayout kotak = new LinearLayout(this);
        kotak.setOrientation(LinearLayout.VERTICAL);
        kotak.setPadding(dp(16), dp(14), dp(16), dp(14));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.WHITE);
        bg.setCornerRadius(dp(16));
        kotak.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, dp(12));
        kotak.setLayoutParams(lp);

        TextView labelView = new TextView(this);
        labelView.setText(label);
        labelView.setTextSize(15);
        labelView.setTextColor(warna);
        labelView.setTypeface(Typeface.DEFAULT_BOLD);
        kotak.addView(labelView);

        TextView nilaiView = new TextView(this);
        nilaiView.setText(nilai);
        nilaiView.setTextSize(30);
        nilaiView.setTextColor(Color.BLACK);
        nilaiView.setPadding(0, dp(4), 0, 0);
        kotak.addView(nilaiView);

        induk.addView(kotak);
        return nilaiView;
    }

    private void ubahAir(int delta) {
        int gelas = prefs.getInt("air_" + kunciHari, 0) + delta;
        if (gelas < 0) gelas = 0;
        prefs.edit().putInt("air_" + kunciHari, gelas).apply();
        tampilAir();
    }

    private void tampilAir() {
        int gelas = prefs.getInt("air_" + kunciHari, 0);
        airView.setText(gelas + " gelas");
    }

    private void mulaiSensor() {
        Sensor sensor = sensorManager.getDefaultSensor(
                Sensor.TYPE_STEP_COUNTER);
        if (sensor == null) {
            langkahView.setText("Sensor nggak ada");
            jarakView.setText("-");
            kaloriView.setText("-");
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
        } else {
            langkahView.setText("Izin ditolak bung");
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        float totalSejakRestart = event.values[0];
        float awalHari = prefs.getFloat("langkah_awal_" + kunciHari, -1);
        if (awalHari < 0 || totalSejakRestart < awalHari) {
            awalHari = totalSejakRestart;
            prefs.edit().putFloat("langkah_awal_" + kunciHari, awalHari)
                    .apply();
        }
        int langkah = (int) (totalSejakRestart - awalHari);
        langkahView.setText(langkah + " langkah");
        jarakView.setText(String.format(Locale.getDefault(),
                "%.2f km", langkah * 0.00075));
        kaloriView.setText(Math.round(langkah * 0.04) + " kkal");
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }

    @Override
    protected void onDestroy() {
        sensorManager.unregisterListener(this);
        super.onDestroy();
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }
}
