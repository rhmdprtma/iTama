package com.tama.itama;

import android.app.Activity;
import android.app.AlertDialog;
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
    private TextView tombolHapusAngka;
    private LinearLayout panelIlmiah;
    private final Map<String, TextView> tombolOperator = new HashMap<>();
    private final ArrayList<String> rumus = new ArrayList<>();
    private final ArrayList<String> riwayat = new ArrayList<>();
    private String angkaSekarang = "0";
    private String operator = "";
    private String operatorTerakhir = "";
    private String angkaTerakhir = "";
    private boolean mulaiBaru = true;
    private float awalGeser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout kolom = new LinearLayout(this);
        kolom.setOrientation(LinearLayout.VERTICAL);
        kolom.setBackgroundColor(Color.BLACK);
        kolom.setPadding(dp(16), dp(40), dp(16), dp(32));

        LinearLayout atas = new LinearLayout(this);
        atas.setGravity(Gravity.CENTER_VERTICAL);
        TextView riwayatTombol = ikonAtas("◷");
        riwayatTombol.setOnClickListener(v -> tampilRiwayat());
        atas.addView(riwayatTombol);
        atas.addView(new View(this), new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView modeTombol = ikonAtas("▦");
        modeTombol.setTextColor(Color.parseColor("#FF9F0A"));
        modeTombol.setOnClickListener(v -> {
            boolean tampil = panelIlmiah.getVisibility() != View.VISIBLE;
            panelIlmiah.setVisibility(tampil ? View.VISIBLE : View.GONE);
        });
        atas.addView(modeTombol);
        kolom.addView(atas);

        kolom.addView(new View(this), new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        layar = new TextView(this);
        layar.setTextColor(Color.WHITE);
        layar.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
        layar.setGravity(Gravity.END | Gravity.BOTTOM);
        layar.setMaxLines(1);
        layar.setPadding(dp(10), 0, dp(10), dp(10));
        layar.setAutoSizeTextTypeUniformWithConfiguration(
                24, 88, 2, TypedValue.COMPLEX_UNIT_SP);
        layar.setOnTouchListener((v, e) -> {
            if (e.getAction() == MotionEvent.ACTION_DOWN) awalGeser = e.getX();
            if (e.getAction() == MotionEvent.ACTION_UP
                    && Math.abs(e.getX() - awalGeser) > dp(40)) hapusSatu();
            return true;
        });
        // Tahan angka untuk menyalin, seperti di iPhone
        layar.setOnLongClickListener(v -> {
            android.content.ClipboardManager papan =
                    (android.content.ClipboardManager)
                            getSystemService(CLIPBOARD_SERVICE);
            papan.setPrimaryClip(android.content.ClipData.newPlainText(
                    "hasil", angkaSekarang));
            android.widget.Toast.makeText(this, "Disalin",
                    android.widget.Toast.LENGTH_SHORT).show();
            return true;
        });
        kolom.addView(layar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(110)));

        // Panel ilmiah, muncul kalau ikon kanan atas dipencet
        panelIlmiah = new LinearLayout(this);
        panelIlmiah.setOrientation(LinearLayout.VERTICAL);
        panelIlmiah.setVisibility(View.GONE);
        String[][] ilmiah = {
                {"sin", "cos", "tan", "π"},
                {"ln", "log", "√", "e"},
                {"x²", "x³", "1/x", "x!"}
        };
        for (String[] isiBaris : ilmiah) {
            LinearLayout baris = new LinearLayout(this);
            baris.setGravity(Gravity.CENTER);
            for (String isi : isiBaris) baris.addView(tombol(isi, true));
            panelIlmiah.addView(baris);
        }
        kolom.addView(panelIlmiah);

        String[][] susunan = {
                {"⌫", "AC", "%", "÷"},
                {"7", "8", "9", "×"},
                {"4", "5", "6", "-"},
                {"1", "2", "3", "+"},
                {"+/-", "0", ",", "="}
        };
        for (String[] isiBaris : susunan) {
            LinearLayout baris = new LinearLayout(this);
            baris.setGravity(Gravity.CENTER);
            for (String isi : isiBaris) baris.addView(tombol(isi, false));
            kolom.addView(baris);
        }

        setContentView(kolom);
        segarkan();
    }

    private TextView ikonAtas(String isi) {
        TextView t = new TextView(this);
        t.setText(isi);
        t.setTextSize(24);
        t.setTextColor(Color.WHITE);
        t.setGravity(Gravity.CENTER);
        t.setLayoutParams(new LinearLayout.LayoutParams(dp(48), dp(48)));
        return t;
    }

    private void tampilRiwayat() {
        new AlertDialog.Builder(this)
                .setTitle("Riwayat")
                .setMessage(riwayat.isEmpty() ? "Belum ada riwayat"
                        : String.join("\n\n", riwayat))
                .setPositiveButton("Tutup", null)
                .show();
    }

    private TextView tombol(String isi, boolean kecil) {
        int ukuran = (getResources().getDisplayMetrics().widthPixels
                - dp(32)) / 4 - dp(12);
        TextView t = new TextView(this);
        t.setText(isi);
        t.setTextSize(kecil ? 18 : (isi.length() > 1 ? 24 : 30));
        t.setGravity(Gravity.CENTER);
        warnai(t, isi, false);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ukuran, kecil ? dp(52) : ukuran);
        lp.setMargins(dp(6), dp(6), dp(6), dp(6));
        t.setLayoutParams(lp);
        if (isi.equals("⌫")) tombolHapusAngka = t;
        if ("÷×-+".contains(isi)) tombolOperator.put(isi, t);
        t.setOnClickListener(v -> {
            v.setAlpha(0.6f);
            v.animate().alpha(1f).setDuration(220).start();
            pencet(isi);
        });
        return t;
    }

    private void warnai(TextView t, String isi, boolean terpilih) {
        String latar = "#2C2C2E";
        int tulisan = Color.WHITE;
        if ("÷×-+=".contains(isi)) {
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
            case "⌫":
                hapusSatu();
                return;
            case "AC":
                rumus.clear();
                operator = "";
                operatorTerakhir = "";
                angkaSekarang = "0";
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
                // 200 + 10% = 220, seperti di iPhone
                if ((operator.equals("+") || operator.equals("-"))
                        && rumus.size() >= 2) {
                    double dasar = angkaDari(rumus.get(0));
                    angkaSekarang = format(dasar
                            * angkaDari(angkaSekarang) / 100);
                } else {
                    angkaSekarang = format(angkaDari(angkaSekarang) / 100);
                }
                mulaiBaru = false;
                break;
            case ",":
                if (mulaiBaru) {
                    angkaSekarang = "0,";
                    mulaiBaru = false;
                } else if (!angkaSekarang.contains(",")) {
                    angkaSekarang += ",";
                }
                break;
            case "÷": case "×": case "-": case "+":
                if (mulaiBaru && !operator.isEmpty()) {
                    rumus.remove(rumus.size() - 1);
                } else {
                    rumus.add(angkaSekarang);
                }
                rumus.add(tombol);
                operator = tombol;
                mulaiBaru = true;
                break;
            case "=":
                if (!rumus.isEmpty()) {
                    operatorTerakhir = rumus.get(rumus.size() - 1);
                    angkaTerakhir = angkaSekarang;
                    rumus.add(angkaSekarang);
                    String soal = String.join(" ", rumus);
                    hitung();
                    riwayat.add(0, soal + " = " + angkaSekarang);
                    rumus.clear();
                } else if (!operatorTerakhir.isEmpty()) {
                    // Pencet = lagi mengulang hitungan terakhir
                    rumus.add(angkaSekarang);
                    rumus.add(operatorTerakhir);
                    rumus.add(angkaTerakhir);
                    hitung();
                    rumus.clear();
                }
                operator = "";
                mulaiBaru = true;
                break;
            case "π":
                angkaSekarang = format(Math.PI);
                mulaiBaru = false;
                break;
            case "e":
                angkaSekarang = format(Math.E);
                mulaiBaru = false;
                break;
            case "sin": case "cos": case "tan":
            case "ln": case "log": case "√":
            case "x²": case "x³": case "1/x": case "x!":
                ilmiah(tombol);
                break;
            default:
                if (mulaiBaru || angkaSekarang.equals("0")) {
                    angkaSekarang = tombol;
                    mulaiBaru = false;
                } else if (angkaSekarang.replace("-", "")
                        .replace(",", "").length() < 12) {
                    angkaSekarang += tombol;
                }
                break;
        }
        segarkan();
    }

    private void ilmiah(String tombol) {
        double n = angkaDari(angkaSekarang);
        double hasil;
        switch (tombol) {
            case "sin": hasil = Math.sin(Math.toRadians(n)); break;
            case "cos": hasil = Math.cos(Math.toRadians(n)); break;
            case "tan": hasil = Math.tan(Math.toRadians(n)); break;
            case "ln": hasil = Math.log(n); break;
            case "log": hasil = Math.log10(n); break;
            case "√": hasil = Math.sqrt(n); break;
            case "x²": hasil = n * n; break;
            case "x³": hasil = n * n * n; break;
            case "1/x": hasil = 1 / n; break;
            default:
                hasil = 1;
                for (int i = 2; i <= n; i++) hasil *= i;
                break;
        }
        angkaSekarang = Double.isNaN(hasil) || Double.isInfinite(hasil)
                ? "Error" : format(hasil);
        mulaiBaru = false;
    }

    private void segarkan() {
        layar.setText(tampilan(angkaSekarang));
        boolean bisaHapus = !mulaiBaru && !angkaSekarang.equals("0");
        tombolHapusAngka.setAlpha(bisaHapus ? 1f : 0.35f);
        for (Map.Entry<String, TextView> e : tombolOperator.entrySet()) {
            warnai(e.getValue(), e.getKey(),
                    mulaiBaru && e.getKey().equals(operator));
        }
    }

    // Titik ribuan: 1000000 tampil jadi 1.000.000
    private String tampilan(String s) {
        if (s.contains("Error") || s.contains("Tidak")) return s;
        boolean minus = s.startsWith("-");
        String bersih = minus ? s.substring(1) : s;
        String[] bagian = bersih.split(",", -1);
        String utuh = bagian[0];
        StringBuilder hasil = new StringBuilder();
        for (int i = 0; i < utuh.length(); i++) {
            if (i > 0 && (utuh.length() - i) % 3 == 0) hasil.append(".");
            hasil.append(utuh.charAt(i));
        }
        if (bagian.length > 1) hasil.append(",").append(bagian[1]);
        return (minus ? "-" : "") + hasil;
    }

    private void hapusSatu() {
        if (mulaiBaru) return;
        angkaSekarang = angkaSekarang.substring(0, angkaSekarang.length() - 1);
        if (angkaSekarang.isEmpty() || angkaSekarang.equals("-")) {
            angkaSekarang = "0";
            mulaiBaru = true;
        }
        segarkan();
    }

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
                    angkaSekarang = "Tidak dapat dibagi dengan nol";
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
