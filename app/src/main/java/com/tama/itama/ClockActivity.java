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
import java.util.Calendar;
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

    private final int ORANYE = Color.parseColor("#FF9F0A");
    private final int ABU = Color.parseColor("#8E8E93");
    private final int GARIS = Color.parseColor("#2C2C2E");

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final ArrayList<TextView> jamKota = new ArrayList<>();
    private final ArrayList<TextView> infoKota = new ArrayList<>();
    private final ArrayList<Long> lap = new ArrayList<>();
    private int tab = 0;
    private long stopMulai, stopTotal, lapTerakhir;
    private boolean stopJalan;
    private long timerSisa;
    private long timerSelesai;
    private boolean timerJalan;
    private Ringtone bunyi;
    private TextView angka, tombolMulai, tombolKiri;
    private LinearLayout daftarLap;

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

    private GradientDrawable latar(int warna, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(warna);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private void bangun() {
        jamKota.clear();
        infoKota.clear();
        angka = null;
        tombolMulai = null;
        tombolKiri = null;
        daftarLap = null;

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.BLACK);
        root.setPadding(dp(20), dp(48), dp(20), dp(10));

        String[] judulTab = {"Jam Dunia", "Stopwatch", "Timer"};
        TextView judul = teks(judulTab[tab], 34, Color.WHITE);
        judul.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(judul);

        LinearLayout isi = new LinearLayout(this);
        isi.setOrientation(LinearLayout.VERTICAL);
        root.addView(isi, new LinearLayout.LayoutParams(-1, 0, 1));

        if (tab == 0) isiDunia(isi);
        else isiPenghitung(isi);

        // Garis di atas tab bar
        View garisTab = new View(this);
        garisTab.setBackgroundColor(GARIS);
        root.addView(garisTab, new LinearLayout.LayoutParams(-1, dp(1)));

        LinearLayout bawah = new LinearLayout(this);
        String[] ikonTab = {"◎", "◷", "◔"};
        for (int i = 0; i < 3; i++) {
            final int idx = i;
            LinearLayout sel = new LinearLayout(this);
            sel.setOrientation(LinearLayout.VERTICAL);
            sel.setGravity(Gravity.CENTER);
            sel.setPadding(0, dp(8), 0, dp(6));
            int warna = tab == i ? ORANYE : ABU;
            TextView ikon = teks(ikonTab[i], 22, warna);
            ikon.setGravity(Gravity.CENTER);
            TextView nama = teks(judulTab[i], 11, warna);
            nama.setGravity(Gravity.CENTER);
            sel.addView(ikon);
            sel.addView(nama);
            sel.setOnClickListener(v -> {
                tab = idx;
                bangun();
            });
            bawah.addView(sel, new LinearLayout.LayoutParams(0, -2, 1));
        }
        root.addView(bawah);

        setContentView(root);
        segarkan();
    }

    private void isiDunia(LinearLayout isi) {
        ScrollView gulir = new ScrollView(this);
        gulir.setVerticalScrollBarEnabled(false);
        LinearLayout daftar = new LinearLayout(this);
        daftar.setOrientation(LinearLayout.VERTICAL);
        gulir.addView(daftar);
        isi.addView(gulir);

        for (String[] k : KOTA) {
            LinearLayout baris = new LinearLayout(this);
            baris.setGravity(Gravity.CENTER_VERTICAL);
            baris.setPadding(0, dp(10), 0, dp(10));

            LinearLayout kiri = new LinearLayout(this);
            kiri.setOrientation(LinearLayout.VERTICAL);
            TextView info = teks("", 13, ABU);
            infoKota.add(info);
            kiri.addView(info);
            kiri.addView(teks(k[0], 24, Color.WHITE));
            baris.addView(kiri, new LinearLayout.LayoutParams(0, -2, 1));

            TextView jam = teks("", 46, Color.WHITE);
            jam.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
            jamKota.add(jam);
            baris.addView(jam);
            daftar.addView(baris);

            View garis = new View(this);
            garis.setBackgroundColor(GARIS);
            daftar.addView(garis, new LinearLayout.LayoutParams(-1, dp(1)));
        }
    }

    private void isiPenghitung(LinearLayout isi) {
        angka = teks("", 72, Color.WHITE);
        angka.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
        angka.setGravity(Gravity.CENTER);
        angka.setPadding(0, dp(36), 0, dp(10));
        isi.addView(angka, new LinearLayout.LayoutParams(-1, -2));

        if (tab == 2) {
            LinearLayout pilihan = new LinearLayout(this);
            pilihan.setPadding(0, dp(16), 0, dp(6));
            int[] menit = {1, 5, 10, 30};
            for (int m : menit) {
                TextView p = teks(m + " mnt", 15, Color.WHITE);
                p.setGravity(Gravity.CENTER);
                p.setPadding(0, dp(9), 0, dp(9));
                p.setBackground(latar(Color.parseColor("#1C1C1E"), 18));
                p.setOnClickListener(v -> {
                    hentikanBunyi();
                    timerJalan = false;
                    timerSisa = m * 60000L;
                    segarkan();
                });
                LinearLayout.LayoutParams pp = new LinearLayout.LayoutParams(0, -2, 1);
                pp.leftMargin = dp(4);
                pp.rightMargin = dp(4);
                pilihan.addView(p, pp);
            }
            isi.addView(pilihan);

            LinearLayout ubah = new LinearLayout(this);
            ubah.setGravity(Gravity.CENTER);
            TextView kurang = teks("− 1 mnt", 15, ORANYE);
            kurang.setPadding(dp(20), dp(12), dp(20), dp(12));
            kurang.setOnClickListener(v -> {
                if (!timerJalan) timerSisa = Math.max(0, timerSisa - 60000L);
                segarkan();
            });
            TextView tambah = teks("+ 1 mnt", 15, ORANYE);
            tambah.setPadding(dp(20), dp(12), dp(20), dp(12));
            tambah.setOnClickListener(v -> {
                if (!timerJalan) timerSisa += 60000L;
                segarkan();
            });
            ubah.addView(kurang);
            ubah.addView(tambah);
            isi.addView(ubah);
        }

        LinearLayout tombol = new LinearLayout(this);
        tombol.setGravity(Gravity.CENTER);
        tombol.setPadding(0, dp(26), 0, dp(10));

        tombolKiri = bulat(tab == 1 ? "Lap" : "Batal", "#333333", Color.WHITE);
        tombolKiri.setOnClickListener(v -> tombolKiriDitekan());
        tombol.addView(tombolKiri, new LinearLayout.LayoutParams(dp(86), dp(86)));
        tombol.addView(new View(this), new LinearLayout.LayoutParams(dp(96), 1));
        tombolMulai = bulat("Mulai", "#0A3D1C", Color.parseColor("#30D158"));
        tombolMulai.setOnClickListener(v -> mulaiAtauJeda());
        tombol.addView(tombolMulai, new LinearLayout.LayoutParams(dp(86), dp(86)));
        isi.addView(tombol);

        if (tab == 1) {
            ScrollView gulir = new ScrollView(this);
            gulir.setVerticalScrollBarEnabled(false);
            daftarLap = new LinearLayout(this);
            daftarLap.setOrientation(LinearLayout.VERTICAL);
            gulir.addView(daftarLap);
            isi.addView(gulir, new LinearLayout.LayoutParams(-1, 0, 1));
            gambarLap();
        }
    }

    private TextView bulat(String s, String warnaLatar, int warnaTeks) {
        TextView t = teks(s, 17, warnaTeks);
        t.setGravity(Gravity.CENTER);
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.OVAL);
        d.setColor(Color.parseColor(warnaLatar));
        // Cincin tipis di dalam tombol, ciri khas iOS
        d.setStroke(dp(2), Color.parseColor("#000000"));
        t.setBackground(d);
        return t;
    }

    private void tombolKiriDitekan() {
        if (tab == 1) {
            if (stopJalan) {
                long total = stopTotal + SystemClock.elapsedRealtime() - stopMulai;
                lap.add(total - lapTerakhir);
                lapTerakhir = total;
                gambarLap();
            } else {
                stopTotal = 0;
                lapTerakhir = 0;
                lap.clear();
                gambarLap();
            }
        } else {
            hentikanBunyi();
            timerJalan = false;
            timerSisa = 0;
        }
        segarkan();
    }

    private String formatStop(long ms) {
        return String.format(Locale.US, "%02d:%02d.%02d",
                ms / 60000, ms / 1000 % 60, ms / 10 % 100);
    }

    private void gambarLap() {
        if (daftarLap == null) return;
        daftarLap.removeAllViews();
        long tercepat = Long.MAX_VALUE, terlambat = Long.MIN_VALUE;
        for (long l : lap) {
            tercepat = Math.min(tercepat, l);
            terlambat = Math.max(terlambat, l);
        }
        for (int i = lap.size() - 1; i >= 0; i--) {
            long l = lap.get(i);
            int warna = Color.WHITE;
            if (lap.size() > 1 && l == tercepat) warna = Color.parseColor("#30D158");
            if (lap.size() > 1 && l == terlambat) warna = Color.parseColor("#FF453A");

            LinearLayout baris = new LinearLayout(this);
            baris.setPadding(0, dp(11), 0, dp(11));
            baris.addView(teks("Lap " + (i + 1), 16, warna),
                    new LinearLayout.LayoutParams(0, -2, 1));
            baris.addView(teks(formatStop(l), 16, warna));
            daftarLap.addView(baris);

            View garis = new View(this);
            garis.setBackgroundColor(GARIS);
            daftarLap.addView(garis, new LinearLayout.LayoutParams(-1, dp(1)));
        }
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
            TimeZone lokal = TimeZone.getDefault();
            Calendar calLokal = Calendar.getInstance(lokal);

            for (int i = 0; i < jamKota.size(); i++) {
                TimeZone zona = TimeZone.getTimeZone(KOTA[i][1]);
                f.setTimeZone(zona);
                jamKota.get(i).setText(f.format(sekarang));

                Calendar calKota = Calendar.getInstance(zona);
                int bedaHari = calKota.get(Calendar.DAY_OF_YEAR)
                        - calLokal.get(Calendar.DAY_OF_YEAR);
                if (calKota.get(Calendar.YEAR) != calLokal.get(Calendar.YEAR)) {
                    bedaHari = calKota.get(Calendar.YEAR) > calLokal.get(Calendar.YEAR) ? 1 : -1;
                }
                String hari = bedaHari == 0 ? "Hari ini"
                        : bedaHari > 0 ? "Besok" : "Kemarin";
                int bedaJam = (zona.getOffset(sekarang.getTime())
                        - lokal.getOffset(sekarang.getTime())) / 3600000;
                String selisih = bedaJam == 0 ? "sama dengan sini"
                        : (bedaJam > 0 ? "+" : "") + bedaJam + " jam";
                infoKota.get(i).setText(hari + ", " + selisih);
            }
            return;
        }

        if (angka == null || tombolMulai == null) return;
        boolean jalan;
        if (tab == 1) {
            jalan = stopJalan;
            long ms = stopTotal + (stopJalan ? kini - stopMulai : 0);
            angka.setText(formatStop(ms));
            tombolKiri.setText(jalan || stopTotal == 0 ? "Lap" : "Reset");
        } else {
            jalan = timerJalan;
            long ms = timerJalan ? timerSelesai - kini : timerSisa;
            long detik = (ms + 999) / 1000;
            angka.setText(String.format(Locale.US, "%02d:%02d", detik / 60, detik % 60));
        }

        if (jalan) {
            tombolMulai.setText(tab == 1 ? "Stop" : "Jeda");
            tombolMulai.setTextColor(Color.parseColor("#FF453A"));
            GradientDrawable d = new GradientDrawable();
            d.setShape(GradientDrawable.OVAL);
            d.setColor(Color.parseColor("#3D0A0A"));
            tombolMulai.setBackground(d);
        } else {
            tombolMulai.setText("Mulai");
            tombolMulai.setTextColor(Color.parseColor("#30D158"));
            GradientDrawable d = new GradientDrawable();
            d.setShape(GradientDrawable.OVAL);
            d.setColor(Color.parseColor("#0A3D1C"));
            tombolMulai.setBackground(d);
        }
    }

    private void hentikanBunyi() {
        if (bunyi != null) {
            bunyi.stop();
            bunyi = null;
        }
    }
}
