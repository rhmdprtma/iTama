package com.tama.itama;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class ClockActivity extends Activity {

    private final Handler handler = new Handler();
    private int tab = 0;
    private long stopMulai = 0;
    private long stopTotal = 0;
    private boolean stopJalan = false;
    private int timerSisa = 0;
    private boolean timerJalan = false;

    private final Runnable detak = new Runnable() {
        @Override
        public void run() {
            tampil();
            handler.postDelayed(this, 500);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        tampil();
        handler.post(detak);
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(detak);
        super.onDestroy();
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }

    private TextView teks(String s, int ukuran, int warna, boolean tebal) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(ukuran);
        t.setTextColor(warna);
        if (tebal) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    private String jamDi(String zona) {
        SimpleDateFormat f = new SimpleDateFormat("HH.mm", Locale.getDefault());
        f.setTimeZone(TimeZone.getTimeZone(zona));
        return f.format(new Date());
    }

    private void tampil() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.BLACK);
        root.setPadding(dp(20), dp(48), dp(20), dp(20));

        String[] judulTab = {"Jam Dunia", "Stopwatch", "Timer"};
        root.addView(teks(judulTab[tab], 34, Color.WHITE, true));

        LinearLayout isi = new LinearLayout(this);
        isi.setOrientation(LinearLayout.VERTICAL);
        isi.setPadding(0, dp(20), 0, 0);
        root.addView(isi, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));

        if (tab == 0) {
            String[][] kota = {
                    {"Bekasi", "Asia/Jakarta"},
                    {"Jakarta", "Asia/Jakarta"},
                    {"Makassar", "Asia/Makassar"},
                    {"Jayapura", "Asia/Jayapura"},
                    {"Singapura", "Asia/Singapore"},
                    {"Tokyo", "Asia/Tokyo"},
                    {"London", "Europe/London"},
                    {"New York", "America/New_York"},
                    {"Los Angeles", "America/Los_Angeles"}
            };
            ScrollView scroll = new ScrollView(this);
            LinearLayout daftar = new LinearLayout(this);
            daftar.setOrientation(LinearLayout.VERTICAL);
            scroll.addView(daftar);
            isi.addView(scroll);
            for (String[] k : kota) {
                LinearLayout baris = new LinearLayout(this);
                baris.setGravity(Gravity.CENTER_VERTICAL);
                baris.setPadding(0, dp(12), 0, dp(12));
                baris.addView(teks(k[0], 22, Color.WHITE, false),
                        new LinearLayout.LayoutParams(0,
                                LinearLayout.LayoutParams.WRAP_CONTENT, 1));
                baris.addView(teks(jamDi(k[1]), 44, Color.WHITE, false));
                daftar.addView(baris);
                View garis = new View(this);
                garis.setBackgroundColor(Color.parseColor("#2C2C2E"));
                daftar.addView(garis, new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, dp(1)));
            }
        } else if (tab == 1) {
            long ms = stopTotal + (stopJalan
                    ? SystemClock.elapsedRealtime() - stopMulai : 0);
            String waktu = String.format(Locale.getDefault(),
                    "%02d:%02d.%02d", ms / 60000, (ms / 1000) % 60,
                    (ms / 10) % 100);
            TextView besar = teks(waktu, 64, Color.WHITE, false);
            besar.setGravity(Gravity.CENTER);
            besar.setPadding(0, dp(60), 0, dp(60));
            isi.addView(besar);

            LinearLayout tombol = new LinearLayout(this);
            TextView reset = teks("Reset", 17, Color.WHITE, false);
            reset.setGravity(Gravity.CENTER);
            reset.setPadding(dp(20), dp(16), dp(20), dp(16));
            reset.setOnClickListener(v -> {
                stopJalan = false;
                stopTotal = 0;
                tampil();
            });
            tombol.addView(reset, new LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1));

            TextView mulai = teks(stopJalan ? "Stop" : "Mulai", 17,
                    stopJalan ? Color.parseColor("#FF453A")
                            : Color.parseColor("#30D158"), false);
            mulai.setGravity(Gravity.CENTER);
            mulai.setPadding(dp(20), dp(16), dp(20), dp(16));
            mulai.setOnClickListener(v -> {
                if (stopJalan) {
                    stopTotal += SystemClock.elapsedRealtime() - stopMulai;
                    stopJalan = false;
                } else {
                    stopMulai = SystemClock.elapsedRealtime();
                    stopJalan = true;
                }
                tampil();
            });
            tombol.addView(mulai, new LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1));
            isi.addView(tombol);
        } else {
            if (timerJalan && timerSisa > 0) {
                timerSisa--;
                if (timerSisa == 0) timerJalan = false;
            }
            String waktu = String.format(Locale.getDefault(),
                    "%02d:%02d", timerSisa / 60, timerSisa % 60);
            TextView besar = teks(waktu, 72,
                    Color.parseColor("#FF9F0A"), false);
            besar.setGravity(Gravity.CENTER);
            besar.setPadding(0, dp(40), 0, dp(30));
            isi.addView(besar);

            LinearLayout pilihan = new LinearLayout(this);
            int[] menit = {1, 5, 10, 30};
            for (int m : menit) {
                TextView p = teks(m + " mnt", 16, Color.WHITE, false);
                p.setGravity(Gravity.CENTER);
                p.setPadding(dp(8), dp(12), dp(8), dp(12));
                p.setOnClickListener(v -> {
                    timerSisa = m * 60;
                    timerJalan = false;
                    tampil();
                });
                pilihan.addView(p, new LinearLayout.LayoutParams(0,
                        LinearLayout.LayoutParams.WRAP_CONTENT, 1));
            }
            isi.addView(pilihan);

            TextView mulai = teks(timerJalan ? "Jeda" : "Mulai", 20,
                    Color.parseColor("#30D158"), true);
            mulai.setGravity(Gravity.CENTER);
            mulai.setPadding(dp(20), dp(24), dp(20), dp(16));
            mulai.setOnClickListener(v -> {
                if (timerSisa > 0) timerJalan = !timerJalan;
                tampil();
            });
            isi.addView(mulai);
        }

        LinearLayout bawah = new LinearLayout(this);
        String[] namaTab = {"🌐 Dunia", "⏱ Stopwatch", "⏲ Timer"};
        for (int i = 0; i < 3; i++) {
            final int idx = i;
            TextView t = teks(namaTab[i], 13,
                    tab == i ? Color.parseColor("#FF9F0A")
                            : Color.parseColor("#8E8E93"), false);
            t.setGravity(Gravity.CENTER);
            t.setPadding(0, dp(12), 0, dp(8));
            t.setOnClickListener(v -> {
                tab = idx;
                tampil();
            });
            bawah.addView(t, new LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        }
        root.addView(bawah);

        setContentView(root);
    }
}
