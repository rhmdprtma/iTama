package com.tama.itama;

import android.app.Activity;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class PhoneActivity extends Activity {

    private TextView nomorView;
    private TextView tambahKontak;
    private TextView hapus;
    private String nomor = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setBackgroundColor(gelap() ? Color.BLACK : Color.WHITE);
        root.setPadding(dp(16), dp(40), dp(16), dp(24));

        TextView kembali = teks("‹  Kembali", 17, Color.parseColor("#007AFF"));
        kembali.setPadding(dp(8), dp(8), dp(8), dp(8));
        kembali.setOnClickListener(v -> finish());
        root.addView(kembali, new LinearLayout.LayoutParams(-1, -2));

        nomorView = teks("", 36, warnaTeks());
        nomorView.setGravity(Gravity.CENTER);
        nomorView.setSingleLine(true);
        root.addView(nomorView, new LinearLayout.LayoutParams(-1, 0, 1f));

        tambahKontak = teks("Tambah ke Kontak", 15, Color.parseColor("#007AFF"));
        tambahKontak.setPadding(dp(12), dp(6), dp(12), dp(14));
        tambahKontak.setOnClickListener(v -> simpanKontak());
        root.addView(tambahKontak);

        // Ukuran tombol mengikuti lebar layar
        int ukuran = Math.min(dp(78),
                (getResources().getDisplayMetrics().widthPixels - dp(32)) / 3 - dp(20));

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
                root.addView(baris);
            }
            final String angka = tombol[i][0];

            LinearLayout sel = new LinearLayout(this);
            sel.setOrientation(LinearLayout.VERTICAL);
            sel.setGravity(Gravity.CENTER);
            sel.setBackground(bulat(gelap() ? "#333333" : "#E5E5EA"));

            TextView besar = teks(angka, 30, warnaTeks());
            besar.setIncludeFontPadding(false);
            sel.addView(besar);
            TextView kecil = teks(tombol[i][1], 10, warnaTeks());
            kecil.setIncludeFontPadding(false);
            sel.addView(kecil);

            sel.setOnClickListener(v -> ketik(v, angka));
            if (angka.equals("0")) {
                sel.setOnLongClickListener(v -> {
                    ketik(v, "+");
                    return true;
                });
            }

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ukuran, ukuran);
            lp.setMargins(dp(10), dp(6), dp(10), dp(6));
            baris.addView(sel, lp);
        }

        LinearLayout bawah = new LinearLayout(this);
        bawah.setGravity(Gravity.CENTER);
        bawah.setPadding(0, dp(10), 0, 0);

        bawah.addView(new View(this), new LinearLayout.LayoutParams(ukuran + dp(20), 1));

        ImageView panggil = new ImageView(this);
        panggil.setImageResource(android.R.drawable.ic_menu_call);
        panggil.setColorFilter(Color.WHITE);
        panggil.setScaleType(ImageView.ScaleType.CENTER);
        panggil.setBackground(bulat("#34C759"));
        panggil.setOnClickListener(v -> panggil());
        bawah.addView(panggil, new LinearLayout.LayoutParams(ukuran, ukuran));

        hapus = teks("⌫", 28, Color.GRAY);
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
        bawah.addView(hapus, new LinearLayout.LayoutParams(ukuran + dp(20), ukuran));

        root.addView(bawah);
        setContentView(root);
        segarkan();
    }

    private void ketik(View v, String isi) {
        v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
        if (nomor.length() < 20) nomor += isi;
        segarkan();
    }

    private void segarkan() {
        nomorView.setText(nomor);
        int tampak = nomor.isEmpty() ? View.INVISIBLE : View.VISIBLE;
        tambahKontak.setVisibility(tampak);
        hapus.setVisibility(tampak);
    }

    private void panggil() {
        if (nomor.isEmpty()) return;
        try {
            startActivity(new Intent(Intent.ACTION_DIAL,
                    Uri.parse("tel:" + Uri.encode(nomor))));
        } catch (Exception e) {
            Toast.makeText(this, "Nggak ada aplikasi telepon", Toast.LENGTH_SHORT).show();
        }
    }

    private void simpanKontak() {
        try {
            Intent i = new Intent(Intent.ACTION_INSERT,
                    ContactsContract.Contacts.CONTENT_URI);
            i.putExtra(ContactsContract.Intents.Insert.PHONE, nomor);
            startActivity(i);
        } catch (Exception e) {
            Toast.makeText(this, "Nggak ada aplikasi kontak", Toast.LENGTH_SHORT).show();
        }
    }

    private boolean gelap() {
        return (getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
    }

    private int warnaTeks() {
        return gelap() ? Color.WHITE : Color.BLACK;
    }

    private GradientDrawable bulat(String warna) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.OVAL);
        d.setColor(Color.parseColor(warna));
        return d;
    }

    private TextView teks(String s, int ukuran, int warna) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(ukuran);
        t.setTextColor(warna);
        t.setGravity(Gravity.CENTER_VERTICAL);
        if (s.length() < 5) t.setGravity(Gravity.CENTER);
        return t;
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
