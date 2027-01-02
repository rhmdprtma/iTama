package com.tama.itama;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class CalendarActivity extends Activity {

    private static final int MODE_BULAN = 0;
    private static final int MODE_TAHUN = 1;
    private static final int MODE_HARI = 2;

    private int mode = MODE_BULAN;
    private int tahun, bulan, dipilih;
    private boolean gelap;
    private int BG, TEKS, ABU, KAPSUL, GARIS;
    private final int MERAH = Color.parseColor("#FF3B30");
    private final int BIRU = Color.parseColor("#0A84FF");

    private final String[] namaBulan = {
            "Januari", "Februari", "Maret", "April", "Mei", "Juni",
            "Juli", "Agustus", "September", "Oktober", "November", "Desember"};
    private final String[] bulanSingkat = {
            "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
            "Jul", "Agu", "Sep", "Okt", "Nov", "Des"};
    private final String[] hariSingkat = {"M", "S", "S", "R", "K", "J", "S"};
    private final String[] namaHari = {
            "Minggu", "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu"};

    private final Map<String, View> posisiBulan = new HashMap<>();
    private ScrollView gulir;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Calendar c = Calendar.getInstance();
        tahun = c.get(Calendar.YEAR);
        bulan = c.get(Calendar.MONTH);
        dipilih = c.get(Calendar.DAY_OF_MONTH);

        // Ikut mode gelap-terang HP, bukan maksa sendiri
        gelap = (getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        BG = gelap ? Color.BLACK : Color.WHITE;
        TEKS = gelap ? Color.WHITE : Color.BLACK;
        ABU = Color.parseColor("#8E8E93");
        KAPSUL = gelap ? Color.parseColor("#1C1C1E")
                : Color.parseColor("#F2F2F7");
        GARIS = gelap ? Color.parseColor("#2C2C2E")
                : Color.parseColor("#E5E5EA");
        tampil();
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

    private GradientDrawable kapsul(int warna) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(warna);
        bg.setCornerRadius(dp(100));
        return bg;
    }

    private String kunci(int th, int bl, int tgl) {
        return th + "-" + (bl + 1) + "-" + tgl;
    }

    private SharedPreferences prefs() {
        return getSharedPreferences("kalender", MODE_PRIVATE);
    }

    private void tampil() {
        FrameLayout bingkai = new FrameLayout(this);
        bingkai.setBackgroundColor(BG);

        LinearLayout kolom = new LinearLayout(this);
        kolom.setOrientation(LinearLayout.VERTICAL);
        kolom.addView(barAtas());

        gulir = new ScrollView(this);
        gulir.setBackgroundColor(BG);
        LinearLayout isi = new LinearLayout(this);
        isi.setOrientation(LinearLayout.VERTICAL);
        isi.setPadding(dp(20), dp(6), dp(20), dp(110));
        if (mode == MODE_BULAN) isiBulan(isi);
        else if (mode == MODE_TAHUN) isiTahun(isi);
        else isiHari(isi);
        gulir.addView(isi);
        kolom.addView(gulir, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        bingkai.addView(kolom);
        bingkai.addView(barBawah());
        setContentView(bingkai);

        if (mode == MODE_BULAN) {
            View tujuan = posisiBulan.get(tahun + "-" + bulan);
            if (tujuan != null) gulir.post(() ->
                    gulir.scrollTo(0, Math.max(0, tujuan.getTop() - dp(10))));
        }
    }

    private LinearLayout barAtas() {
        LinearLayout atas = new LinearLayout(this);
        atas.setGravity(Gravity.CENTER_VERTICAL);
        atas.setPadding(dp(16), dp(48), dp(16), dp(8));

        String kiri = mode == MODE_BULAN ? "‹  " + tahun
                : mode == MODE_HARI ? "‹  " + namaBulan[bulan] : "‹  Kalender";
        TextView tombolKiri = teks(kiri, 17, TEKS, false);
        tombolKiri.setBackground(kapsul(KAPSUL));
        tombolKiri.setPadding(dp(18), dp(10), dp(18), dp(10));
        tombolKiri.setOnClickListener(v -> {
            mode = mode == MODE_BULAN ? MODE_TAHUN : MODE_BULAN;
            tampil();
        });
        atas.addView(tombolKiri);
        atas.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 1f));

        LinearLayout kanan = new LinearLayout(this);
        kanan.setGravity(Gravity.CENTER_VERTICAL);
        kanan.setBackground(kapsul(KAPSUL));
        kanan.setPadding(dp(8), dp(4), dp(8), dp(4));
        TextView cari = teks("⌕", 24, TEKS, false);
        cari.setPadding(dp(14), 0, dp(14), 0);
        cari.setOnClickListener(v -> cariAcara());
        kanan.addView(cari);
        TextView tambah = teks("+", 26, TEKS, false);
        tambah.setPadding(dp(14), 0, dp(14), 0);
        tambah.setOnClickListener(v -> tambahAcara());
        kanan.addView(tambah);
        atas.addView(kanan);
        return atas;
    }

    private LinearLayout barBawah() {
        LinearLayout bawah = new LinearLayout(this);
        bawah.setGravity(Gravity.CENTER_VERTICAL);
        bawah.setPadding(dp(16), 0, dp(16), dp(28));
        FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT);
        p.gravity = Gravity.BOTTOM;
        bawah.setLayoutParams(p);

        TextView hariIni = teks("Hari ini", 17, TEKS, false);
        hariIni.setBackground(kapsul(KAPSUL));
        hariIni.setPadding(dp(20), dp(12), dp(20), dp(12));
        hariIni.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            tahun = c.get(Calendar.YEAR);
            bulan = c.get(Calendar.MONTH);
            dipilih = c.get(Calendar.DAY_OF_MONTH);
            mode = MODE_BULAN;
            tampil();
        });
        bawah.addView(hariIni);
        bawah.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 1f));

        LinearLayout kanan = new LinearLayout(this);
        kanan.setBackground(kapsul(KAPSUL));
        kanan.setPadding(dp(8), dp(6), dp(8), dp(6));
        TextView seru = teks("ⓘ", 20, TEKS, false);
        seru.setPadding(dp(14), dp(4), dp(14), dp(4));
        seru.setOnClickListener(v -> Toast.makeText(this,
                "Tidak ada undangan", Toast.LENGTH_SHORT).show());
        kanan.addView(seru);
        TextView kotak = teks("✉", 20, TEKS, false);
        kotak.setPadding(dp(14), dp(4), dp(14), dp(4));
        kotak.setOnClickListener(v -> Toast.makeText(this,
                "Kotak masuk kosong", Toast.LENGTH_SHORT).show());
        kanan.addView(kotak);
        bawah.addView(kanan);
        return bawah;
    }

    // ---------- Tampilan bulan nyambung ----------
    private void isiBulan(LinearLayout isi) {
        posisiBulan.clear();
        Calendar hariIni = Calendar.getInstance();
        for (int geser = -6; geser < 30; geser++) {
            int bl = bulan + geser;
            int th = tahun + Math.floorDiv(bl, 12);
            bl = Math.floorMod(bl, 12);
            final int fTh = th, fBl = bl;

            TextView judul = teks(geser == 0 ? namaBulan[bl] : bulanSingkat[bl],
                    geser == 0 ? 34 : 22, TEKS, true);
            judul.setPadding(0, dp(18), 0, dp(10));
            isi.addView(judul);
            posisiBulan.put(th + "-" + bl, judul);

            if (geser == 0) {
                GridLayout gridHari = new GridLayout(this);
                gridHari.setColumnCount(7);
                for (int i = 0; i < 7; i++) {
                    TextView t = teks(hariSingkat[i], 12, ABU, true);
                    t.setGravity(Gravity.CENTER);
                    GridLayout.LayoutParams p = new GridLayout.LayoutParams(
                            GridLayout.spec(0, 1f), GridLayout.spec(i, 1f));
                    p.width = 0;
                    gridHari.addView(t, p);
                }
                isi.addView(gridHari);
            }

            Calendar c = Calendar.getInstance();
            c.set(th, bl, 1);
            int mulai = c.get(Calendar.DAY_OF_WEEK) - 1;
            int jumlah = c.getActualMaximum(Calendar.DAY_OF_MONTH);
            int baris = (mulai + jumlah + 6) / 7;

            GridLayout grid = new GridLayout(this);
            grid.setColumnCount(7);
            for (int i = 0; i < baris * 7; i++) {
                FrameLayout sel = new FrameLayout(this);
                GridLayout.LayoutParams p = new GridLayout.LayoutParams(
                        GridLayout.spec(i / 7, 1f), GridLayout.spec(i % 7, 1f));
                p.width = 0;
                p.height = dp(52);
                grid.addView(sel, p);
                int tgl = i - mulai + 1;
                if (tgl < 1 || tgl > jumlah) continue;

                boolean iniHariIni = th == hariIni.get(Calendar.YEAR)
                        && bl == hariIni.get(Calendar.MONTH)
                        && tgl == hariIni.get(Calendar.DAY_OF_MONTH);
                TextView angka = teks(String.valueOf(tgl), 19,
                        iniHariIni ? Color.WHITE : TEKS, iniHariIni);
                angka.setGravity(Gravity.CENTER);
                if (iniHariIni) angka.setBackground(kapsul(MERAH));
                FrameLayout.LayoutParams ap =
                        new FrameLayout.LayoutParams(dp(42), dp(42));
                ap.gravity = Gravity.CENTER_HORIZONTAL | Gravity.TOP;
                sel.addView(angka, ap);

                if (prefs().contains(kunci(th, bl, tgl))) {
                    TextView titik = teks("•", 16, BIRU, true);
                    titik.setGravity(Gravity.CENTER);
                    FrameLayout.LayoutParams tp = new FrameLayout.LayoutParams(
                            FrameLayout.LayoutParams.MATCH_PARENT, dp(16));
                    tp.gravity = Gravity.BOTTOM;
                    sel.addView(titik, tp);
                }
                final int fTgl = tgl;
                sel.setOnClickListener(v -> {
                    tahun = fTh; bulan = fBl; dipilih = fTgl;
                    mode = MODE_HARI;
                    tampil();
                });
            }
            isi.addView(grid);
        }
    }

    // ---------- Tampilan tahun ----------
    private void isiTahun(LinearLayout isi) {
        Calendar hariIni = Calendar.getInstance();
        for (int th = tahun - 1; th <= tahun + 3; th++) {
            final int fTh = th;
            TextView judul = teks(String.valueOf(th), 30,
                    th == hariIni.get(Calendar.YEAR) ? MERAH : TEKS, true);
            judul.setGravity(Gravity.CENTER);
            judul.setPadding(0, dp(24), 0, dp(14));
            isi.addView(judul);

            GridLayout grid = new GridLayout(this);
            grid.setColumnCount(3);
            for (int bl = 0; bl < 12; bl++) {
                final int fBl = bl;
                LinearLayout kotak = new LinearLayout(this);
                kotak.setOrientation(LinearLayout.VERTICAL);
                kotak.setPadding(dp(6), dp(8), dp(6), dp(8));
                boolean bulanIni = th == hariIni.get(Calendar.YEAR)
                        && bl == hariIni.get(Calendar.MONTH);
                kotak.addView(teks(bulanSingkat[bl], 17,
                        bulanIni ? MERAH : TEKS, true));

                Calendar c = Calendar.getInstance();
                c.set(th, bl, 1);
                int mulai = c.get(Calendar.DAY_OF_WEEK) - 1;
                int jumlah = c.getActualMaximum(Calendar.DAY_OF_MONTH);
                GridLayout kecil = new GridLayout(this);
                kecil.setColumnCount(7);
                for (int i = 0; i < mulai + jumlah; i++) {
                    int tgl = i - mulai + 1;
                    boolean iniHariIni = bulanIni
                            && tgl == hariIni.get(Calendar.DAY_OF_MONTH);
                    TextView a = teks(tgl < 1 ? "" : String.valueOf(tgl), 10,
                            iniHariIni ? Color.WHITE : TEKS, iniHariIni);
                    a.setGravity(Gravity.CENTER);
                    if (iniHariIni) a.setBackground(kapsul(MERAH));
                    GridLayout.LayoutParams p = new GridLayout.LayoutParams(
                            GridLayout.spec(i / 7, 1f),
                            GridLayout.spec(i % 7, 1f));
                    p.width = 0;
                    kecil.addView(a, p);
                }
                kotak.addView(kecil);
                kotak.setOnClickListener(v -> {
                    tahun = fTh; bulan = fBl; dipilih = 1;
                    mode = MODE_BULAN;
                    tampil();
                });
                GridLayout.LayoutParams p = new GridLayout.LayoutParams(
                        GridLayout.spec(bl / 3, 1f),
                        GridLayout.spec(bl % 3, 1f));
                p.width = 0;
                grid.addView(kotak, p);
            }
            isi.addView(grid);
        }
    }

    // ---------- Tampilan hari per jam ----------
    private void isiHari(LinearLayout isi) {
        Calendar c = Calendar.getInstance();
        c.set(tahun, bulan, dipilih);
        int hariKe = c.get(Calendar.DAY_OF_WEEK) - 1;

        // Strip seminggu
        Calendar minggu = (Calendar) c.clone();
        minggu.add(Calendar.DAY_OF_MONTH, -hariKe);
        GridLayout strip = new GridLayout(this);
        strip.setColumnCount(7);
        for (int i = 0; i < 7; i++) {
            LinearLayout sel = new LinearLayout(this);
            sel.setOrientation(LinearLayout.VERTICAL);
            sel.setGravity(Gravity.CENTER_HORIZONTAL);
            TextView nama = teks(hariSingkat[i], 12, ABU, true);
            nama.setGravity(Gravity.CENTER);
            sel.addView(nama);
            int tgl = minggu.get(Calendar.DAY_OF_MONTH);
            boolean terpilih = minggu.get(Calendar.YEAR) == tahun
                    && minggu.get(Calendar.MONTH) == bulan && tgl == dipilih;
            TextView angka = teks(String.valueOf(tgl), 18,
                    terpilih ? Color.WHITE : TEKS, terpilih);
            angka.setGravity(Gravity.CENTER);
            if (terpilih) angka.setBackground(kapsul(MERAH));
            angka.setLayoutParams(new LinearLayout.LayoutParams(dp(40), dp(40)));
            sel.addView(angka);
            GridLayout.LayoutParams p = new GridLayout.LayoutParams(
                    GridLayout.spec(0, 1f), GridLayout.spec(i, 1f));
            p.width = 0;
            strip.addView(sel, p);
            minggu.add(Calendar.DAY_OF_MONTH, 1);
        }
        isi.addView(strip);

        TextView judul = teks(namaHari[hariKe] + " – " + dipilih + " "
                + bulanSingkat[bulan] + " " + tahun, 17, TEKS, true);
        judul.setGravity(Gravity.CENTER);
        judul.setPadding(0, dp(14), 0, dp(14));
        isi.addView(judul);

        String acara = prefs().getString(kunci(tahun, bulan, dipilih), "");
        if (!acara.isEmpty()) {
            TextView kartu = teks(acara, 16, TEKS, false);
            kartu.setBackground(kapsul(KAPSUL));
            kartu.setPadding(dp(16), dp(12), dp(16), dp(12));
            isi.addView(kartu);
        }

        Calendar sekarang = Calendar.getInstance();
        boolean hariIni = sekarang.get(Calendar.YEAR) == tahun
                && sekarang.get(Calendar.MONTH) == bulan
                && sekarang.get(Calendar.DAY_OF_MONTH) == dipilih;
        for (int jam = 0; jam < 24; jam++) {
            LinearLayout baris = new LinearLayout(this);
            baris.setGravity(Gravity.CENTER_VERTICAL);
            baris.setPadding(0, dp(14), 0, dp(14));
            String jamTeks = String.format("%02d.00", jam);
            boolean jamIni = hariIni && sekarang.get(Calendar.HOUR_OF_DAY) == jam;
            TextView label = teks(jamIni
                            ? String.format("%02d.%02d", jam,
                            sekarang.get(Calendar.MINUTE)) : jamTeks,
                    13, jamIni ? Color.WHITE : ABU, jamIni);
            if (jamIni) {
                label.setBackground(kapsul(MERAH));
                label.setPadding(dp(8), dp(2), dp(8), dp(2));
            }
            label.setLayoutParams(new LinearLayout.LayoutParams(dp(58),
                    LinearLayout.LayoutParams.WRAP_CONTENT));
            baris.addView(label);
            View garis = new View(this);
            garis.setBackgroundColor(jamIni ? MERAH : GARIS);
            baris.addView(garis, new LinearLayout.LayoutParams(0, dp(1), 1f));
            isi.addView(baris);
        }
    }

    private void tambahAcara() {
        EditText input = new EditText(this);
        input.setHint("Judul acara");
        input.setText(prefs().getString(kunci(tahun, bulan, dipilih), ""));
        new AlertDialog.Builder(this)
                .setTitle("Acara Baru")
                .setMessage(dipilih + " " + namaBulan[bulan] + " " + tahun)
                .setView(input)
                .setPositiveButton("Tambah", (d, w) -> {
                    String isi = input.getText().toString().trim();
                    if (isi.isEmpty()) {
                        prefs().edit().remove(kunci(tahun, bulan, dipilih)).apply();
                    } else {
                        prefs().edit().putString(
                                kunci(tahun, bulan, dipilih), isi).apply();
                    }
                    tampil();
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void cariAcara() {
        StringBuilder hasil = new StringBuilder();
        for (Map.Entry<String, ?> e : prefs().getAll().entrySet()) {
            hasil.append(e.getKey()).append("  ").append(e.getValue())
                    .append("\n\n");
        }
        new AlertDialog.Builder(this)
                .setTitle("Cari")
                .setMessage(hasil.length() == 0
                        ? "Belum ada acara" : hasil.toString().trim())
                .setPositiveButton("Tutup", null)
                .show();
    }
}
