package com.tama.itama;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Calendar;

public class CalendarActivity extends Activity {

    private int tahun;
    private int bulan;
    private int dipilih = -1;

    private final String[] namaBulan = {
            "Januari", "Februari", "Maret", "April", "Mei", "Juni",
            "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    };

    private final int MERAH = Color.parseColor("#FF3B30");
    private final int ABU = Color.parseColor("#8E8E93");
    private final int ABU_MUDA = Color.parseColor("#F2F2F7");
    private final int GARIS = Color.parseColor("#E5E5EA");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Calendar c = Calendar.getInstance();
        tahun = c.get(Calendar.YEAR);
        bulan = c.get(Calendar.MONTH);
        dipilih = c.get(Calendar.DAY_OF_MONTH);
        tampil();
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

    private GradientDrawable bulat(int warna, int radius) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(warna);
        bg.setCornerRadius(dp(radius));
        return bg;
    }

    private String kunci(int tgl) {
        return tahun + "-" + (bulan + 1) + "-" + tgl;
    }

    private void geserBulan(int arah) {
        bulan += arah;
        if (bulan < 0) { bulan = 11; tahun--; }
        if (bulan > 11) { bulan = 0; tahun++; }
        dipilih = 1;
        tampil();
    }

    private void tampil() {
        SharedPreferences prefs = getSharedPreferences("kalender", MODE_PRIVATE);
        Calendar sekarang = Calendar.getInstance();
        boolean bulanIni = sekarang.get(Calendar.YEAR) == tahun
                && sekarang.get(Calendar.MONTH) == bulan;
        int hariIni = sekarang.get(Calendar.DAY_OF_MONTH);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.WHITE);
        scroll.setFillViewport(true);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(52), dp(20), dp(32));
        scroll.addView(root);

        // Baris atas: tombol Hari Ini di kiri, panah bulan di kanan
        LinearLayout atas = new LinearLayout(this);
        atas.setGravity(Gravity.CENTER_VERTICAL);

        TextView hariIniBtn = teks("Hari Ini", 17, MERAH, false);
        hariIniBtn.setOnClickListener(v -> {
            tahun = sekarang.get(Calendar.YEAR);
            bulan = sekarang.get(Calendar.MONTH);
            dipilih = hariIni;
            tampil();
        });
        atas.addView(hariIniBtn, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1));

        TextView kiri = teks("‹", 32, MERAH, false);
        kiri.setPadding(dp(12), 0, dp(12), 0);
        kiri.setOnClickListener(v -> geserBulan(-1));
        atas.addView(kiri);

        TextView kanan = teks("›", 32, MERAH, false);
        kanan.setPadding(dp(12), 0, dp(4), 0);
        kanan.setOnClickListener(v -> geserBulan(1));
        atas.addView(kanan);
        root.addView(atas);

        // Judul ala iOS: bulan merah tebal, tahun hitam tipis
        LinearLayout judulBaris = new LinearLayout(this);
        judulBaris.setGravity(Gravity.BOTTOM);
        judulBaris.setPadding(0, dp(6), 0, dp(14));
        judulBaris.addView(teks(namaBulan[bulan], 34, MERAH, true));
        TextView tahunTeks = teks("  " + tahun, 34, Color.BLACK, false);
        judulBaris.addView(tahunTeks);
        root.addView(judulBaris);

        // Nama hari
        String[] hari = {"Min", "Sen", "Sel", "Rab", "Kam", "Jum", "Sab"};
        GridLayout gridHari = new GridLayout(this);
        gridHari.setColumnCount(7);
        for (int i = 0; i < hari.length; i++) {
            TextView t = teks(hari[i], 12, i == 0 ? MERAH : ABU, true);
            t.setGravity(Gravity.CENTER);
            GridLayout.LayoutParams p = new GridLayout.LayoutParams(
                    GridLayout.spec(0, 1f), GridLayout.spec(i, 1f));
            p.width = 0;
            gridHari.addView(t, p);
        }
        root.addView(gridHari);

        // Garis tipis
        LinearLayout garis = new LinearLayout(this);
        garis.setBackgroundColor(GARIS);
        LinearLayout.LayoutParams garisP = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(1));
        garisP.topMargin = dp(8);
        garisP.bottomMargin = dp(6);
        root.addView(garis, garisP);

        // Tanggal
        Calendar c = Calendar.getInstance();
        c.set(tahun, bulan, 1);
        int mulai = c.get(Calendar.DAY_OF_WEEK) - 1;
        int jumlahHari = c.getActualMaximum(Calendar.DAY_OF_MONTH);

        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(7);
        int totalSel = mulai + jumlahHari;
        int baris = (totalSel + 6) / 7;

        for (int i = 0; i < baris * 7; i++) {
            FrameLayout sel = new FrameLayout(this);
            GridLayout.LayoutParams p = new GridLayout.LayoutParams(
                    GridLayout.spec(i / 7, 1f), GridLayout.spec(i % 7, 1f));
            p.width = 0;
            p.height = dp(52);
            grid.addView(sel, p);

            int tgl = i - mulai + 1;
            if (tgl < 1 || tgl > jumlahHari) continue;
            final int t = tgl;
            boolean iniHariIni = bulanIni && tgl == hariIni;
            boolean iniDipilih = tgl == dipilih;

            // Lingkaran di tengah sel, ukurannya tetap, tidak melar
            TextView angka = teks(String.valueOf(tgl), 18,
                    iniHariIni ? Color.WHITE : Color.BLACK, iniHariIni);
            angka.setGravity(Gravity.CENTER);
            if (iniHariIni) {
                angka.setBackground(bulat(MERAH, 20));
            } else if (iniDipilih) {
                angka.setBackground(bulat(GARIS, 20));
            }
            FrameLayout.LayoutParams angkaP = new FrameLayout.LayoutParams(dp(40), dp(40));
            angkaP.gravity = Gravity.CENTER_HORIZONTAL | Gravity.TOP;
            sel.addView(angka, angkaP);

            // Titik acara di bawah angka
            if (prefs.contains(kunci(tgl))) {
                TextView titik = teks("•", 14, ABU, true);
                titik.setGravity(Gravity.CENTER);
                FrameLayout.LayoutParams titikP = new FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT, dp(14));
                titikP.gravity = Gravity.BOTTOM;
                sel.addView(titik, titikP);
            }

            sel.setOnClickListener(v -> {
                dipilih = t;
                tampil();
            });
        }
        root.addView(grid);

        // Bagian acara
        String namaHariPenuh = namaHari(dipilih);
        TextView label = teks(namaHariPenuh + ", " + dipilih + " " + namaBulan[bulan],
                20, Color.BLACK, true);
        label.setPadding(0, dp(24), 0, dp(10));
        root.addView(label);

        LinearLayout kartu = new LinearLayout(this);
        kartu.setOrientation(LinearLayout.VERTICAL);
        kartu.setBackground(bulat(ABU_MUDA, 14));
        kartu.setPadding(dp(16), dp(6), dp(16), dp(6));

        EditText input = new EditText(this);
        input.setHint("Belum ada acara, tulis di sini");
        input.setHintTextColor(ABU);
        input.setTextSize(16);
        input.setTextColor(Color.BLACK);
        input.setBackgroundColor(Color.TRANSPARENT);
        input.setText(prefs.getString(kunci(dipilih), ""));
        input.setSelection(input.getText().length());
        kartu.addView(input);
        root.addView(kartu);

        TextView simpan = teks("Simpan Acara", 17, MERAH, true);
        simpan.setGravity(Gravity.END);
        simpan.setPadding(dp(16), dp(14), dp(4), dp(12));
        simpan.setOnClickListener(v -> {
            String isi = input.getText().toString().trim();
            if (isi.isEmpty()) {
                prefs.edit().remove(kunci(dipilih)).apply();
            } else {
                prefs.edit().putString(kunci(dipilih), isi).apply();
            }
            Toast.makeText(this, "Acara disimpan", Toast.LENGTH_SHORT).show();
            tampil();
        });
        root.addView(simpan);

        setContentView(scroll);
    }

    private String namaHari(int tgl) {
        String[] nama = {"Minggu", "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu"};
        Calendar c = Calendar.getInstance();
        c.set(tahun, bulan, tgl);
        return nama[c.get(Calendar.DAY_OF_WEEK) - 1];
    }
}
