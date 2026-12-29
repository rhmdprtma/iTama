package com.tama.itama;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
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
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class WeatherActivity extends Activity {

    private LinearLayout isi;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{Color.parseColor("#2E5A88"),
                        Color.parseColor("#7FB2D9")});
        root.setBackground(bg);
        root.setPadding(dp(20), dp(56), dp(20), dp(20));

        ScrollView scroll = new ScrollView(this);
        isi = new LinearLayout(this);
        isi.setOrientation(LinearLayout.VERTICAL);
        isi.setGravity(Gravity.CENTER_HORIZONTAL);
        scroll.addView(isi);
        root.addView(scroll);
        setContentView(root);

        tampilMemuat();
        ambilData();
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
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

    private void tampilMemuat() {
        isi.removeAllViews();
        isi.addView(teks("Bekasi", 34, false));
        isi.addView(teks("Memuat cuaca...", 17, false));
    }

    private String kondisi(int kode) {
        if (kode == 0) return "Cerah";
        if (kode <= 2) return "Cerah Berawan";
        if (kode == 3) return "Berawan";
        if (kode == 45 || kode == 48) return "Berkabut";
        if (kode >= 51 && kode <= 57) return "Gerimis";
        if (kode >= 61 && kode <= 67) return "Hujan";
        if (kode >= 80 && kode <= 82) return "Hujan Lebat";
        if (kode >= 95) return "Badai Petir";
        return "Berawan";
    }

    private void ambilData() {
        new Thread(() -> {
            try {
                String alamat = "https://api.open-meteo.com/v1/forecast"
                        + "?latitude=-6.24&longitude=106.99"
                        + "&current=temperature_2m,weather_code,"
                        + "relative_humidity_2m,wind_speed_10m"
                        + "&daily=weather_code,temperature_2m_max,"
                        + "temperature_2m_min&timezone=Asia%2FJakarta";
                HttpURLConnection conn = (HttpURLConnection)
                        new URL(alamat).openConnection();
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);
                BufferedReader br = new BufferedReader(
                        new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String baris;
                while ((baris = br.readLine()) != null) sb.append(baris);
                br.close();

                JSONObject json = new JSONObject(sb.toString());
                JSONObject sekarang = json.getJSONObject("current");
                JSONObject harian = json.getJSONObject("daily");

                final double suhu = sekarang.getDouble("temperature_2m");
                final int kode = sekarang.getInt("weather_code");
                final int lembap = sekarang.getInt("relative_humidity_2m");
                final double angin = sekarang.getDouble("wind_speed_10m");

                JSONArray tanggal = harian.getJSONArray("time");
                JSONArray kodeHarian = harian.getJSONArray("weather_code");
                JSONArray maks = harian.getJSONArray("temperature_2m_max");
                JSONArray min = harian.getJSONArray("temperature_2m_min");

                final ArrayList<String> daftarHari = new ArrayList<>();
                final ArrayList<String> daftarKondisi = new ArrayList<>();
                final ArrayList<String> daftarSuhu = new ArrayList<>();

                SimpleDateFormat masuk = new SimpleDateFormat(
                        "yyyy-MM-dd", Locale.getDefault());
                SimpleDateFormat keluar = new SimpleDateFormat(
                        "EEEE", new Locale("id", "ID"));

                for (int i = 0; i < tanggal.length(); i++) {
                    String namaHari;
                    try {
                        Date d = masuk.parse(tanggal.getString(i));
                        namaHari = i == 0 ? "Hari Ini" : keluar.format(d);
                    } catch (Exception e) {
                        namaHari = tanggal.getString(i);
                    }
                    daftarHari.add(namaHari);
                    daftarKondisi.add(kondisi(kodeHarian.getInt(i)));
                    daftarSuhu.add(Math.round(min.getDouble(i)) + "°  "
                            + Math.round(maks.getDouble(i)) + "°");
                }
                final String suhuHariIni = "T:"
                        + Math.round(maks.getDouble(0)) + "°  R:"
                        + Math.round(min.getDouble(0)) + "°";

                runOnUiThread(() -> {
                    isi.removeAllViews();
                    isi.addView(teks("Bekasi", 34, false));
                    isi.addView(teks(Math.round(suhu) + "°", 96, false));
                    isi.addView(teks(kondisi(kode), 20, true));
                    isi.addView(teks(suhuHariIni, 17, false));

                    TextView detail = teks("Kelembapan " + lembap
                            + "%   •   Angin " + Math.round(angin) + " km/j",
                            15, false);
                    detail.setPadding(0, dp(20), 0, dp(24));
                    isi.addView(detail);

                    for (int i = 0; i < daftarHari.size(); i++) {
                        LinearLayout barisHari = new LinearLayout(this);
                        barisHari.setPadding(dp(8), dp(10), dp(8), dp(10));

                        TextView hari = teks(daftarHari.get(i), 16, false);
                        hari.setGravity(Gravity.START);
                        barisHari.addView(hari, new LinearLayout.LayoutParams(
                                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));

                        TextView ket = teks(daftarKondisi.get(i), 14, false);
                        barisHari.addView(ket, new LinearLayout.LayoutParams(
                                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));

                        barisHari.addView(teks(daftarSuhu.get(i), 16, true));
                        isi.addView(barisHari);
                    }
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    isi.removeAllViews();
                    isi.addView(teks("Bekasi", 34, false));
                    isi.addView(teks("Cuaca gagal dimuat bung.\n"
                            + "Cek internetnya ya.", 17, false));
                });
            }
        }).start();
    }
}
