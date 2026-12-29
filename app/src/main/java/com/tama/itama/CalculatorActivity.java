package com.tama.itama;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Locale;

public class CalculatorActivity extends Activity {

    private TextView layar;
    private String angkaSekarang = "0";
    private double angkaSimpan = 0;
    private String operator = "";
    private boolean mulaiBaru = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.BLACK);

        LinearLayout kolom = new LinearLayout(this);
        kolom.setOrientation(LinearLayout.VERTICAL);
        kolom.setPadding(dp(22), dp(54), dp(22), dp(36));

        TextView kembali = new TextView(this);
        kembali.setText("‹  Kembali");
        kembali.setTextColor(Color.parseColor("#FF9F0A"));
        kembali.setTextSize(17);
        kembali.setOnClickListener(v -> finish());
        kolom.addView(kembali);

        View ruang = new View(this);
        kolom.addView(ruang, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        layar = new TextView(this);
        layar.setText("0");
        layar.setTextColor(Color.WHITE);
        layar.setTextSize(76);
        layar.setGravity(Gravity.END);
        layar.setMaxLines(1);
        layar.setPadding(0, 0, dp(10), dp(18));
        kolom.addView(layar);

        kolom.addView(barisTombol(new String[]{"AC", "+/-", "%", "÷"}));
        kolom.addView(barisTombol(new String[]{"7", "8", "9", "×"}));
        kolom.addView(barisTombol(new String[]{"4", "5", "6", "-"}));
        kolom.addView(barisTombol(new String[]{"1", "2", "3", "+"}));
        kolom.addView(barisTerakhir());

        root.addView(kolom, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        setContentView(root);
    }

    private LinearLayout barisTombol(String[] tombol) {
        LinearLayout baris = new LinearLayout(this);
        baris.setOrientation(LinearLayout.HORIZONTAL);
        baris.setGravity(Gravity.CENTER);
        for (String t : tombol) {
            baris.addView(tombolBulat(t, false));
        }
        return baris;
    }

    private LinearLayout barisTerakhir() {
        LinearLayout baris = new LinearLayout(this);
        baris.setOrientation(LinearLayout.HORIZONTAL);
        baris.setGravity(Gravity.CENTER);
        baris.addView(tombolBulat("0", true));
        baris.addView(tombolBulat(",", false));
        baris.addView(tombolBulat("=", false));
        return baris;
    }

    private TextView tombolBulat(String isi, boolean lebar) {
        TextView t = new TextView(this);
        t.setText(isi);
        t.setTextSize(30);
        t.setGravity(Gravity.CENTER);
        t.setTypeface(Typeface.DEFAULT_BOLD);

        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(40));
        if (isi.equals("AC") || isi.equals("+/-") || isi.equals("%")) {
            bg.setColor(Color.parseColor("#A5A5A5"));
            t.setTextColor(Color.BLACK);
        } else if (isi.equals("÷") || isi.equals("×") || isi.equals("-")
                || isi.equals("+") || isi.equals("=")) {
            bg.setColor(Color.parseColor("#FF9F0A"));
            t.setTextColor(Color.WHITE);
        } else {
            bg.setColor(Color.parseColor("#333333"));
            t.setTextColor(Color.WHITE);
        }
        t.setBackground(bg);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                lebar ? dp(156) : dp(74), dp(74));
        lp.setMargins(dp(6), dp(6), dp(6), dp(6));
        t.setLayoutParams(lp);

        t.setOnClickListener(v -> {
            v.animate().scaleX(0.9f).scaleY(0.9f).setDuration(70)
                    .withEndAction(() -> v.animate()
                            .scaleX(1f).scaleY(1f).setDuration(110).start())
                    .start();
            pencet(isi);
        });

        return t;
    }

    private void pencet(String tombol) {
        switch (tombol) {
            case "AC":
                angkaSekarang = "0";
                angkaSimpan = 0;
                operator = "";
                mulaiBaru = true;
                break;
            case "+/-":
                if (angkaSekarang.startsWith("-")) {
                    angkaSekarang = angkaSekarang.substring(1);
                } else if (!angkaSekarang.equals("0")) {
                    angkaSekarang = "-" + angkaSekarang;
                }
                break;
            case "%":
                angkaSekarang = format(ambilAngka() / 100);
                break;
            case ",":
                if (mulaiBaru) {
                    angkaSekarang = "0,";
                    mulaiBaru = false;
                } else if (!angkaSekarang.contains(",")) {
                    angkaSekarang += ",";
                }
                break;
            case "÷":
            case "×":
            case "-":
            case "+":
                hitung();
                angkaSimpan = ambilAngka();
                operator = tombol;
                mulaiBaru = true;
                break;
            case "=":
                hitung();
                operator = "";
                mulaiBaru = true;
                break;
            default:
                if (mulaiBaru || angkaSekarang.equals("0")) {
                    angkaSekarang = tombol;
                    mulaiBaru = false;
                } else if (angkaSekarang.length() < 12) {
                    angkaSekarang += tombol;
                }
                break;
        }
        layar.setText(angkaSekarang);
    }

    private void hitung() {
        if (operator.isEmpty()) return;
        double sekarang = ambilAngka();
        double hasil;
        switch (operator) {
            case "+": hasil = angkaSimpan + sekarang; break;
            case "-": hasil = angkaSimpan - sekarang; break;
            case "×": hasil = angkaSimpan * sekarang; break;
            case "÷":
                hasil = sekarang == 0 ? 0 : angkaSimpan / sekarang;
                break;
            default: hasil = sekarang; break;
        }
        angkaSekarang = format(hasil);
    }

    private double ambilAngka() {
        try {
            return Double.parseDouble(angkaSekarang.replace(",", "."));
        } catch (Exception e) {
            return 0;
        }
    }

    private String format(double nilai) {
        if (nilai == Math.floor(nilai) && Math.abs(nilai) < 1e12) {
            return String.valueOf((long) nilai);
        }
        String hasil = String.format(Locale.US, "%.8f", nilai);
        hasil = hasil.replaceAll("0+$", "").replaceAll("\\.$", "");
        return hasil.replace(".", ",");
    }

    private int dp(int nilai) {
        return Math.round(nilai * getResources().getDisplayMetrics().density);
    }
}
