package com.tama.itama;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class WeatherActivity extends Activity {

    // Nama, lintang, bujur, zona waktu
    private static final String[][] KOTA = {
            {"Bekasi", "-6.24", "106.99", "Asia%2FJakarta"},
            {"Jakarta", "-6.21", "106.85", "Asia%2FJakarta"},
            {"Bogor", "-6.60", "106.80", "Asia%2FJakarta"},
            {"Sukabumi", "-6.92", "106.93", "Asia%2FJakarta"},
            {"Bandung", "-6.91", "107.61", "Asia%2FJakarta"},
            {"Semarang", "-6.97", "110.42", "Asia%2FJakarta"},
            {"Yogyakarta", "-7.80", "110.36", "Asia%2FJakarta"},
            {"Surabaya", "-7.25", "112.75", "Asia%2FJakarta"},
            {"Medan", "3.59", "98.67", "Asia%2FJakarta"},
            {"Makassar", "-5.15", "119.43", "Asia%2FMakassar"}
    };

    private LinearLayout root;
    private LinearLayout isi;
    private int kota;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        kota = getSharedPreferences("cuaca", MODE_PRIVATE).getInt("kota", 0);

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(40), dp(18), dp(12));
        latar(true);

        TextView kembali = teks("‹  Kembali", 17, false);
        kembali.setGravity(Gravity.START);
        kembali.setPadding(0, dp(8), 0, dp(8));
        kembali.setOnClickListener(v -> finish());
        root.addView(kembali);

        ScrollView gulir = new ScrollView(this);
        gulir.setVerticalScrollBarEnabled(false);
        isi = new LinearLayout(this);
        isi.setOrientation(LinearLayout.VERTICAL);
        gulir.addView(isi);
        root.addView(gulir);
        setContentView(root);

        muat();
    }

    private void latar(boolean siang) {
        root.setBackground(new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                siang ? new int[]{Color.parseColor("#2E6DB4"), Color.parseColor("#79AEDD")}
                        : new int[]{Color.parseColor("#0B1026"), Color.parseColor("#2B3A63")}));
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private TextView teks(String s, int ukuran, boolean tebal) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(ukuran);
        t.setTextColor(Color.WHITE);
        t.setGravity(Gravity.CENTER);
        if (tebal) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    private LinearLayout kartu() {
        LinearLayout k = new LinearLayout(this);
        k.setOrientation(LinearLayout.VERTICAL);
        k.setPadding(dp(14), dp(12), dp(14), dp(12));
        GradientDrawable d = new GradientDrawable();
        d.setCornerRadius(dp(18));
        d.setColor(Color.argb(45, 255, 255, 255));
        k.setBackground(d);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.setMargins(0, dp(14), 0, 0);
        k.setLayoutParams(lp);
        return k;
    }

    private void judul() {
        isi.removeAllViews();
        TextView nama = teks(KOTA[kota][0] + "  ▾", 32, false);
        nama.setOnClickListener(v -> pilihKota());
        isi.addView(nama);
    }

    private void pilihKota() {
        String[] nama = new String[KOTA.length];
        for (int i = 0; i < KOTA.length; i++) nama[i] = KOTA[i][0];
        new AlertDialog.Builder(this)
                .setTitle("Pilih kota")
                .setItems(nama, (d, i) -> {
                    kota = i;
                    getSharedPreferences("cuaca", MODE_PRIVATE)
                            .edit().putInt("kota", i).apply();
                    muat();
                })
                .show();
    }

    private String kondisi(int kode) {
        if (kode == 0) return "Cerah";
        if (kode <= 2) return "Cerah Berawan";
        if (kode == 3) return "Berawan";
        if (kode == 45 || kode == 48) return "Berkabut";
        if (kode >= 51 && kode <= 57) return "Gerimis";
        if (kode >= 61 && kode <= 67) return "Hujan";
        if (kode >= 80 && kode <= 82) return "Hujan Deras";
        if (kode >= 95) return "Badai Petir";
        return "Berawan";
    }

    private void muat() {
        judul();
        isi.addView(teks("Memuat cuaca...", 17, false));
        final int diminta = kota;

        new Thread(() -> {
            try {
                String alamat = "https://api.open-meteo.com/v1/forecast"
                        + "?latitude=" + KOTA[diminta][1]
                        + "&longitude=" + KOTA[diminta][2]
                        + "&current=temperature_2m,weather_code,is_day,"
                        + "relative_humidity_2m,wind_speed_10m"
                        + "&hourly=temperature_2m,weather_code&forecast_hours=24"
                        + "&daily=weather_code,temperature_2m_max,temperature_2m_min"
                        + "&timezone=" + KOTA[diminta][3];
                HttpURLConnection conn =
                        (HttpURLConnection) new URL(alamat).openConnection();
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);
                StringBuilder sb = new StringBuilder();
                try (BufferedReader br = new BufferedReader(
                        new InputStreamReader(conn.getInputStream()))) {
                    String baris;
                    while ((baris = br.readLine()) != null) sb.append(baris);
                }
                JSONObject json = new JSONObject(sb.toString());
                runOnUiThread(() -> {
                    if (isDestroyed() || diminta != kota) return;
                    try {
                        tampil(json);
                    } catch (Exception e) {
                        gagal();
                    }
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    if (!isDestroyed() && diminta == kota) gagal();
                });
            }
        }).start();
    }

    private void gagal() {
        judul();
        isi.addView(teks("Cuaca gagal dimuat bung.\nCek internetnya ya.", 17, false));
        TextView ulang = teks("Coba lagi", 17, true);
        ulang.setPadding(0, dp(20), 0, dp(20));
        ulang.setOnClickListener(v -> muat());
        isi.addView(ulang);
    }

    private void tampil(JSONObject json) throws Exception {
        JSONObject kini = json.getJSONObject("current");
        JSONObject perJam = json.getJSONObject("hourly");
        JSONObject harian = json.getJSONObject("daily");
        JSONArray maks = harian.getJSONArray("temperature_2m_max");
        JSONArray min = harian.getJSONArray("temperature_2m_min");

        latar(kini.getInt("is_day") == 1);
        judul();
        TextView suhu = teks(Math.round(kini.getDouble("temperature_2m")) + "°", 90, false);
        suhu.setTypeface(Typeface.create("sans-serif-thin", Typeface.NORMAL));
        isi.addView(suhu);
        isi.addView(teks(kondisi(kini.getInt("weather_code")), 20, true));
        isi.addView(teks("T:" + Math.round(maks.getDouble(0)) + "°  R:"
                + Math.round(min.getDouble(0)) + "°", 17, false));

        // Perkiraan per jam
        LinearLayout kartuJam = kartu();
        HorizontalScrollView geser = new HorizontalScrollView(this);
        geser.setHorizontalScrollBarEnabled(false);
        LinearLayout deret = new LinearLayout(this);
        JSONArray jam = perJam.getJSONArray("time");
        for (int i = 0; i < jam.length(); i++) {
            String label = i == 0 ? "Kini" : jam.getString(i).substring(11, 13);
            TextView t = teks(label + "\n\n"
                    + Math.round(perJam.getJSONArray("temperature_2m").getDouble(i)) + "°", 15, true);
            t.setPadding(dp(10), 0, dp(10), 0);
            deret.addView(t);
        }
        geser.addView(deret);
        kartuJam.addView(geser);
        isi.addView(kartuJam);

        // Perkiraan harian
        LinearLayout kartuHari = kartu();
        SimpleDateFormat masuk = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        SimpleDateFormat keluar = new SimpleDateFormat("EEEE", new Locale("id", "ID"));
        JSONArray tanggal = harian.getJSONArray("time");
        for (int i = 0; i < tanggal.length(); i++) {
            Date d = masuk.parse(tanggal.getString(i));
            LinearLayout baris = new LinearLayout(this);
            baris.setPadding(0, dp(9), 0, dp(9));
            TextView hari = teks(i == 0 ? "Hari Ini" : keluar.format(d), 16, true);
            hari.setGravity(Gravity.START);
            baris.addView(hari, new LinearLayout.LayoutParams(0, -2, 1));
            baris.addView(teks(kondisi(harian.getJSONArray("weather_code").getInt(i)), 14, false),
                    new LinearLayout.LayoutParams(0, -2, 1));
            baris.addView(teks(Math.round(min.getDouble(i)) + "°  "
                    + Math.round(maks.getDouble(i)) + "°", 16, false));
            kartuHari.addView(baris);
        }
        isi.addView(kartuHari);

        TextView detail = kecil("Kelembapan " + kini.getInt("relative_humidity_2m")
                + "%   •   Angin " + Math.round(kini.getDouble("wind_speed_10m")) + " km/j");
        isi.addView(detail);
        isi.addView(kecil("Data cuaca: Open-Meteo"));
    }

    private TextView kecil(String s) {
        TextView t = teks(s, 14, false);
        t.setPadding(0, dp(14), 0, 0);
        return t;
    }
}
