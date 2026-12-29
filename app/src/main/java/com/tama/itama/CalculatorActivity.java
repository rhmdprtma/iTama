package com.tama.itama;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class CalculatorActivity extends Activity {

    private TextView layar;
    private TextView tombolHapus;
    private final Map<String, TextView> tombolOperator = new HashMap<>();
    private final ArrayList<String> rumus = new ArrayList<>();
    private String angkaSekarang = "0";
    private String operator = "";
    private boolean mulaiBaru = true;
    private float awalGeser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout kolom = new LinearLayout(this);
        kolom.setOrientation(LinearLayout.VERTICAL);
        kolom.setBackgroundColor(Color.BLACK);
        kolom.setPadding(dp(16), dp(40), dp(16), dp(32));

        TextView kembali = new TextView(this);
        kembali.setText("‹  Kembali");
        kembali.setTextColor(Color.parseColor("#FF9F0A"));
        kembali.setTextSize(17);
        kembali.setPadding(dp(6), dp(8), dp(6), dp(8));
        kembali.setOnClickListener(v -> finish());
        kolom.addView(kembali);

        kolom.addView(new View(this), new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        layar = new TextView(this);
        layar.setText("0");
        layar.setTextColor(Color.WHITE);
        layar.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
        layar.setGravity(Gravity.END | Gravity.BOTTOM);
        layar.setMaxLines(1);
        layar.setPadding(dp(10), 0, dp(10), dp(10));
        layar.setAutoSizeTextTypeUniformWithConfiguration(
                30, 88, 2, TypedValue.COMPLEX_UNIT_SP);
        // Geser angka ke samping untuk menghapus satu digit
        layar.setOnTouchListener((v, e) -> {
            if (e.getAction() == MotionEvent.ACTION_DOWN) awalGeser = e.getX();
            if (e.getAction() == MotionEvent.ACTION_UP
                    && Math.abs(e.getX() - awalGeser) > dp(40)) hapusSatu();
            return true;
        });
        kolom.addView(layar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(120)));

        String[][] susunan = {
                {"AC", "+/-", "%", "÷"},
                {"7", "8", "9", "×"},
                {"4", "5", "6", "-"},
                {"1", "2", "3", "+"},
                {"0", ",", "="}
        };
        for (String[] isiBaris : susunan) {
            LinearLayout baris = new LinearLayout(this);
            baris.setGravity(Gravity.CENTER);
            for (String isi : isiBaris) baris.addView(tombol(isi));
            kolom.addView(baris);
        }

        setContentView(kolom);
    }

    private TextView tombol(String isi) {
        // Ukuran mengikuti lebar layar supaya tidak terpotong
        int ukuran = (getResources().getDisplayMetrics().widthPixels - dp(32)) / 4 - dp(12);

        TextView t = new TextView(this);
        t.setText(isi);
        t.setTextSize(30);
        t.setGravity(Gravity.CENTER);
        warnai(t, isi, false);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                isi.equals("0") ? ukuran * 2 + dp(12) : ukuran, ukuran);
        lp.setMargins(dp(6), dp(6), dp(6), dp(6));
        t.setLayoutParams(lp);

        if (isi.equals("AC")) tombolHapus = t;
        if ("÷×-+".contains(isi)) tombolOperator.put(isi, t);

        t.setOnClickListener(v -> {
            v.setAlpha(0.6f);
            v.animate().alpha(1f).setDuration(220).start();
            pencet(isi);
        });
        return t;
    }

    private void warnai(TextView t, String isi, boolean terpilih) {
        String latar = "#333333";
        int tulisan = Color.WHITE;
        if (isi.equals("AC") || isi.equals("+/-") || isi.equals("%")) {
            latar = "#A5A5A5";
            tulisan = Color.BLACK;
        } else if ("÷×-+=".contains(isi)) {
            latar = terpilih ? "#FFFFFF" : "#FF9F0A";
            if (terpilih) tulisan = Color.parseColor("#FF9F0A");
        }
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(100));
        bg.setColor(Color.parseColor(latar));
        t.setBackground(bg);
        t.setTextColor(tulisan);
    }

    private void pencet(String tombol) {
        switch (tombol) {
            case "AC":
                // "C" hanya menghapus angka, "AC" menghapus semuanya
                if (!tombolHapus.getText().equals("C")) {
                    rumus.clear();
                    operator = "";
                }
                angkaSekarang = "0";
                mulaiBaru = true;
                break;
            case "+/-":
                if (angkaSekarang.startsWith("-")) {
                    angkaSekarang = angkaSekarang.substring(1);
                } else if (!angkaSekarang.equals("0") && !angkaSekarang.equals("Error")) {
                    angkaSekarang = "-" + angkaSekarang;
                }
                break;
            case "%":
                angkaSekarang = format(angkaDari(angkaSekarang) / 100);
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
                if (mulaiBaru && !operator.isEmpty()) {
                    rumus.remove(rumus.size() - 1); // ganti operator
                } else {
                    rumus.add(angkaSekarang);
                }
                rumus.add(tombol);
                operator = tombol;
                mulaiBaru = true;
                break;
            case "=":
                if (!rumus.isEmpty()) {
                    rumus.add(angkaSekarang);
                    hitung();
                    rumus.clear();
                }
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
        segarkan(tombol);
    }

    private void segarkan(String terakhir) {
        layar.setText(angkaSekarang);
        tombolHapus.setText(angkaSekarang.equals("0") || terakhir.equals("AC") ? "AC" : "C");
        for (Map.Entry<String, TextView> e : tombolOperator.entrySet()) {
            warnai(e.getValue(), e.getKey(), mulaiBaru && e.getKey().equals(operator));
        }
    }

    private void hapusSatu() {
        if (mulaiBaru) return;
        angkaSekarang = angkaSekarang.substring(0, angkaSekarang.length() - 1);
        if (angkaSekarang.isEmpty() || angkaSekarang.equals("-")) {
            angkaSekarang = "0";
        }
        segarkan("");
    }

    // Kali dan bagi dihitung lebih dulu, seperti di iPhone
    private void hitung() {
        double total = 0;
        double suku = angkaDari(rumus.get(0));
        String tanda = "+";
        for (int i = 1; i + 1 < rumus.size(); i += 2) {
            String op = rumus.get(i);
            double n = angkaDari(rumus.get(i + 1));
            if (op.equals("×")) {
                suku *= n;
            } else if (op.equals("÷")) {
                if (n == 0) {
                    angkaSekarang = "Error";
                    return;
                }
                suku /= n;
            } else {
                total += tanda.equals("+") ? suku : -suku;
                tanda = op;
                suku = n;
            }
        }
        total += tanda.equals("+") ? suku : -suku;
        angkaSekarang = format(total);
    }

    private double angkaDari(String s) {
        try {
            return Double.parseDouble(s.replace(",", "."));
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
