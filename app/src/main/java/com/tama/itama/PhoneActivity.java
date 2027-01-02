package com.tama.itama;

import android.app.Activity;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.CallLog;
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
        root.setPadding(dp(16), dp(54), dp(16), dp(18));

        nomorView = teks("", 38, warnaTeks());
        nomorView.setGravity(Gravity.CENTER);
        nomorView.setSingleLine(true);
        root.addView(nomorView, new LinearLayout.LayoutParams(-1, 0, 1f));

        tambahKontak = teks("Tambah ke Kontak", 15, Color.parseColor("#007AFF"));
        tambahKontak.setPadding(dp(12), dp(6), dp(12), dp(14));
        tambahKontak.setOnClickListener(v -> simpanKontak());
        root.addView(tambahKontak);

        int ukuran = Math.min(dp(86),
                (getResources().getDisplayMetrics().widthPixels - dp(32)) / 3 - dp(18));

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
                root.addView(baris);
            }
            final String angka = tombol[i][0];

            LinearLayout sel = new LinearLayout(this);
            sel.setOrientation(LinearLayout.VERTICAL);
            sel.setGravity(Gravity.CENTER);
            sel.setBackground(bulat(gelap() ? "#1C1C1E" : "#E9E9EB"));

            TextView besar = teks(angka, 34, warnaTeks());
            besar.setIncludeFontPadding(false);
            sel.addView(besar);
            TextView kecil = teks(tombol[i][1], 10, Color.parseColor("#8E8E93"));
            kecil.setLetterSpacing(0.25f);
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
            lp.setMargins(dp(9), dp(7), dp(9), dp(7));
            baris.addView(sel, lp);
        }

        LinearLayout bawah = new LinearLayout(this);
        bawah.setGravity(Gravity.CENTER);
        bawah.setPadding(0, dp(10), 0, dp(8));

        bawah.addView(new View(this), new LinearLayout.LayoutParams(ukuran + dp(18), 1));

        ImageView panggil = new ImageView(this);
        panggil.setImageResource(android.R.drawable.ic_menu_call);
        panggil.setColorFilter(Color.WHITE);
        panggil.setScaleType(ImageView.ScaleType.CENTER);
        panggil.setBackground(bulat("#34C759"));
        panggil.setOnClickListener(v -> panggil());
        bawah.addView(panggil, new LinearLayout.LayoutParams(ukuran, ukuran));

        hapus = teks("⌫", 28, Color.parseColor("#8E8E93"));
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
        bawah.addView(hapus, new LinearLayout.LayoutParams(ukuran + dp(18), ukuran));

        root.addView(bawah);

        // Tab bawah kayak iPhone
        LinearLayout tabBaris = new LinearLayout(this);
        tabBaris.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams lpTabBaris = new LinearLayout.LayoutParams(-1, -2);
        lpTabBaris.topMargin = dp(14);
        tabBaris.setLayoutParams(lpTabBaris);

        LinearLayout tab = new LinearLayout(this);
        tab.setOrientation(LinearLayout.HORIZONTAL);
        tab.setGravity(Gravity.CENTER);
        tab.setPadding(dp(6), dp(6), dp(6), dp(6));
        GradientDrawable bgTab = new GradientDrawable();
        bgTab.setCornerRadius(dp(40));
        bgTab.setColor(Color.parseColor(gelap() ? "#1C1C1E" : "#F2F2F7"));
        tab.setBackground(bgTab);

        tab.addView(tabItem("◷", "Panggilan", false, v -> bukaPanggilan()),
                new LinearLayout.LayoutParams(0, -2, 1f));
        tab.addView(tabItem("◉", "Kontak", false, v -> bukaKontak()),
                new LinearLayout.LayoutParams(0, -2, 1f));
        tab.addView(tabItem("⠿", "Keypad", true, v -> { }),
                new LinearLayout.LayoutParams(0, -2, 1f));

        tabBaris.addView(tab, new LinearLayout.LayoutParams(0, -2, 1f));

        TextView cari = teks("⌕", 30, warnaTeks());
        cari.setGravity(Gravity.CENTER);
        cari.setBackground(bulat(gelap() ? "#1C1C1E" : "#F2F2F7"));
        cari.setOnClickListener(v -> bukaKontak());
        LinearLayout.LayoutParams lpCari = new LinearLayout.LayoutParams(dp(62), dp(62));
        lpCari.leftMargin = dp(10);
        tabBaris.addView(cari, lpCari);

        root.addView(tabBaris);
        setContentView(root);
        segarkan();
    }

    private LinearLayout tabItem(String ikon, String nama, boolean aktif,
                                 View.OnClickListener aksi) {
        LinearLayout item = new LinearLayout(this);
        item.setOrientation(LinearLayout.VERTICAL);
        item.setGravity(Gravity.CENTER);
        item.setPadding(dp(4), dp(7), dp(4), dp(7));
        if (aktif) {
            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(dp(34));
            bg.setColor(Color.parseColor(gelap() ? "#2C2C2E" : "#E5E5EA"));
            item.setBackground(bg);
        }
        int warna = aktif ? Color.parseColor("#007AFF") : Color.parseColor("#8E8E93");
        TextView i = teks(ikon, 20, warna);
        i.setIncludeFontPadding(false);
        item.addView(i);
        TextView n = teks(nama, 11, warna);
        n.setIncludeFontPadding(false);
        item.addView(n);
        item.setOnClickListener(aksi);
        return item;
    }

    private void bukaPanggilan() {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, CallLog.Calls.CONTENT_URI));
        } catch (Exception e) {
            Toast.makeText(this, "Nggak bisa buka riwayat panggilan", Toast.LENGTH_SHORT).show();
        }
    }

    private void bukaKontak() {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, ContactsContract.Contacts.CONTENT_URI));
        } catch (Exception e) {
            Toast.makeText(this, "Nggak ada aplikasi kontak", Toast.LENGTH_SHORT).show();
        }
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
        t.setGravity(Gravity.CENTER);
        return t;
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
