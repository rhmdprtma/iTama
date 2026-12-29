package com.tama.itama;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

public class PhoneActivity extends Activity {

    private TextView nomorView;
    private String nomor = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        tampil();
    }

    private void tampil() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.WHITE);
        root.setPadding(dp(32), dp(64), dp(32), dp(32));
        root.setGravity(Gravity.CENTER_HORIZONTAL);

        nomorView = new TextView(this);
        nomorView.setText(nomor.isEmpty() ? " " : nomor);
        nomorView.setTextSize(36);
        nomorView.setTextColor(Color.BLACK);
        nomorView.setGravity(Gravity.CENTER);
        root.addView(nomorView);

        TextView tambahKontak = new TextView(this);
        tambahKontak.setText(nomor.isEmpty() ? " " : "Tambah ke Kontak");
        tambahKontak.setTextSize(15);
        tambahKontak.setTextColor(Color.parseColor("#007AFF"));
        tambahKontak.setGravity(Gravity.CENTER);
        tambahKontak.setPadding(0, dp(6), 0, dp(24));
        root.addView(tambahKontak);

        String[][] tombol = {
                {"1", ""}, {"2", "ABC"}, {"3", "DEF"},
                {"4", "GHI"}, {"5", "JKL"}, {"6", "MNO"},
                {"7", "PQRS"}, {"8", "TUV"}, {"9", "WXYZ"},
                {"*", ""}, {"0", "+"}, {"#", ""}
        };
        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(3);
        for (String[] t : tombol) {
            LinearLayout sel = new LinearLayout(this);
            sel.setOrientation(LinearLayout.VERTICAL);
            sel.setGravity(Gravity.CENTER);
            GradientDrawable bg = new GradientDrawable();
            bg.setShape(GradientDrawable.OVAL);
            bg.setColor(Color.parseColor("#E5E5EA"));
            sel.setBackground(bg);

            TextView angka = new TextView(this);
            angka.setText(t[0]);
            angka.setTextSize(30);
            angka.setTextColor(Color.BLACK);
            angka.setGravity(Gravity.CENTER);
            sel.addView(angka);

            if (!t[1].isEmpty()) {
                TextView huruf = new TextView(this);
                huruf.setText(t[1]);
                huruf.setTextSize(10);
                huruf.setTextColor(Color.parseColor("#3A3A3C"));
                huruf.setGravity(Gravity.CENTER);
                sel.addView(huruf);
            }

            final String nilai = t[0];
            sel.setOnClickListener(v -> {
                if (nomor.length() < 20) nomor += nilai;
                tampil();
            });
            GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
            lp.width = dp(76);
            lp.height = dp(76);
            lp.setMargins(dp(12), dp(7), dp(12), dp(7));
            sel.setLayoutParams(lp);
            grid.addView(sel);
        }
        root.addView(grid);

        LinearLayout bawah = new LinearLayout(this);
        bawah.setGravity(Gravity.CENTER);
        bawah.setPadding(0, dp(14), 0, 0);

        TextView kosong = new TextView(this);
        bawah.addView(kosong, new LinearLayout.LayoutParams(dp(100),
                LinearLayout.LayoutParams.WRAP_CONTENT));

        TextView panggil = new TextView(this);
        panggil.setText("📞");
        panggil.setTextSize(30);
        panggil.setGravity(Gravity.CENTER);
        GradientDrawable hijau = new GradientDrawable();
        hijau.setShape(GradientDrawable.OVAL);
        hijau.setColor(Color.parseColor("#34C759"));
        panggil.setBackground(hijau);
        panggil.setOnClickListener(v -> {
            if (!nomor.isEmpty()) {
                startActivity(new Intent(Intent.ACTION_DIAL,
                        Uri.parse("tel:" + Uri.encode(nomor))));
            }
        });
        bawah.addView(panggil, new LinearLayout.LayoutParams(dp(76), dp(76)));

        TextView hapus = new TextView(this);
        hapus.setText(nomor.isEmpty() ? "" : "⌫");
        hapus.setTextSize(28);
        hapus.setTextColor(Color.BLACK);
        hapus.setGravity(Gravity.CENTER);
        hapus.setOnClickListener(v -> {
            if (!nomor.isEmpty()) {
                nomor = nomor.substring(0, nomor.length() - 1);
                tampil();
            }
        });
        bawah.addView(hapus, new LinearLayout.LayoutParams(dp(100),
                LinearLayout.LayoutParams.WRAP_CONTENT));

        root.addView(bawah);
        setContentView(root);
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }
}
