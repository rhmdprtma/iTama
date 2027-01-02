package com.tama.itama;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.net.URLEncoder;

public class SafariActivity extends Activity {

    private boolean gelap;
    private int BG, TEKS, ABU, KARTU;
    private final int BIRU = Color.parseColor("#0A84FF");
    private WebView web;
    private EditText alamat;
    private LinearLayout halamanAwal;
    private ProgressBar garisMuat;
    private String urlSekarang = "";

    private final String[][] favorit = {
            {"G", "Google", "https://www.google.com", "#4285F4"},
            {"▶", "YouTube", "https://www.youtube.com", "#FF0000"},
            {"GH", "GitHub", "https://github.com", "#24292E"},
            {"W", "Wikipedia", "https://id.wikipedia.org", "#636466"},
            {"IG", "Instagram", "https://www.instagram.com", "#E1306C"},
            {"X", "X", "https://x.com", "#000000"},
            {"TT", "TikTok", "https://www.tiktok.com", "#161823"},
            {"WA", "WhatsApp", "https://web.whatsapp.com", "#25D366"}};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        gelap = (getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        BG = gelap ? Color.BLACK : Color.parseColor("#F2F2F7");
        TEKS = gelap ? Color.WHITE : Color.BLACK;
        ABU = Color.parseColor("#8E8E93");
        KARTU = gelap ? Color.parseColor("#1C1C1E") : Color.WHITE;

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(BG);

        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setBuiltInZoomControls(true);
        s.setDisplayZoomControls(false);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        web.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                urlSekarang = url;
                alamat.setText(domain(url));
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int progress) {
                garisMuat.setProgress(progress);
                garisMuat.setVisibility(progress >= 100
                        ? View.GONE : View.VISIBLE);
            }
        });
        root.addView(web, new FrameLayout.LayoutParams(-1, -1));

        halamanAwal = buatHalamanAwal();
        root.addView(halamanAwal);

        garisMuat = new ProgressBar(this, null,
                android.R.attr.progressBarStyleHorizontal);
        garisMuat.setMax(100);
        garisMuat.setVisibility(View.GONE);
        FrameLayout.LayoutParams garisP = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, dp(3));
        garisP.gravity = Gravity.BOTTOM;
        garisP.bottomMargin = dp(96);
        root.addView(garisMuat, garisP);

        root.addView(barBawah());
        setContentView(root);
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
        return getSharedPreferences("safari", MODE_PRIVATE);
    }

    private String domain(String url) {
        try {
            String d = Uri.parse(url).getHost();
            return d == null ? url : d.replace("www.", "");
        } catch (Exception e) {
            return url;
        }
    }

    private LinearLayout buatHalamanAwal() {
        LinearLayout halaman = new LinearLayout(this);
        halaman.setOrientation(LinearLayout.VERTICAL);
        halaman.setBackgroundColor(BG);
        halaman.setPadding(dp(20), dp(56), dp(20), dp(110));

        ScrollView gulir = new ScrollView(this);
        gulir.setVerticalScrollBarEnabled(false);
        LinearLayout isi = new LinearLayout(this);
        isi.setOrientation(LinearLayout.VERTICAL);
        gulir.addView(isi);
        halaman.addView(gulir);

        isi.addView(teks("Favorit", 24, TEKS, true));
        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(4);
        LinearLayout.LayoutParams gridP = new LinearLayout.LayoutParams(-1, -2);
        gridP.topMargin = dp(16);
        isi.addView(grid, gridP);

        for (String[] f : favorit) {
            LinearLayout sel = new LinearLayout(this);
            sel.setOrientation(LinearLayout.VERTICAL);
            sel.setGravity(Gravity.CENTER_HORIZONTAL);
            sel.setPadding(dp(6), dp(8), dp(6), dp(8));
            TextView ikon = teks(f[0], 20, Color.WHITE, true);
            ikon.setGravity(Gravity.CENTER);
            ikon.setBackground(latar(Color.parseColor(f[3]), 16));
            sel.addView(ikon, new LinearLayout.LayoutParams(dp(60), dp(60)));
            TextView nama = teks(f[1], 13, TEKS, false);
            nama.setPadding(0, dp(7), 0, 0);
            sel.addView(nama);
            sel.setOnClickListener(v -> buka(f[2]));
            GridLayout.LayoutParams gp = new GridLayout.LayoutParams(
                    GridLayout.spec(GridLayout.UNDEFINED, 1f),
                    GridLayout.spec(GridLayout.UNDEFINED, 1f));
            gp.width = 0;
            grid.addView(sel, gp);
        }

        // Laporan Privasi
        LinearLayout privasi = new LinearLayout(this);
        privasi.setOrientation(LinearLayout.VERTICAL);
        privasi.setBackground(latar(KARTU, 16));
        privasi.setPadding(dp(18), dp(16), dp(18), dp(16));
        LinearLayout.LayoutParams privasiP = new LinearLayout.LayoutParams(-1, -2);
        privasiP.topMargin = dp(28);
        isi.addView(privasi, privasiP);
        privasi.addView(teks("🛡  Laporan Privasi", 18, TEKS, true));
        TextView infoPrivasi = teks("Dalam 7 hari terakhir, Safari "
                + "mencegah pelacak membuat profil tentang lu.",
                15, ABU, false);
        infoPrivasi.setPadding(0, dp(8), 0, 0);
        privasi.addView(infoPrivasi);

        // Daftar Bacaan
        TextView labelBacaan = teks("Daftar Bacaan", 24, TEKS, true);
        labelBacaan.setPadding(0, dp(28), 0, dp(12));
        isi.addView(labelBacaan);
        String bacaan = prefs().getString("bacaan", "");
        if (bacaan.isEmpty()) {
            isi.addView(teks("Belum ada. Pencet ••• buat nambahin halaman ini.",
                    15, ABU, false));
        } else {
            for (String url : bacaan.split("\n")) {
                TextView baris = teks(domain(url), 16, BIRU, false);
                baris.setPadding(0, dp(10), 0, dp(10));
                baris.setOnClickListener(v -> buka(url));
                isi.addView(baris);
            }
        }
        return halaman;
    }

    private LinearLayout barBawah() {
        LinearLayout bawah = new LinearLayout(this);
        bawah.setGravity(Gravity.CENTER_VERTICAL);
        bawah.setPadding(dp(12), 0, dp(12), dp(28));
        FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT);
        p.gravity = Gravity.BOTTOM;
        bawah.setLayoutParams(p);

        // Kapsul kembali-maju
        LinearLayout navigasi = new LinearLayout(this);
        navigasi.setBackground(latar(KARTU, 100));
        navigasi.setPadding(dp(6), dp(6), dp(6), dp(6));
        TextView kembali = teks("‹", 26, BIRU, false);
        kembali.setPadding(dp(14), dp(2), dp(14), dp(6));
        kembali.setOnClickListener(v -> {
            if (web.canGoBack()) web.goBack();
            else halamanAwal.setVisibility(View.VISIBLE);
        });
        navigasi.addView(kembali);
        TextView maju = teks("›", 26, ABU, false);
        maju.setPadding(dp(14), dp(2), dp(14), dp(6));
        maju.setOnClickListener(v -> {
            if (web.canGoForward()) web.goForward();
        });
        navigasi.addView(maju);
        bawah.addView(navigasi);

        // Kapsul alamat
        LinearLayout kapsulAlamat = new LinearLayout(this);
        kapsulAlamat.setGravity(Gravity.CENTER_VERTICAL);
        kapsulAlamat.setBackground(latar(KARTU, 100));
        kapsulAlamat.setPadding(dp(16), dp(4), dp(10), dp(4));
        alamat = new EditText(this);
        alamat.setHint("Cari atau masukkan nama situs web");
        alamat.setHintTextColor(ABU);
        alamat.setTextSize(15);
        alamat.setTextColor(TEKS);
        alamat.setGravity(Gravity.CENTER);
        alamat.setSingleLine(true);
        alamat.setSelectAllOnFocus(true);
        alamat.setBackgroundColor(Color.TRANSPARENT);
        alamat.setImeOptions(EditorInfo.IME_ACTION_GO);
        kapsulAlamat.addView(alamat, new LinearLayout.LayoutParams(0, -2, 1));
        TextView muatUlang = teks("↻", 20, ABU, false);
        muatUlang.setPadding(dp(8), dp(6), dp(8), dp(6));
        muatUlang.setOnClickListener(v -> web.reload());
        kapsulAlamat.addView(muatUlang);
        LinearLayout.LayoutParams kapsulP =
                new LinearLayout.LayoutParams(0, -2, 1);
        kapsulP.setMargins(dp(10), 0, dp(10), 0);
        bawah.addView(kapsulAlamat, kapsulP);
        alamat.setOnEditorActionListener((v, aksi, e) -> {
            buka(alamat.getText().toString().trim());
            return true;
        });

        // Kapsul tab dan menu
        LinearLayout kanan = new LinearLayout(this);
        kanan.setBackground(latar(KARTU, 100));
        kanan.setPadding(dp(6), dp(6), dp(6), dp(6));
        TextView tab = teks("❏", 20, BIRU, false);
        tab.setPadding(dp(12), dp(6), dp(12), dp(6));
        tab.setOnClickListener(v -> {
            halamanAwal.setVisibility(View.VISIBLE);
            alamat.setText("");
        });
        kanan.addView(tab);
        TextView menu = teks("•••", 16, BIRU, true);
        menu.setPadding(dp(10), dp(8), dp(10), dp(8));
        menu.setOnClickListener(v -> tampilMenu());
        kanan.addView(menu);
        bawah.addView(kanan);
        return bawah;
    }

    private void tampilMenu() {
        String[] pilihan = {"Bagikan", "Tambah ke Favorit",
                "Tambah ke Daftar Bacaan", "Muat Ulang", "Halaman Awal"};
        new AlertDialog.Builder(this)
                .setItems(pilihan, (d, i) -> {
                    if (i == 0 && !urlSekarang.isEmpty()) {
                        Intent kirim = new Intent(Intent.ACTION_SEND);
                        kirim.setType("text/plain");
                        kirim.putExtra(Intent.EXTRA_TEXT, urlSekarang);
                        startActivity(Intent.createChooser(kirim, "Bagikan"));
                    } else if (i == 2 && !urlSekarang.isEmpty()) {
                        String lama = prefs().getString("bacaan", "");
                        prefs().edit().putString("bacaan",
                                urlSekarang + (lama.isEmpty()
                                        ? "" : "\n" + lama)).apply();
                        Toast.makeText(this, "Ditambah ke Daftar Bacaan",
                                Toast.LENGTH_SHORT).show();
                    } else if (i == 3) {
                        web.reload();
                    } else if (i == 4) {
                        halamanAwal.setVisibility(View.VISIBLE);
                        alamat.setText("");
                    } else {
                        Toast.makeText(this, "Buka halaman dulu bung",
                                Toast.LENGTH_SHORT).show();
                    }
                }).show();
    }

    private void buka(String teksAlamat) {
        if (teksAlamat.isEmpty()) return;
        halamanAwal.setVisibility(View.GONE);
        if (teksAlamat.contains(".") && !teksAlamat.contains(" ")) {
            if (!teksAlamat.startsWith("http")) {
                teksAlamat = "https://" + teksAlamat;
            }
            web.loadUrl(teksAlamat);
        } else {
            try {
                web.loadUrl("https://www.google.com/search?q="
                        + URLEncoder.encode(teksAlamat, "UTF-8"));
            } catch (Exception ignored) { }
        }
    }

    @Override
    public void onBackPressed() {
        if (halamanAwal.getVisibility() != View.VISIBLE && web.canGoBack()) {
            web.goBack();
        } else if (halamanAwal.getVisibility() != View.VISIBLE) {
            halamanAwal.setVisibility(View.VISIBLE);
            alamat.setText("");
        } else {
            super.onBackPressed();
        }
    }
}
