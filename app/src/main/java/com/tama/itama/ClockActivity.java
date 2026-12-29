package com.tama.itama;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class ClockActivity extends Activity {

    private static final String[][] KOTA = {
            {"Bekasi", "Asia/Jakarta"}, {"Jakarta", "Asia/Jakarta"},
            {"Makassar", "Asia/Makassar"}, {"Jayapura", "Asia/Jayapura"},
            {"Singapura", "Asia/Singapore"}, {"Tokyo", "Asia/Tokyo"},
            {"London", "Europe/London"}, {"New York", "America/New_York"},
            {"Los Angeles", "America/Los_Angeles"}
    };

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final ArrayList<TextView> jamKota = new ArrayList<>();
    private int tab = 0;
    private long stopMulai, stopTotal;
    private boolean stopJalan;
    private long timerSisa;      // milidetik
    private long timerSelesai;   // waktu habis menurut elapsedRealtime
    private boolean timerJalan;
    private Ringtone bunyi;
    private TextView angka, tombolMulai;

    private final Runnable detak = new Runnable() {
        @Override
        public void run() {
            segarkan();
            handler.postDelayed(this, tab == 1 && stopJalan ? 30 : 200);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        bangun();
    }

    @Override
    protected void onResume() {
        super.onResume();
        handler.post(detak);
    }

    @Override
    protected void onPause() {
        handler.removeCallbacks(detak);
        hentikanBunyi();
        super.onPause();
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private TextView teks(String s, int ukuran, int warna) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(ukuran);
        t.setTextColor(warna);
        return t;
    }

    private void bangun() {
        jamKota.clear();
        angka = null;
        tombolMulai = null;

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.BLACK);
        root.setPadding(dp(20), dp(40), dp(20), dp(16));

        TextView kembali = teks("‹  Kembali", 17, Color.parseColor("#FF9F0A"));
        kembali.setPadding(0, dp(8), 0, dp(8));
        kembali.setOnClickListener(v -> finish());
        root.addView(kembali);

        String[] judulTab = {"Jam Dunia", "Stopwatch", "Timer"};
        TextView judul = teks(judulTab[tab], 34, Color.WHITE);
        judul.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(judul);

        LinearLayout isi = new LinearLayout(this);
        isi.setOrientation(LinearLayout.VERTICAL);
        isi.setGravity(tab == 0 ? Gravity.TOP : Gravity.CENTER);
        root.addView(isi, new LinearLayout.LayoutParams(-1, 0, 1));

        if (tab == 0) isiDunia(isi);
        else isiPenghitung(isi);

        LinearLayout bawah = new LinearLayout(this);
        String[] namaTab = {"Jam Dunia", "Stopwatch", "Timer"};
        for (int i = 0; i < 3; i++) {
            final int idx = i;
            TextView t = teks(namaTab[i], 13,
                    Color.parseColor(tab == i ? "#FF9F0A" : "#8E8E93"));
            t.setGravity(Gravity.CENTER);
            t.setPadding(0, dp(14), 0, dp(12));
            t.setOnClickListener(v -> {
                tab = idx;
                bangun();
            });
            bawah.addView(t, new LinearLayout.LayoutParams(0, -2, 1));
        }
        root.addView(bawah);

        setContentView(root);
        segarkan();
    }

    private void isiDunia(LinearLayout isi) {
        ScrollView gulir = new ScrollView(this);
        LinearLayout daftar = new LinearLayout(this);
        daftar.setOrientation(LinearLayout.VERTICAL);
        gulir.addView(daftar);
        isi.addView(gulir);

        for (String[] k : KOTA) {
            LinearLayout baris = new LinearLayout(this);
            baris.setGravity(Gravity.CENTER_VERTICAL);
            baris.setPadding(0, dp(10), 0, dp(10));
            baris.addView(teks(k[0], 22, Color.WHITE),
                    new LinearLayout.LayoutParams(0, -2, 1));
            TextView jam = teks("", 44, Color.WHITE);
            jam.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
            jamKota.add(jam);
            baris.addView(jam);
            daftar.addView(baris);

            View garis = new View(this);
            garis.setBackgroundColor(Color.parseColor("#2C2C2E"));
            daftar.addView(garis, new LinearLayout.LayoutParams(-1, dp(1)));
        }
    }

    private void isiPenghitung(LinearLayout isi) {
        angka = teks("", 68, Color.WHITE);
        angka.setTypeface(Typeface.MONOSPACE);
        angka.setGravity(Gravity.CENTER);
        angka.setPadding(0, 0, 0, dp(40));
        isi.addView(angka, new LinearLayout.LayoutParams(-1, -2));

        if (tab == 2) {
            LinearLayout pilihan = new LinearLayout(this);
            int[] menit = {1, 5, 10, 30};
            for (int m : menit) {
                TextView p = teks(m + " mnt", 16, Color.WHITE);
                p.setGravity(Gravity.CENTER);
                p.setPadding(0, dp(12), 0, dp(12));
                p.setOnClickListener(v -> {
                    hentikanBunyi();
                    timerJalan = false;
                    timerSisa = m * 60000L;
                    segarkan();
                });
                pilihan.addView(p, new LinearLayout.LayoutParams(0, -2, 1));
            }
            isi.addView(pilihan);
        }

        LinearLayout tombol = new LinearLayout(this);
        tombol.setGravity(Gravity.CENTER);
        tombol.setPadding(0, dp(30), 0, 0);

        TextView reset = bulat("Reset", "#333333");
        reset.setOnClickListener(v -> {
            if (tab == 1) {
                stopJalan = false;
                stopTotal = 0;
            } else {
                hentikanBunyi();
                timerJalan = false;
                timerSisa = 0;
            }
            segarkan();
        });
        tombol.addView(reset, new LinearLayout.LayoutParams(dp(84), dp(84)));

        tombol.addView(new View(this), new LinearLayout.LayoutParams(dp(100), 1));

        tombolMulai = bulat("Mulai", "#0A3D1C");
        tombolMulai.setOnClickListener(v -> mulaiAtauJeda());
        tombol.addView(tombolMulai, new LinearLayout.LayoutParams(dp(84), dp(84)));
        isi.addView(tombol);
    }

    private TextView bulat(String s, String warna) {
        TextView t = teks(s, 17, Color.WHITE);
        t.setGravity(Gravity.CENTER);
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.OVAL);
        d.setColor(Color.parseColor(warna));
        t.setBackground(d);
        return t;
    }

    private void mulaiAtauJeda() {
        long kini = SystemClock.elapsedRealtime();
        if (tab == 1) {
            if (stopJalan) stopTotal += kini - stopMulai;
            else stopMulai = kini;
            stopJalan = !stopJalan;
        } else if (timerJalan) {
            timerSisa = timerSelesai - kini;
            timerJalan = false;
        } else if (timerSisa > 0) {
            timerSelesai = kini + timerSisa;
            timerJalan = true;
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        }
        handler.removeCallbacks(detak);
        handler.post(detak);
    }

    private void segarkan() {
        long kini = SystemClock.elapsedRealtime();

        if (timerJalan && kini >= timerSelesai) {
            timerJalan = false;
            timerSisa = 0;
            bunyi = RingtoneManager.getRingtone(this,
                    RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM));
            if (bunyi != null) bunyi.play();
        }
        if (!timerJalan) {
            getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        }

        if (tab == 0) {
            SimpleDateFormat f = new SimpleDateFormat("HH.mm", Locale.getDefault());
            Date sekarang = new Date();
            for (int i = 0; i < jamKota.size(); i++) {
                f.setTimeZone(TimeZone.getTimeZone(KOTA[i][1]));
                jamKota.get(i).setText(f.format(sekarang));
            }
            return;
        }

        boolean jalan;
        if (tab == 1) {
            jalan = stopJalan;
            long ms = stopTotal + (stopJalan ? kini - stopMulai : 0);
            angka.setText(String.format(Locale.US, "%02d:%02d.%02d",
                    ms / 60000, ms / 1000 % 60, ms / 10 % 100));
        } else {
            jalan = timerJalan;
            long ms = timerJalan ? timerSelesai - kini : timerSisa;
            long detik = (ms + 999) / 1000;
            angka.setText(String.format(Locale.US, "%02d:%02d", detik / 60, detik % 60));
        }
        tombolMulai.setText(jalan ? (tab == 1 ? "Stop" : "Jeda") : "Mulai");
    }

    private void hentikanBunyi() {
        if (bunyi != null) {
            bunyi.stop();
            bunyi = null;
        }
    }
}
