package com.tama.itama;

import android.app.Activity;
import android.app.TimePickerDialog;
import android.content.SharedPreferences;
import android.content.res.Configuration;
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
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class ClockActivity extends Activity {

    private static final String[][] KOTA = {
            {"Semarang", "Asia/Jakarta"}, {"Jakarta", "Asia/Jakarta"},
            {"Makassar", "Asia/Makassar"}, {"Jayapura", "Asia/Jayapura"},
            {"Singapura", "Asia/Singapore"}, {"Tokyo", "Asia/Tokyo"},
            {"London", "Europe/London"}, {"New York", "America/New_York"}
    };

    private boolean gelap;
    private int BG, TEKS, ABU, GARIS, KARTU;
    private final int ORANYE = Color.parseColor("#FF9F0A");
    private final int HIJAU = Color.parseColor("#30D158");

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final ArrayList<TextView> jamKota = new ArrayList<>();
    private final ArrayList<TextView> infoKota = new ArrayList<>();
    private final ArrayList<Long> lap = new ArrayList<>();
    private int tab = 0;
    private long stopMulai, stopTotal, lapTerakhir;
    private boolean stopJalan;
    private long timerSisa, timerSelesai;
    private boolean timerJalan;
    private Ringtone bunyi;
    private TextView angka, tombolMulai, tombolKiri;
    private LinearLayout daftarLap;
    private String alarmTerakhirBunyi = "";

    private final Runnable detak = new Runnable() {
        @Override
        public void run() {
            segarkan();
            cekAlarm();
            handler.postDelayed(this, tab == 2 && stopJalan ? 30 : 250);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        gelap = (getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        BG = gelap ? Color.BLACK : Color.WHITE;
        TEKS = gelap ? Color.WHITE : Color.BLACK;
        ABU = Color.parseColor("#8E8E93");
        GARIS = gelap ? Color.parseColor("#2C2C2E")
                : Color.parseColor("#E5E5EA");
        KARTU = gelap ? Color.parseColor("#1C1C1E")
                : Color.parseColor("#F2F2F7");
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

    private SharedPreferences prefs() {
        return getSharedPreferences("jam", MODE_PRIVATE);
    }

    private void bangun() {
        jamKota.clear();
        infoKota.clear();
        angka = null;
        tombolMulai = null;
        tombolKiri = null;
        daftarLap = null;

        FrameLayout bingkai = new FrameLayout(this);
        bingkai.setBackgroundColor(BG);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(48), dp(20), dp(110));

        // Bar atas: Edit kiri, + kanan
        LinearLayout atas = new LinearLayout(this);
        atas.setGravity(Gravity.CENTER_VERTICAL);
        TextView edit = teks(tab == 0 || tab == 1 ? "Edit" : "", 17, ORANYE);
        edit.setOnClickListener(v -> Toast.makeText(this,
                "Tahan item buat menghapus", Toast.LENGTH_SHORT).show());
        atas.addView(edit, new LinearLayout.LayoutParams(0, -2, 1));
        if (tab == 0 || tab == 1) {
            TextView tambah = teks("+", 30, ORANYE);
            tambah.setOnClickListener(v -> {
                if (tab == 1) tambahAlarm();
                else Toast.makeText(this, "Kota sudah lengkap bung",
                        Toast.LENGTH_SHORT).show();
            });
            atas.addView(tambah);
        }
        root.addView(atas);

        String[] judulTab = {"Jam Dunia", "Alarm", "Stopwatch", "Timer"};
        TextView judul = teks(judulTab[tab], 34, TEKS);
        judul.setTypeface(Typeface.DEFAULT_BOLD);
        judul.setPadding(0, dp(4), 0, dp(8));
        root.addView(judul);

        LinearLayout isi = new LinearLayout(this);
        isi.setOrientation(LinearLayout.VERTICAL);
        root.addView(isi, new LinearLayout.LayoutParams(-1, 0, 1));

        if (tab == 0) isiDunia(isi);
        else if (tab == 1) isiAlarm(isi);
        else isiPenghitung(isi);

        bingkai.addView(root);
        bingkai.addView(tabBar(judulTab));
        setContentView(bingkai);
        segarkan();
    }

    // Tab bar kapsul kaca melayang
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

        String[] ikonTab = {"◎", "◷", "◔", "◑"};
        for (int i = 0; i < 4; i++) {
            final int idx = i;
            LinearLayout sel = new LinearLayout(this);
            sel.setOrientation(LinearLayout.VERTICAL);
            sel.setGravity(Gravity.CENTER);
            sel.setPadding(0, dp(6), 0, dp(6));
            if (tab == i) {
                sel.setBackground(latar(gelap
                        ? Color.parseColor("#3A3A3C")
                        : Color.parseColor("#E5E5EA"), 100));
            }
            int warna = tab == i ? ORANYE : ABU;
            TextView ikon = teks(ikonTab[i], 20, warna);
            ikon.setGravity(Gravity.CENTER);
            TextView nama = teks(judulTab[i], 10, warna);
            nama.setGravity(Gravity.CENTER);
            sel.addView(ikon);
            sel.addView(nama);
            sel.setOnClickListener(v -> {
                tab = idx;
                bangun();
            });
            bawah.addView(sel, new LinearLayout.LayoutParams(0, -2, 1));
        }
        return bawah;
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
            kiri.addView(teks(k[0], 24, TEKS));
            baris.addView(kiri, new LinearLayout.LayoutParams(0, -2, 1));
            TextView jam = teks("", 46, TEKS);
            jam.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
            jamKota.add(jam);
            baris.addView(jam);
            daftar.addView(baris);
            View garis = new View(this);
            garis.setBackgroundColor(GARIS);
            daftar.addView(garis, new LinearLayout.LayoutParams(-1, dp(1)));
        }
    }

    // ---------- Alarm ----------
    private ArrayList<String> daftarAlarm() {
        String simpan = prefs().getString("alarm",
                "05.00|1,06.00|0,07.30|1");
        ArrayList<String> hasil = new ArrayList<>();
        if (!simpan.isEmpty()) {
            for (String s : simpan.split(",")) hasil.add(s);
        }
        return hasil;
    }

    private void simpanAlarm(ArrayList<String> daftar) {
        prefs().edit().putString("alarm",
                String.join(",", daftar)).apply();
    }

    private void isiAlarm(LinearLayout isi) {
        TextView tidur = teks("Tidur | Bangun", 20, TEKS);
        tidur.setTypeface(Typeface.DEFAULT_BOLD);
        tidur.setPadding(0, dp(10), 0, dp(6));
        isi.addView(tidur);
        TextView infoTidur = teks("Tidak Ada Alarm", 16, ABU);
        infoTidur.setPadding(0, 0, 0, dp(16));
        isi.addView(infoTidur);

        TextView lain = teks("Lainnya", 20, TEKS);
        lain.setTypeface(Typeface.DEFAULT_BOLD);
        lain.setPadding(0, dp(6), 0, dp(6));
        isi.addView(lain);

        ScrollView gulir = new ScrollView(this);
        gulir.setVerticalScrollBarEnabled(false);
        LinearLayout daftar = new LinearLayout(this);
        daftar.setOrientation(LinearLayout.VERTICAL);
        gulir.addView(daftar);
        isi.addView(gulir);

        ArrayList<String> alarm = daftarAlarm();
        for (int i = 0; i < alarm.size(); i++) {
            final int idx = i;
            String[] bagian = alarm.get(i).split("\\|");
            boolean nyala = bagian[1].equals("1");

            LinearLayout baris = new LinearLayout(this);
            baris.setGravity(Gravity.CENTER_VERTICAL);
            baris.setPadding(0, dp(12), 0, dp(12));
            LinearLayout kiri = new LinearLayout(this);
            kiri.setOrientation(LinearLayout.VERTICAL);
            TextView jam = teks(bagian[0], 44, nyala ? TEKS : ABU);
            jam.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
            kiri.addView(jam);
            kiri.addView(teks("Alarm", 14, nyala ? TEKS : ABU));
            baris.addView(kiri, new LinearLayout.LayoutParams(0, -2, 1));

            // Sakelar hijau ala iOS
            FrameLayout sakelar = new FrameLayout(this);
            sakelar.setBackground(latar(nyala ? HIJAU
                    : Color.parseColor("#E9E9EA"), 100));
            View bulatPutih = new View(this);
            GradientDrawable b = new GradientDrawable();
            b.setShape(GradientDrawable.OVAL);
            b.setColor(Color.WHITE);
            bulatPutih.setBackground(b);
            FrameLayout.LayoutParams bp =
                    new FrameLayout.LayoutParams(dp(27), dp(27));
            bp.gravity = (nyala ? Gravity.END : Gravity.START)
                    | Gravity.CENTER_VERTICAL;
            bp.setMargins(dp(2), 0, dp(2), 0);
            sakelar.addView(bulatPutih, bp);
            sakelar.setOnClickListener(v -> {
                ArrayList<String> a = daftarAlarm();
                String[] bg = a.get(idx).split("\\|");
                a.set(idx, bg[0] + "|" + (bg[1].equals("1") ? "0" : "1"));
                simpanAlarm(a);
                bangun();
            });
            baris.addView(sakelar,
                    new LinearLayout.LayoutParams(dp(51), dp(31)));
            baris.setOnLongClickListener(v -> {
                ArrayList<String> a = daftarAlarm();
                a.remove(idx);
                simpanAlarm(a);
                bangun();
                return true;
            });
            daftar.addView(baris);
            View garis = new View(this);
            garis.setBackgroundColor(GARIS);
            daftar.addView(garis, new LinearLayout.LayoutParams(-1, dp(1)));
        }
    }

    private void tambahAlarm() {
        Calendar c = Calendar.getInstance();
        new TimePickerDialog(this, (v, jam, menit) -> {
            ArrayList<String> a = daftarAlarm();
            a.add(String.format(Locale.US, "%02d.%02d|1", jam, menit));
            simpanAlarm(a);
            bangun();
        }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true).show();
    }

    private void cekAlarm() {
        Calendar c = Calendar.getInstance();
        String sekarang = String.format(Locale.US, "%02d.%02d",
                c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE));
        if (sekarang.equals(alarmTerakhirBunyi)) return;
        for (String a : daftarAlarm()) {
            String[] bagian = a.split("\\|");
            if (bagian[1].equals("1") && bagian[0].equals(sekarang)
                    && c.get(Calendar.SECOND) < 2) {
                alarmTerakhirBunyi = sekarang;
                bunyi = RingtoneManager.getRingtone(this,
                        RingtoneManager.getDefaultUri(
                                RingtoneManager.TYPE_ALARM));
                if (bunyi != null) bunyi.play();
                Toast.makeText(this, "Alarm " + sekarang,
                        Toast.LENGTH_LONG).show();
            }
        }
    }

    // ---------- Stopwatch dan Timer ----------
    private void isiPenghitung(LinearLayout isi) {
        angka = teks("", 72, TEKS);
        angka.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
        angka.setGravity(Gravity.CENTER);
        angka.setPadding(0, dp(36), 0, dp(10));
        isi.addView(angka);

        if (tab == 3) {
            LinearLayout pilihan = new LinearLayout(this);
            pilihan.setPadding(0, dp(16), 0, dp(6));
            int[] menit = {1, 5, 10, 30};
            for (int m : menit) {
                TextView p = teks(m + " mnt", 15, TEKS);
                p.setGravity(Gravity.CENTER);
                p.setPadding(0, dp(9), 0, dp(9));
                p.setBackground(latar(KARTU, 18));
                p.setOnClickListener(v -> {
                    hentikanBunyi();
                    timerJalan = false;
                    timerSisa = m * 60000L;
                    segarkan();
                });
                LinearLayout.LayoutParams pp =
                        new LinearLayout.LayoutParams(0, -2, 1);
                pp.leftMargin = dp(4);
                pp.rightMargin = dp(4);
                pilihan.addView(p, pp);
            }
            isi.addView(pilihan);
        }

        LinearLayout tombol = new LinearLayout(this);
        tombol.setGravity(Gravity.CENTER);
        tombol.setPadding(0, dp(26), 0, dp(10));
        tombolKiri = bulat(tab == 2 ? "Lap" : "Batal",
                gelap ? "#333333" : "#E5E5EA", TEKS);
        tombolKiri.setOnClickListener(v -> tombolKiriDitekan());
        tombol.addView(tombolKiri,
                new LinearLayout.LayoutParams(dp(86), dp(86)));
        tombol.addView(new View(this),
                new LinearLayout.LayoutParams(dp(96), 1));
        tombolMulai = bulat("Mulai", "#0A3D1C", HIJAU);
        tombolMulai.setOnClickListener(v -> mulaiAtauJeda());
        tombol.addView(tombolMulai,
                new LinearLayout.LayoutParams(dp(86), dp(86)));
        isi.addView(tombol);

        if (tab == 2) {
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
        t.setBackground(d);
        return t;
    }

    private void tombolKiriDitekan() {
        if (tab == 2) {
            if (stopJalan) {
                long total = stopTotal
                        + SystemClock.elapsedRealtime() - stopMulai;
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
            int warna = TEKS;
            if (lap.size() > 1 && l == tercepat) warna = HIJAU;
            if (lap.size() > 1 && l == terlambat)
                warna = Color.parseColor("#FF453A");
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
        if (tab == 2) {
            if (stopJalan) stopTotal += kini - stopMulai;
            else stopMulai = kini;
            stopJalan = !stopJalan;
        } else if (timerJalan) {
            timerSisa = timerSelesai - kini;
            timerJalan = false;
        } else if (timerSisa > 0) {
            timerSelesai = kini + timerSisa;
            timerJalan = true;
            getWindow().addFlags(
                    WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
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
                    RingtoneManager.getDefaultUri(
                            RingtoneManager.TYPE_ALARM));
            if (bunyi != null) bunyi.play();
        }
        if (!timerJalan) {
            getWindow().clearFlags(
                    WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        }

        if (tab == 0) {
            SimpleDateFormat f =
                    new SimpleDateFormat("HH.mm", Locale.getDefault());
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
                if (calKota.get(Calendar.YEAR)
                        != calLokal.get(Calendar.YEAR)) {
                    bedaHari = calKota.get(Calendar.YEAR)
                            > calLokal.get(Calendar.YEAR) ? 1 : -1;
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
        if (tab == 2) {
            jalan = stopJalan;
            long ms = stopTotal + (stopJalan ? kini - stopMulai : 0);
            angka.setText(formatStop(ms));
            tombolKiri.setText(jalan || stopTotal == 0 ? "Lap" : "Reset");
        } else {
            jalan = timerJalan;
            long ms = timerJalan ? timerSelesai - kini : timerSisa;
            long detik = (ms + 999) / 1000;
            angka.setText(String.format(Locale.US, "%02d:%02d",
                    detik / 60, detik % 60));
        }

        if (jalan) {
            tombolMulai.setText(tab == 2 ? "Stop" : "Jeda");
            tombolMulai.setTextColor(Color.parseColor("#FF453A"));
            GradientDrawable d = new GradientDrawable();
            d.setShape(GradientDrawable.OVAL);
            d.setColor(Color.parseColor(gelap ? "#3D0A0A" : "#FFE5E5"));
            tombolMulai.setBackground(d);
        } else {
            tombolMulai.setText("Mulai");
            tombolMulai.setTextColor(HIJAU);
            GradientDrawable d = new GradientDrawable();
            d.setShape(GradientDrawable.OVAL);
            d.setColor(Color.parseColor(gelap ? "#0A3D1C" : "#E2F7E8"));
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
