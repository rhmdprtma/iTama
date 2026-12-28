package com.tama.itama;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.LinearLayout;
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

    private String kunci(int tgl) {
        return tahun + "-" + (bulan + 1) + "-" + tgl;
    }

    private void tampil() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.WHITE);
        root.setPadding(dp(20), dp(48), dp(20), dp(20));

        LinearLayout atas = new LinearLayout(this);
        atas.setGravity(Gravity.CENTER_VERTICAL);

        TextView kiri = teks("‹", 30, Color.parseColor("#FF3B30"), false);
        kiri.setPadding(dp(4), 0, dp(16), 0);
        kiri.setOnClickListener(v -> {
            bulan--;
            if (bulan < 0) { bulan = 11; tahun--; }
            dipilih = 1;
            tampil();
        });
        atas.addView(kiri);

        TextView judul = teks(namaBulan[bulan] + " " + tahun, 28,
                Color.BLACK, true);
        atas.addView(judul, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1));

        TextView kanan = teks("›", 30, Color.parseColor("#FF3B30"), false);
        kanan.setPadding(dp(16), 0, dp(4), 0);
        kanan.setOnClickListener(v -> {
            bulan++;
            if (bulan > 11) { bulan = 0; tahun++; }
            dipilih = 1;
            tampil();
        });
        atas.addView(kanan);
        root.addView(atas);

        String[] hari = {"Min", "Sen", "Sel", "Rab", "Kam", "Jum", "Sab"};
        GridLayout gridHari = new GridLayout(this);
        gridHari.setColumnCount(7);
        for (String h : hari) {
            TextView t = teks(h, 13, Color.parseColor("#8E8E93"), true);
            t.setGravity(Gravity.CENTER);
            gridHari.addView(t, new GridLayout.LayoutParams(
                    GridLayout.spec(GridLayout.UNDEFINED, 1f),
                    GridLayout.spec(GridLayout.UNDEFINED, 1f)));
        }
        gridHari.setPadding(0, dp(16), 0, dp(8));
        root.addView(gridHari);

        Calendar c = Calendar.getInstance();
        c.set(tahun, bulan, 1);
        int mulai = c.get(Calendar.DAY_OF_WEEK) - 1;
        int jumlahHari = c.getActualMaximum(Calendar.DAY_OF_MONTH);

        Calendar sekarang = Calendar.getInstance();
        boolean bulanIni = sekarang.get(Calendar.YEAR) == tahun
                && sekarang.get(Calendar.MONTH) == bulan;
        int hariIni = sekarang.get(Calendar.DAY_OF_MONTH);

        SharedPreferences prefs = getSharedPreferences("kalender", MODE_PRIVATE);

        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(7);
        for (int i = 0; i < mulai; i++) {
            grid.addView(teks("", 17, Color.BLACK, false),
                    new GridLayout.LayoutParams(
                            GridLayout.spec(GridLayout.UNDEFINED, 1f),
                            GridLayout.spec(GridLayout.UNDEFINED, 1f)));
        }
        for (int tgl = 1; tgl <= jumlahHari; tgl++) {
            final int t = tgl;
            boolean adaAcara = prefs.contains(kunci(tgl));
            TextView sel = teks(String.valueOf(tgl) + (adaAcara ? "\n•" : ""),
                    17, Color.BLACK, false);
            sel.setGravity(Gravity.CENTER);
            sel.setPadding(0, dp(8), 0, dp(8));

            if (bulanIni && tgl == hariIni) {
                GradientDrawable bg = new GradientDrawable();
                bg.setShape(GradientDrawable.OVAL);
                bg.setColor(Color.parseColor("#FF3B30"));
                sel.setBackground(bg);
                sel.setTextColor(Color.WHITE);
                sel.setTypeface(Typeface.DEFAULT_BOLD);
            } else if (tgl == dipilih) {
                GradientDrawable bg = new GradientDrawable();
                bg.setShape(GradientDrawable.OVAL);
                bg.setColor(Color.parseColor("#E5E5EA"));
                sel.setBackground(bg);
            }

            sel.setOnClickListener(v -> {
                dipilih = t;
                tampil();
            });
            grid.addView(sel, new GridLayout.LayoutParams(
                    GridLayout.spec(GridLayout.UNDEFINED, 1f),
                    GridLayout.spec(GridLayout.UNDEFINED, 1f)));
        }
        root.addView(grid);

        TextView label = teks("Acara tanggal " + dipilih + " "
                + namaBulan[bulan], 17, Color.BLACK, true);
        label.setPadding(0, dp(24), 0, dp(8));
        root.addView(label);

        EditText input = new EditText(this);
        input.setHint("Belum ada acara, tulis di sini");
        input.setTextSize(16);
        input.setTextColor(Color.BLACK);
        input.setText(prefs.getString(kunci(dipilih), ""));
        root.addView(input);

        TextView simpan = teks("Simpan Acara", 17,
                Color.parseColor("#FF3B30"), true);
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

        setContentView(root);
    }
}
