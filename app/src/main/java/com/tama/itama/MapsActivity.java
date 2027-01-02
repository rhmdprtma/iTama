package com.tama.itama;

import android.app.Activity;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.net.URLEncoder;

public class MapsActivity extends Activity {

    private WebView web;
    private boolean gelap;
    private int TEKS, ABU, KARTU;
    private final int BIRU = Color.parseColor("#0A84FF");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        gelap = (getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        TEKS = gelap ? Color.WHITE : Color.BLACK;
        ABU = Color.parseColor("#8E8E93");
        KARTU = gelap ? Color.parseColor("#1C1C1E") : Color.WHITE;

        FrameLayout root = new FrameLayout(this);

        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setBuiltInZoomControls(true);
        s.setDisplayZoomControls(false);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        web.setWebViewClient(new WebViewClient());
        // Semarang
        web.loadUrl("https://www.openstreetmap.org/#map=13/-6.9667/110.4167");
        root.addView(web, new FrameLayout.LayoutParams(-1, -1));

        // Tombol kanan: kompas, lokasi, tampilan
        LinearLayout kanan = new LinearLayout(this);
        kanan.setOrientation(LinearLayout.VERTICAL);
        kanan.setBackground(latar(KARTU, 16));
        kanan.setPadding(dp(4), dp(6), dp(4), dp(6));
        String[] ikonKanan = {"🧭", "➤", "▦"};
        for (String ik : ikonKanan) {
            TextView t = teks(ik, 19, BIRU, false);
            t.setGravity(Gravity.CENTER);
            t.setPadding(dp(10), dp(10), dp(10), dp(10));
            t.setOnClickListener(v -> {
                if (ik.equals("➤")) {
                    web.loadUrl("https://www.openstreetmap.org/"
                            + "#map=15/-6.9667/110.4167");
                    Toast.makeText(this, "Semarang", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Belum bisa bung",
                            Toast.LENGTH_SHORT).show();
                }
            });
            kanan.addView(t);
        }
        FrameLayout.LayoutParams kananP = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT);
        kananP.gravity = Gravity.END | Gravity.TOP;
        kananP.topMargin = dp(110);
        kananP.rightMargin = dp(14);
        root.addView(kanan, kananP);

        root.addView(lembarBawah());
        setContentView(root);
    }

    private LinearLayout lembarBawah() {
        LinearLayout lembar = new LinearLayout(this);
        lembar.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(KARTU);
        bg.setCornerRadii(new float[]{dp(24), dp(24), dp(24), dp(24),
                0, 0, 0, 0});
        lembar.setBackground(bg);
        lembar.setPadding(dp(18), dp(10), dp(18), dp(30));
        FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT);
        p.gravity = Gravity.BOTTOM;
        lembar.setLayoutParams(p);

        // Pegangan lembar
        View pegangan = new View(this);
        pegangan.setBackground(latar(ABU, 100));
        LinearLayout.LayoutParams peganganP =
                new LinearLayout.LayoutParams(dp(38), dp(5));
        peganganP.gravity = Gravity.CENTER_HORIZONTAL;
        peganganP.bottomMargin = dp(14);
        lembar.addView(pegangan, peganganP);

        // Cari Peta + foto profil
        LinearLayout barCari = new LinearLayout(this);
        barCari.setGravity(Gravity.CENTER_VERTICAL);
        EditText cari = new EditText(this);
        cari.setHint("⌕  Cari Peta");
        cari.setHintTextColor(ABU);
        cari.setTextColor(TEKS);
        cari.setTextSize(16);
        cari.setSingleLine(true);
        cari.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        cari.setBackground(latar(gelap
                ? Color.parseColor("#2C2C2E")
                : Color.parseColor("#E3E3E8"), 100));
        cari.setPadding(dp(18), dp(11), dp(18), dp(11));
        barCari.addView(cari, new LinearLayout.LayoutParams(0, -2, 1));

        TextView profil = teks("T", 16, Color.WHITE, true);
        profil.setGravity(Gravity.CENTER);
        GradientDrawable bulat = new GradientDrawable();
        bulat.setShape(GradientDrawable.OVAL);
        bulat.setColor(Color.parseColor("#5E5CE6"));
        profil.setBackground(bulat);
        LinearLayout.LayoutParams profilP =
                new LinearLayout.LayoutParams(dp(40), dp(40));
        profilP.leftMargin = dp(12);
        barCari.addView(profil, profilP);
        lembar.addView(barCari);

        Runnable pencarian = () -> cariTempat(cari.getText().toString());
        cari.setOnEditorActionListener((v, aksi, e) -> {
            pencarian.run();
            return true;
        });

        // Kategori
        HorizontalScrollView gulir = new HorizontalScrollView(this);
        gulir.setHorizontalScrollBarEnabled(false);
        LinearLayout kategori = new LinearLayout(this);
        kategori.setPadding(0, dp(16), 0, dp(4));
        String[][] daftar = {
                {"⛽", "Bensin"}, {"🍔", "Makan"}, {"☕", "Kopi"},
                {"🏨", "Hotel"}, {"🅿", "Parkir"}, {"🏧", "ATM"},
                {"💊", "Apotek"}, {"🛒", "Belanja"}};
        for (String[] k : daftar) {
            LinearLayout sel = new LinearLayout(this);
            sel.setOrientation(LinearLayout.VERTICAL);
            sel.setGravity(Gravity.CENTER_HORIZONTAL);
            sel.setPadding(dp(12), 0, dp(12), 0);
            TextView ikon = teks(k[0], 20, TEKS, false);
            ikon.setGravity(Gravity.CENTER);
            GradientDrawable lingkaran = new GradientDrawable();
            lingkaran.setShape(GradientDrawable.OVAL);
            lingkaran.setColor(gelap ? Color.parseColor("#2C2C2E")
                    : Color.parseColor("#F2F2F7"));
            ikon.setBackground(lingkaran);
            sel.addView(ikon, new LinearLayout.LayoutParams(dp(52), dp(52)));
            TextView nama = teks(k[1], 12, TEKS, false);
            nama.setPadding(0, dp(6), 0, 0);
            sel.addView(nama);
            sel.setOnClickListener(v -> cariTempat(k[1] + " Semarang"));
            kategori.addView(sel);
        }
        gulir.addView(kategori);
        lembar.addView(gulir);

        // Favorit
        LinearLayout barisFav = new LinearLayout(this);
        barisFav.setGravity(Gravity.CENTER_VERTICAL);
        barisFav.setPadding(0, dp(16), 0, dp(10));
        barisFav.addView(teks("Favorit", 20, TEKS, true),
                new LinearLayout.LayoutParams(0, -2, 1));
        barisFav.addView(teks("Lainnya", 15, BIRU, false));
        lembar.addView(barisFav);

        LinearLayout favorit = new LinearLayout(this);
        String[][] tempat = {
                {"🏠", "Rumah", "Tambah"}, {"💼", "Kantor", "Tambah"},
                {"⭐", "Favorit", "Tambah"}};
        for (String[] t : tempat) {
            LinearLayout sel = new LinearLayout(this);
            sel.setOrientation(LinearLayout.VERTICAL);
            sel.setGravity(Gravity.CENTER_HORIZONTAL);
            sel.setBackground(latar(gelap
                    ? Color.parseColor("#2C2C2E")
                    : Color.parseColor("#F2F2F7"), 16));
            sel.setPadding(dp(8), dp(14), dp(8), dp(14));
            sel.addView(teks(t[0], 22, TEKS, false));
            sel.addView(teks(t[1], 15, TEKS, true));
            sel.addView(teks(t[2], 13, BIRU, false));
            sel.setOnClickListener(v -> Toast.makeText(this,
                    "Tambah " + t[1] + " belum bisa bung",
                    Toast.LENGTH_SHORT).show());
            LinearLayout.LayoutParams selP =
                    new LinearLayout.LayoutParams(0, -2, 1);
            selP.setMargins(dp(4), 0, dp(4), 0);
            favorit.addView(sel, selP);
        }
        lembar.addView(favorit);
        return lembar;
    }

    private void cariTempat(String q) {
        q = q.trim();
        if (q.isEmpty()) return;
        try {
            web.loadUrl("https://www.openstreetmap.org/search?query="
                    + URLEncoder.encode(q, "UTF-8"));
        } catch (Exception ignored) { }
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

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    @Override
    public void onBackPressed() {
        if (web != null && web.canGoBack()) web.goBack();
        else super.onBackPressed();
    }
}
