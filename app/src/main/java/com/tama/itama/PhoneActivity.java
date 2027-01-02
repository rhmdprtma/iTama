package com.tama.itama;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class PhoneActivity extends Activity {

    private boolean gelap;
    private int BG, TEKS, ABU, GARIS, KARTU;
    private final int BIRU = Color.parseColor("#0A84FF");
    private int tab = 3;
    private String nomor = "";
    private TextView nomorView, tambahKontak, hapus;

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

    private GradientDrawable latar(int warna, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(warna);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private SharedPreferences prefs() {
        return getSharedPreferences("telepon", MODE_PRIVATE);
    }

    private void bangun() {
        FrameLayout bingkai = new FrameLayout(this);
        bingkai.setBackgroundColor(BG);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(48), dp(20), dp(104));

        String[] judulTab = {"Favorit", "Terbaru", "Kontak", "Keypad", "Voicemail"};
        if (tab != 3) {
            LinearLayout atas = new LinearLayout(this);
            atas.setGravity(Gravity.CENTER_VERTICAL);
            atas.addView(teks(judulTab[tab], 34, TEKS, true),
                    new LinearLayout.LayoutParams(0, -2, 1));
            if (tab == 0 || tab == 2) {
                TextView tambah = teks("+", 30, BIRU, false);
                tambah.setOnClickListener(v -> simpanKontak(""));
                atas.addView(tambah);
            }
            root.addView(atas);
        }

        LinearLayout isi = new LinearLayout(this);
        isi.setOrientation(LinearLayout.VERTICAL);
        root.addView(isi, new LinearLayout.LayoutParams(-1, 0, 1));

        if (tab == 3) isiKeypad(isi);
        else if (tab == 1) isiTerbaru(isi);
        else if (tab == 4) isiVoicemail(isi);
        else isiKosong(isi, tab == 0
                ? "Tidak Ada Favorit" : "Tidak Ada Kontak");

        bingkai.addView(root);
        bingkai.addView(tabBar(judulTab));
        setContentView(bingkai);
        if (tab == 3) segarkan();
    }

    private LinearLayout tabBar(String[] judulTab) {
        LinearLayout bawah = new LinearLayout(this);
        bawah.setBackground(latar(KARTU, 100));
        bawah.setPadding(dp(6), dp(6), dp(6), dp(6));
        FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT);
        p.gravity = Gravity.BOTTOM;
        p.setMargins(dp(12), 0, dp(12), dp(26));
        bawah.setLayoutParams(p);

        String[] ikon = {"★", "◷", "👤", "⠿", "◎"};
        for (int i = 0; i < 5; i++) {
            final int idx = i;
            LinearLayout sel = new LinearLayout(this);
            sel.setOrientation(LinearLayout.VERTICAL);
            sel.setGravity(Gravity.CENTER);
            sel.setPadding(0, dp(6), 0, dp(6));
            if (tab == i) sel.setBackground(latar(gelap
                    ? Color.parseColor("#3A3A3C")
                    : Color.parseColor("#E5E5EA"), 100));
            int warna = tab == i ? BIRU : ABU;
            TextView ik = teks(ikon[i], 17, warna, false);
            ik.setGravity(Gravity.CENTER);
            TextView nama = teks(judulTab[i], 9, warna, false);
            nama.setGravity(Gravity.CENTER);
            sel.addView(ik);
            sel.addView(nama);
            sel.setOnClickListener(v -> {
                tab = idx;
                bangun();
            });
            bawah.addView(sel, new LinearLayout.LayoutParams(0, -2, 1));
        }
        return bawah;
    }

    private void isiKosong(LinearLayout isi, String judul) {
        TextView t = teks(judul, 20, ABU, true);
        t.setGravity(Gravity.CENTER);
        t.setPadding(0, dp(90), 0, dp(8));
        isi.addView(t);
        TextView info = teks("Pencet + buat nambahin bung", 15, ABU, false);
        info.setGravity(Gravity.CENTER);
        isi.addView(info);
    }

    private void isiVoicemail(LinearLayout isi) {
        TextView t = teks("Tidak Ada Voicemail", 20, ABU, true);
        t.setGravity(Gravity.CENTER);
        t.setPadding(0, dp(90), 0, dp(8));
        isi.addView(t);
        TextView info = teks("Pesan suara bakal muncul di sini", 15, ABU, false);
        info.setGravity(Gravity.CENTER);
        isi.addView(info);
    }

    private void isiTerbaru(LinearLayout isi) {
        String simpan = prefs().getString("terbaru", "");
        if (simpan.isEmpty()) {
            isiKosong(isi, "Tidak Ada Panggilan Terbaru");
            return;
        }
        ScrollView gulir = new ScrollView(this);
        gulir.setVerticalScrollBarEnabled(false);
        LinearLayout daftar = new LinearLayout(this);
        daftar.setOrientation(LinearLayout.VERTICAL);
        gulir.addView(daftar);
        isi.addView(gulir);

        for (String barisData : simpan.split("\n")) {
            String[] bagian = barisData.split("\\|");
            if (bagian.length < 2) continue;
            LinearLayout baris = new LinearLayout(this);
            baris.setGravity(Gravity.CENTER_VERTICAL);
            baris.setPadding(dp(4), dp(12), dp(4), dp(12));
            LinearLayout kiri = new LinearLayout(this);
            kiri.setOrientation(LinearLayout.VERTICAL);
            kiri.addView(teks(bagian[0], 17, TEKS, true));
            kiri.addView(teks("keluar", 14, ABU, false));
            baris.addView(kiri, new LinearLayout.LayoutParams(0, -2, 1));
            baris.addView(teks(bagian[1] + "  ⓘ", 14, ABU, false));
            baris.setOnClickListener(v -> {
                nomor = bagian[0];
                tab = 3;
                bangun();
            });
            daftar.addView(baris);
            View garis = new View(this);
            garis.setBackgroundColor(GARIS);
            daftar.addView(garis, new LinearLayout.LayoutParams(-1, dp(1)));
        }
    }

    private void isiKeypad(LinearLayout isi) {
        isi.setGravity(Gravity.CENTER_HORIZONTAL);
        nomorView = teks("", 38, TEKS, false);
        nomorView.setGravity(Gravity.CENTER);
        nomorView.setSingleLine(true);
        isi.addView(nomorView, new LinearLayout.LayoutParams(-1, 0, 1f));

        tambahKontak = teks("Tambah ke Kontak", 15, BIRU, false);
        tambahKontak.setPadding(dp(12), dp(6), dp(12), dp(14));
        tambahKontak.setOnClickListener(v -> simpanKontak(nomor));
        isi.addView(tambahKontak);

        int ukuran = Math.min(dp(76),
                (getResources().getDisplayMetrics().widthPixels - dp(40)) / 3 - dp(20));
        String[][] tombol = {
                {"1", " "}, {"2", "ABC"}, {"3", "DEF"},
                {"4", "GHI"}, {"5", "JKL"}, {"6", "MNO"},
                {"7", "PQRS"}, {"8", "TUV"}, {"9", "WXYZ"},
                {"*", " "}, {"0", "+"}, {"#", " "}
        };
        LinearLayout baris = null;
        for (int i = 0; i < tombol.length; i++) {
            if (i % 3 == 0) {
                baris = new LinearLayout(this);
                baris.setGravity(Gravity.CENTER);
                isi.addView(baris);
            }
            final String angka = tombol[i][0];
            LinearLayout sel = new LinearLayout(this);
            sel.setOrientation(LinearLayout.VERTICAL);
            sel.setGravity(Gravity.CENTER);
            GradientDrawable bulat = new GradientDrawable();
            bulat.setShape(GradientDrawable.OVAL);
            bulat.setColor(gelap ? Color.parseColor("#333333")
                    : Color.parseColor("#E5E5EA"));
            sel.setBackground(bulat);
            TextView besar = teks(angka, 30, TEKS, false);
            besar.setIncludeFontPadding(false);
            sel.addView(besar);
            TextView kecil = teks(tombol[i][1], 10, TEKS, false);
            kecil.setIncludeFontPadding(false);
            sel.addView(kecil);
            sel.setOnClickListener(v -> ketik(v, angka));
            if (angka.equals("0")) {
                sel.setOnLongClickListener(v -> {
                    ketik(v, "+");
                    return true;
                });
            }
            LinearLayout.LayoutParams lp =
                    new LinearLayout.LayoutParams(ukuran, ukuran);
            lp.setMargins(dp(10), dp(6), dp(10), dp(6));
            baris.addView(sel, lp);
        }

        LinearLayout bawah = new LinearLayout(this);
        bawah.setGravity(Gravity.CENTER);
        bawah.setPadding(0, dp(10), 0, 0);
        bawah.addView(new View(this),
                new LinearLayout.LayoutParams(ukuran + dp(20), 1));
        ImageView panggil = new ImageView(this);
        panggil.setImageResource(android.R.drawable.ic_menu_call);
        panggil.setColorFilter(Color.WHITE);
        panggil.setScaleType(ImageView.ScaleType.CENTER);
        GradientDrawable hijau = new GradientDrawable();
        hijau.setShape(GradientDrawable.OVAL);
        hijau.setColor(Color.parseColor("#34C759"));
        panggil.setBackground(hijau);
        panggil.setOnClickListener(v -> panggil());
        bawah.addView(panggil, new LinearLayout.LayoutParams(ukuran, ukuran));

        hapus = teks("⌫", 28, ABU, false);
        hapus.setGravity(Gravity.CENTER);
        hapus.setOnClickListener(v -> {
            if (!nomor.isEmpty()) nomor = nomor.substring(0, nomor.length() - 1);
            segarkan();
        });
        hapus.setOnLongClickListener(v -> {
            nomor = "";
            segarkan();
            return true;
        });
        bawah.addView(hapus,
                new LinearLayout.LayoutParams(ukuran + dp(20), ukuran));
        isi.addView(bawah);
    }

    private void ketik(View v, String isi) {
        v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
        if (nomor.length() < 20) nomor += isi;
        segarkan();
    }

    // Nomor Indonesia ditampilkan berkelompok: 0812 3456 7890
    private String formatNomor(String n) {
        if (!n.startsWith("08") || n.length() <= 4) return n;
        StringBuilder hasil = new StringBuilder();
        for (int i = 0; i < n.length(); i++) {
            if (i == 4 || i == 8) hasil.append(" ");
            hasil.append(n.charAt(i));
        }
        return hasil.toString();
    }

    private void segarkan() {
        if (nomorView == null) return;
        nomorView.setText(formatNomor(nomor));
        int tampak = nomor.isEmpty() ? View.INVISIBLE : View.VISIBLE;
        tambahKontak.setVisibility(tampak);
        hapus.setVisibility(tampak);
    }

    private void panggil() {
        if (nomor.isEmpty()) return;
        String waktu = new SimpleDateFormat("HH.mm", Locale.getDefault())
                .format(new Date());
        String lama = prefs().getString("terbaru", "");
        prefs().edit().putString("terbaru",
                nomor + "|" + waktu + (lama.isEmpty() ? "" : "\n" + lama))
                .apply();
        try {
            startActivity(new Intent(Intent.ACTION_DIAL,
                    Uri.parse("tel:" + Uri.encode(nomor))));
        } catch (Exception e) {
            Toast.makeText(this, "Nggak ada aplikasi telepon",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void simpanKontak(String nomorKontak) {
        try {
            Intent i = new Intent(Intent.ACTION_INSERT,
                    ContactsContract.Contacts.CONTENT_URI);
            if (!nomorKontak.isEmpty()) {
                i.putExtra(ContactsContract.Intents.Insert.PHONE, nomorKontak);
            }
            startActivity(i);
        } catch (Exception e) {
            Toast.makeText(this, "Nggak ada aplikasi kontak",
                    Toast.LENGTH_SHORT).show();
        }
    }
}
