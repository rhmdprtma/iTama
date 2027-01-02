package com.tama.itama;

import android.animation.ValueAnimator;
import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.bluetooth.BluetoothAdapter;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.hardware.camera2.CameraManager;
import android.hardware.camera2.CameraCharacteristics;
import android.media.AudioManager;
import android.net.Uri;
import android.net.wifi.WifiManager;
import android.os.BatteryManager;
import android.os.Bundle;
import android.os.Environment;
import android.os.StatFs;
import android.provider.AlarmClock;
import android.provider.CalendarContract;
import android.provider.MediaStore;
import android.provider.Settings;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class MainActivity extends Activity {

    private SharedPreferences prefs;
    private boolean islandMelebar = false;
    private boolean senterNyala = false;
    private boolean modeEdit = false;
    private FrameLayout panelKontrol;
    private FrameLayout panelCari;
    private FrameLayout panelKunci;
    private FrameLayout panelBantu;
    private FrameLayout panelFolder;
    private FrameLayout panelToko;
    private FrameLayout panelHariIni;
    private LinearLayout daftarCari;
    private LinearLayout daftarFolder;
    private TextView judulFolder;
    private TextView ikonKunci;
    private boolean faceBerhasil = false;
    private boolean sedangScan = false;
    private LinearLayout panelPin;
    private TextView titikPin;
    private String pinKetik = "";
    private TextView tombolSelesai;
    private List<View> semuaIkon = new ArrayList<>();
    private List<ResolveInfo> semuaApps = new ArrayList<>();
    private float sentuhAwalY = 0f;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("itama", MODE_PRIVATE);
        UpdateChecker.cek(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        bangunLayar();
    }

    private void sembunyikanBarAndroid() {
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
    }

    private final android.os.Handler jamHandler = new android.os.Handler(android.os.Looper.getMainLooper());
    private Runnable detak;
    private TextView jamKunci;
    private int halamanAktif;
    private float mulaiX, mulaiY;

    private String titikTeks(int aktif, int total) {
        StringBuilder t = new StringBuilder();
        for (int i = 0; i < total; i++) t.append(i == aktif ? "● " : "○ ");
        return t.toString().trim();
    }

    private boolean tertutup(View v) { return v == null || v.getVisibility() != View.VISIBLE; }

    @Override
    public boolean dispatchTouchEvent(MotionEvent e) {
        if (e.getAction() == MotionEvent.ACTION_DOWN) { mulaiX = e.getX(); mulaiY = e.getY(); }
        if (e.getAction() == MotionEvent.ACTION_UP && !modeEdit
                && tertutup(panelKontrol) && tertutup(panelCari) && tertutup(panelFolder)
                && tertutup(panelToko) && tertutup(panelHariIni) && tertutup(panelBantu)
                && tertutup(panelKunci)) {
            float dy = e.getY() - mulaiY;
            if (dy > dp(90) && dy > Math.abs(e.getX() - mulaiX) * 2) {
                e.setAction(MotionEvent.ACTION_CANCEL);
                super.dispatchTouchEvent(e);
                if (mulaiY > dp(80) && halamanAktif == halamanPustaka) return true;
                if (mulaiY > dp(80)) tampilPanelCari();
                else if (mulaiX > getResources().getDisplayMetrics().widthPixels / 2f) tampilPanelKontrol();
                else tampilPanelKunci();
                return true;
            }
        }
        return super.dispatchTouchEvent(e);
    }

    private TextView pulau;
    private int halamanPustaka;

        private View buatPustaka() {
        final android.content.pm.PackageManager pm = getPackageManager();

        // Kelompokkan aplikasi berdasarkan nama paketnya
        String[][] aturan = {
                {"Sosial", "whatsapp|instagram|facebook|twitter|telegram|tiktok|messenger|threads|snapchat|discord|line"},
                {"Hiburan", "youtube|spotify|netflix|music|video|game|twitch|disney|prime"},
                {"Produktivitas", "docs|drive|gmail|outlook|calendar|notes|office|word|excel|notion|zoom|meet"},
                {"Belanja & Uang", "shopee|tokopedia|bank|dana|ovo|gopay|wallet|pay|shop"},
                {"Foto & Kamera", "camera|photos|gallery|picsart|canva|lightroom"},
                {"Utilitas", "settings|files|calculator|clock|weather|maps|chrome|browser"}
        };
        java.util.LinkedHashMap<String, List<ResolveInfo>> kelompok =
                new java.util.LinkedHashMap<>();
        for (String[] a : aturan) kelompok.put(a[0], new ArrayList<>());
        kelompok.put("Lainnya", new ArrayList<>());

        for (ResolveInfo app : semuaApps) {
            String paket = app.activityInfo.packageName.toLowerCase();
            boolean masuk = false;
            for (String[] a : aturan) {
                if (paket.matches(".*(" + a[1] + ").*")) {
                    kelompok.get(a[0]).add(app);
                    masuk = true;
                    break;
                }
            }
            if (!masuk) kelompok.get("Lainnya").add(app);
        }

        LinearLayout daftar = new LinearLayout(this);
        daftar.setOrientation(LinearLayout.VERTICAL);
        daftar.setPadding(dp(20), dp(52), dp(20), dp(200));

        TextView judul = new TextView(this);
        judul.setText("Pustaka App");
        judul.setTextColor(Color.WHITE);
        judul.setTextSize(28);
        judul.setTypeface(Typeface.DEFAULT_BOLD);
        daftar.addView(judul);

        android.widget.GridLayout grid = new android.widget.GridLayout(this);
        grid.setColumnCount(2);
        LinearLayout.LayoutParams gridP = new LinearLayout.LayoutParams(-1, -2);
        gridP.topMargin = dp(18);
        daftar.addView(grid, gridP);

        for (java.util.Map.Entry<String, List<ResolveInfo>> e
                : kelompok.entrySet()) {
            final List<ResolveInfo> isiKategori = e.getValue();
            if (isiKategori.isEmpty()) continue;
            final String namaKategori = e.getKey();

            LinearLayout kotak = new LinearLayout(this);
            kotak.setOrientation(LinearLayout.VERTICAL);
            kotak.setPadding(dp(14), dp(12), dp(14), dp(12));
            android.graphics.drawable.GradientDrawable latarKotak =
                    new android.graphics.drawable.GradientDrawable();
            latarKotak.setCornerRadius(dp(24));
            latarKotak.setColor(Color.argb(55, 255, 255, 255));
            kotak.setBackground(latarKotak);

            TextView nama = new TextView(this);
            nama.setText(namaKategori.toUpperCase());
            nama.setTextColor(Color.argb(220, 255, 255, 255));
            nama.setTextSize(12);
            nama.setTypeface(Typeface.DEFAULT_BOLD);
            nama.setPadding(dp(4), 0, 0, dp(10));
            kotak.addView(nama);

            // 4 ikon kecil, 2x2
            for (int barisKe = 0; barisKe < 2; barisKe++) {
                LinearLayout barisIkon = new LinearLayout(this);
                for (int kolomKe = 0; kolomKe < 2; kolomKe++) {
                    int idx = barisKe * 2 + kolomKe;
                    if (idx < isiKategori.size()) {
                        ResolveInfo app = isiKategori.get(idx);
                        final String paket = app.activityInfo.packageName;
                        ImageView ikon = new ImageView(this);
                        ikon.setImageDrawable(new IkonIOS(app.loadIcon(pm)));
                        LinearLayout.LayoutParams ikonP =
                                new LinearLayout.LayoutParams(dp(52), dp(52));
                        ikonP.setMargins(dp(4), dp(4), dp(4), dp(4));
                        ikon.setLayoutParams(ikonP);
                        ikon.setOnClickListener(v -> bukaPaket(paket));
                        barisIkon.addView(ikon);
                    } else {
                        barisIkon.addView(new View(this),
                                new LinearLayout.LayoutParams(dp(60), dp(60)));
                    }
                }
                kotak.addView(barisIkon);
            }

            // Pencet kotaknya: lihat semua isi kategori
            kotak.setOnClickListener(v -> {
                String[] namaApp = new String[isiKategori.size()];
                for (int i = 0; i < isiKategori.size(); i++) {
                    namaApp[i] = isiKategori.get(i).loadLabel(pm).toString();
                }
                new android.app.AlertDialog.Builder(this)
                        .setTitle(namaKategori)
                        .setItems(namaApp, (d, i) -> bukaPaket(
                                isiKategori.get(i).activityInfo.packageName))
                        .show();
            });

            android.widget.GridLayout.LayoutParams gp =
                    new android.widget.GridLayout.LayoutParams(
                            android.widget.GridLayout.spec(
                                    android.widget.GridLayout.UNDEFINED, 1f),
                            android.widget.GridLayout.spec(
                                    android.widget.GridLayout.UNDEFINED, 1f));
            gp.width = 0;
            gp.setMargins(dp(6), dp(6), dp(6), dp(6));
            grid.addView(kotak, gp);
        }

        ScrollView gulir = new ScrollView(this);
        gulir.setVerticalScrollBarEnabled(false);
        gulir.addView(daftar);
        return gulir;
    }
    
    @Override
    public void startActivity(Intent intent) {
        android.app.ActivityOptions opsi = android.app.ActivityOptions.makeScaleUpAnimation(
                getWindow().getDecorView(), (int) mulaiX - dp(30), (int) mulaiY - dp(30), dp(60), dp(60));
        super.startActivity(intent, opsi.toBundle());
    }

    @Override
    public void onBackPressed() {
        for (View p : new View[]{panelKontrol, panelCari, panelFolder, panelToko, panelHariIni, panelBantu}) {
            if (!tertutup(p)) { p.setVisibility(View.GONE); return; }
        }
        if (modeEdit) bangunLayar();
    }

    private void bangunLayar() {
        sembunyikanBarAndroid();
        islandMelebar = false;
        modeEdit = false;
        semuaIkon = new ArrayList<>();
        semuaApps = ambilAplikasi();
        List<ResolveInfo> apps = aplikasiTampil();

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.parseColor("#1B2A4A"));

        String wallpaper = prefs.getString("wallpaper_uri", null);
        if (wallpaper != null) {
            ImageView latar = new ImageView(this);
            latar.setScaleType(ImageView.ScaleType.CENTER_CROP);
            try {
                latar.setImageURI(Uri.parse(wallpaper));
                root.addView(latar, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT));
            } catch (Exception e) {
            }
        }

        LinearLayout isi = new LinearLayout(this);
        isi.setOrientation(LinearLayout.VERTICAL);
        isi.setPadding(dp(20), dp(44), dp(20), 0);

        isi.addView(buatBarisWidget());

        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(4);
        grid.setPadding(0, dp(28), 0, 0);
        grid.addView(buatIkonToko());
        grid.addView(buatIkonBawaan("Pengaturan", "⚙️", "#8E8E93", false));
        grid.addView(buatIkonBawaan("Kamera", "📷", "#48484A", false));
        grid.addView(buatIkonBawaan("Foto", "🌼", "#FFFFFF", false));
        grid.addView(buatIkonBawaan("Jam", "🕐", "#000000", false));
        grid.addView(buatIkonBawaan("Cuaca", "☀️", "#0A84FF", false));
        grid.addView(buatIkonBawaan("Kalkulator", "🧮", "#1C1C1E", false));
        grid.addView(buatIkonBawaan("Catatan", "📝", "#FFD60A", false));
        grid.addView(buatIkonBawaan("Pengingat", "🔵", "#FFFFFF", false));
        grid.addView(buatIkonBawaan("Kalender", "📅", "#FFFFFF", false));
        grid.addView(buatIkonBawaan("Peta", "🗺️", "#30D158", false));
        grid.addView(buatIkonBawaan("Mail", "✉️", "#0A84FF", false));
        grid.addView(buatIkonBawaan("File", "📁", "#64D2FF", false));
        grid.addView(buatIkonBawaan("Kesehatan", "❤️", "#FFFFFF", false));
        grid.addView(buatIkonBawaan("iTama", "🍎", "#5E5CE6", false));
        grid.addView(buatIkonFolder("Sosial", "💬", "Sosial & Chat"));
        grid.addView(buatIkonFolder("Hiburan", "🎬", "Hiburan"));
        for (ResolveInfo app : apps) {
            grid.addView(buatIkon(app, false));
        }
        isi.addView(grid);

        final int lebar = getResources().getDisplayMetrics().widthPixels;
        int tinggi = getResources().getDisplayMetrics().heightPixels;
        List<View> ikonTampil = new ArrayList<>();
        while (grid.getChildCount() > 0) {
            View v = grid.getChildAt(0);
            grid.removeViewAt(0);
            if (v.getVisibility() != View.GONE) ikonTampil.add(v);
        }
        isi.removeAllViews();
        grid.removeAllViews();
        final LinearLayout halaman = new LinearLayout(this);
        int n = 0, jumlah = 0;
        while (n < ikonTampil.size() || jumlah == 0) {
            LinearLayout lembar = jumlah == 0 ? isi : new LinearLayout(this);
            GridLayout g = grid;
            if (jumlah > 0) {
                lembar.setOrientation(LinearLayout.VERTICAL);
                lembar.setPadding(dp(20), dp(44), dp(20), 0);
                g = new GridLayout(this);
                g.setColumnCount(4);
            }
            int ruang = tinggi - dp(jumlah == 0 ? 370 : 220);
            int muat = Math.max(1, ruang / dp(96)) * 4;
            for (int k = 0; k < muat && n < ikonTampil.size(); k++, n++) {
                GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
                lp.width = (lebar - dp(40)) / 4;
                g.addView(ikonTampil.get(n), lp);
            }
            lembar.addView(g);
            halaman.addView(lembar, new LinearLayout.LayoutParams(lebar, ViewGroup.LayoutParams.MATCH_PARENT));
            jumlah++;
        }
        halaman.addView(buatPustaka(), new LinearLayout.LayoutParams(lebar, ViewGroup.LayoutParams.MATCH_PARENT));
        jumlah++;
        final int total = jumlah;
        halamanPustaka = total - 1;
        final TextView titikHalaman = new TextView(this);
        titikHalaman.setText(titikTeks(0, total));
        final android.widget.HorizontalScrollView geser = new android.widget.HorizontalScrollView(this);
        geser.setHorizontalScrollBarEnabled(false);
        geser.setFillViewport(true);
        geser.addView(halaman);
        halamanAktif = 0;
        geser.setOnTouchListener(new View.OnTouchListener() {
            float awal = -1;
            public boolean onTouch(View v, MotionEvent e) {
                if (awal < 0) awal = e.getRawX();
                if (e.getAction() == MotionEvent.ACTION_DOWN) awal = e.getRawX();
                if (e.getAction() != MotionEvent.ACTION_UP && e.getAction() != MotionEvent.ACTION_CANCEL) return false;
                float d = awal - e.getRawX();
                awal = -1;
                if (d < -dp(60) && halamanAktif == 0) tampilPanelHariIni();
                if (d > dp(60)) halamanAktif = Math.min(total - 1, halamanAktif + 1);
                if (d < -dp(60)) halamanAktif = Math.max(0, halamanAktif - 1);
                titikHalaman.setText(titikTeks(halamanAktif, total));
                geser.post(() -> geser.smoothScrollTo(halamanAktif * lebar, 0));
                return false;
            }
        });
        root.addView(geser, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout dock = new LinearLayout(this);
        dock.setOrientation(LinearLayout.HORIZONTAL);
        dock.setGravity(Gravity.CENTER);
        dock.setPadding(dp(14), dp(12), dp(14), dp(12));
        dock.setBackground(kaca(dp(34)));
        dock.addView(buatIkonBawaan("Telepon", "📞", "#30D158", true));
        dock.addView(buatIkonBawaan("Safari", "🧭", "#FFFFFF", true));
        dock.addView(buatIkonBawaan("Pesan", "💬", "#30D158", true));
        dock.addView(buatIkonBawaan("Musik", "🎵", "#FC3C44", true));
        FrameLayout.LayoutParams dockParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        dockParams.gravity = Gravity.BOTTOM;
        dockParams.setMargins(dp(16), 0, dp(16), dp(22));
        root.addView(dock, dockParams);

        TextView tombolCari = new TextView(this);
        tombolCari.setText("🔍  Cari");
        tombolCari.setTextColor(Color.WHITE);
        tombolCari.setTextSize(13);
        tombolCari.setGravity(Gravity.CENTER);
        tombolCari.setPadding(dp(16), dp(7), dp(16), dp(7));
        tombolCari.setBackground(kaca(dp(20)));
        tombolCari.setOnClickListener(v -> tampilPanelCari());
        FrameLayout.LayoutParams cariParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        cariParams.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
        cariParams.setMargins(0, 0, 0, dp(126));
        root.addView(tombolCari, cariParams);

        titikHalaman.setTextColor(Color.WHITE);
        titikHalaman.setTextSize(9);
        FrameLayout.LayoutParams titikParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        titikParams.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
        titikParams.setMargins(0, 0, 0, dp(112));
        root.addView(titikHalaman, titikParams);

        View garisHome = new View(this);
        GradientDrawable bgGaris = new GradientDrawable();
        bgGaris.setCornerRadius(dp(3));
        bgGaris.setColor(Color.WHITE);
        garisHome.setBackground(bgGaris);
        FrameLayout.LayoutParams garisParams =
                new FrameLayout.LayoutParams(dp(140), dp(5));
        garisParams.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
        garisParams.setMargins(0, 0, 0, dp(8));
        root.addView(garisHome, garisParams);

        tombolSelesai = new TextView(this);
        tombolSelesai.setText("Selesai");
        tombolSelesai.setTextColor(Color.BLACK);
        tombolSelesai.setTextSize(15);
        tombolSelesai.setTypeface(Typeface.DEFAULT_BOLD);
        tombolSelesai.setGravity(Gravity.CENTER);
        tombolSelesai.setPadding(dp(20), dp(9), dp(20), dp(9));
        GradientDrawable bgSelesai = new GradientDrawable();
        bgSelesai.setCornerRadius(dp(22));
        bgSelesai.setColor(Color.argb(225, 255, 255, 255));
        tombolSelesai.setBackground(bgSelesai);
        tombolSelesai.setVisibility(View.GONE);
        tombolSelesai.setOnClickListener(v -> bangunLayar());
        FrameLayout.LayoutParams selesaiParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        selesaiParams.gravity = Gravity.TOP | Gravity.END;
        selesaiParams.setMargins(0, dp(48), dp(18), 0);
        root.addView(tombolSelesai, selesaiParams);

        TextView jamKiri = new TextView(this);
        jamKiri.setText(jamSekarang());
        jamKiri.setTextColor(Color.WHITE);
        jamKiri.setTextSize(15);
        jamKiri.setTypeface(Typeface.DEFAULT_BOLD);
        FrameLayout.LayoutParams jamKiriParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        jamKiriParams.gravity = Gravity.TOP | Gravity.START;
        jamKiriParams.setMargins(dp(30), dp(16), 0, 0);
        root.addView(jamKiri, jamKiriParams);
        if (detak != null) jamKiri.removeCallbacks(detak);
        jamHandler.removeCallbacksAndMessages(null);
        detak = new Runnable() {
            public void run() {
                jamKiri.setText(jamSekarang());
                if (pulau != null && !islandMelebar) tampilIslandKecil(pulau);
                if (jamKunci != null) jamKunci.setText(jamSekarang());
                jamHandler.postDelayed(this, 60000 - System.currentTimeMillis() % 60000);
            }
        };

        TextView statusKanan = new TextView(this);
        statusKanan.setText("");
        IkonStatus ikonStatus = new IkonStatus(wifiNyala(), persenAngka());
        ikonStatus.setBounds(0, 0, dp(118), dp(20));
        statusKanan.setCompoundDrawables(ikonStatus, null, null, null);
        statusKanan.setTextColor(Color.WHITE);
        statusKanan.setTextSize(13);
        statusKanan.setTypeface(Typeface.DEFAULT_BOLD);
        FrameLayout.LayoutParams statusParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        statusParams.gravity = Gravity.TOP | Gravity.END;
        statusParams.setMargins(0, dp(16), dp(26), 0);
        root.addView(statusKanan, statusParams);

        root.addView(buatTombolBantu());

        panelKontrol = buatPanelKontrol();
        panelKontrol.setVisibility(View.GONE);
        root.addView(panelKontrol, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        panelCari = buatPanelCari();
        panelCari.setVisibility(View.GONE);
        root.addView(panelCari, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        panelFolder = buatPanelFolder();
        panelFolder.setVisibility(View.GONE);
        root.addView(panelFolder, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        panelToko = buatPanelToko();
        panelToko.setVisibility(View.GONE);
        root.addView(panelToko, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        panelHariIni = buatPanelHariIni();
        panelHariIni.setVisibility(View.GONE);
        root.addView(panelHariIni, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        panelBantu = buatPanelBantu();
        panelBantu.setVisibility(View.GONE);
        root.addView(panelBantu, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        panelKunci = buatPanelKunci();
        panelKunci.setVisibility(View.GONE);
        root.addView(panelKunci, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        setContentView(root);
        if (android.os.Build.VERSION.SDK_INT >= 31) {
            root.getViewTreeObserver().addOnGlobalLayoutListener(() -> {
                boolean buka = !(tertutup(panelKontrol) && tertutup(panelCari) && tertutup(panelFolder)
                        && tertutup(panelToko) && tertutup(panelHariIni) && tertutup(panelBantu));
                android.graphics.RenderEffect efek = buka ? android.graphics.RenderEffect.createBlurEffect(
                        dp(24), dp(24), android.graphics.Shader.TileMode.CLAMP) : null;
                for (int i = 0; i < root.getChildCount(); i++) {
                    View anak = root.getChildAt(i);
                    if (anak == panelKontrol || anak == panelCari || anak == panelFolder || anak == panelToko
                            || anak == panelHariIni || anak == panelBantu || anak == panelKunci) continue;
                    anak.setRenderEffect(efek);
                }
            });
        }
        detak.run();
    }

    // ---------- Today View ----------

    private FrameLayout buatPanelHariIni() {
        FrameLayout lapisan = new FrameLayout(this);
        lapisan.setBackgroundColor(Color.argb(235, 22, 26, 48));

        LinearLayout kolom = new LinearLayout(this);
        kolom.setOrientation(LinearLayout.VERTICAL);
        kolom.setPadding(dp(22), dp(54), dp(22), dp(30));

        LinearLayout barisAtas = new LinearLayout(this);
        barisAtas.setOrientation(LinearLayout.HORIZONTAL);
        barisAtas.setGravity(Gravity.CENTER_VERTICAL);
        TextView judul = new TextView(this);
        judul.setText(sapaan());
        judul.setTextColor(Color.WHITE);
        judul.setTextSize(30);
        judul.setTypeface(Typeface.DEFAULT_BOLD);
        judul.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        barisAtas.addView(judul);
        TextView tutup = new TextView(this);
        tutup.setText("✕");
        tutup.setTextColor(Color.WHITE);
        tutup.setTextSize(18);
        tutup.setGravity(Gravity.CENTER);
        tutup.setBackground(kaca(dp(20)));
        tutup.setOnClickListener(v -> sembunyiPanelHariIni());
        barisAtas.addView(tutup, new LinearLayout.LayoutParams(dp(40), dp(40)));
        kolom.addView(barisAtas);

        TextView tanggal = new TextView(this);
        tanggal.setText(new SimpleDateFormat("EEEE, d MMMM yyyy",
                new Locale("id", "ID")).format(new Date()));
        tanggal.setTextColor(Color.parseColor("#C9D4FF"));
        tanggal.setTextSize(15);
        tanggal.setPadding(0, dp(6), 0, dp(18));
        kolom.addView(tanggal);

        LinearLayout daftar = new LinearLayout(this);
        daftar.setOrientation(LinearLayout.VERTICAL);

        daftar.addView(kartuHariIni("📅  KALENDER",
                new SimpleDateFormat("d MMMM", new Locale("id", "ID"))
                        .format(new Date()),
                "Tidak ada acara hari ini", "#FF453A",
                v -> aksiBawaan("Kalender")));
        daftar.addView(kartuHariIni("🔋  BATERAI", baterai(),
                "Ketuk buat pengaturan baterai", "#30D158",
                v -> bukaIntent(new Intent(
                        Settings.ACTION_BATTERY_SAVER_SETTINGS), "Baterai")));
        daftar.addView(kartuHariIni("☀️  CUACA", "Hari Ini",
                "Ketuk buat lihat cuaca", "#0A84FF",
                v -> aksiBawaan("Cuaca")));
        daftar.addView(kartuHariIni("🎵  MUSIK", "Tidak Diputar",
                "Ketuk buat buka Musik", "#FC3C44",
                v -> aksiBawaan("Musik")));
        daftar.addView(kartuHariIni("💾  PENYIMPANAN", penyimpananBebas(),
                "bebas dari " + penyimpananTotal(), "#64D2FF", null));
        daftar.addView(kartuHariIni("📱  APLIKASI",
                String.valueOf(semuaApps.size()),
                "terpasang di HP ini", "#BF5AF2",
                v -> {
                    sembunyiPanelHariIni();
                    tampilPanelCari();
                }));

        ScrollView gulir = new ScrollView(this);
        gulir.addView(daftar);
        kolom.addView(gulir, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        lapisan.addView(kolom, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        return lapisan;
    }

    private String sapaan() {
        int jam = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        if (jam < 11) return "Selamat Pagi";
        if (jam < 15) return "Selamat Siang";
        if (jam < 19) return "Selamat Sore";
        return "Selamat Malam";
    }

    private LinearLayout kartuHariIni(String atas, String tengah, String bawah,
                                      String warna, View.OnClickListener aksi) {
        LinearLayout kartu = new LinearLayout(this);
        kartu.setOrientation(LinearLayout.VERTICAL);
        kartu.setPadding(dp(20), dp(18), dp(20), dp(18));
        kartu.setBackground(kaca(dp(28)));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(6), 0, dp(6));
        kartu.setLayoutParams(lp);
        if (aksi != null) kartu.setOnClickListener(aksi);

        TextView teksAtas = new TextView(this);
        teksAtas.setText(atas);
        teksAtas.setTextColor(Color.parseColor(warna));
        teksAtas.setTextSize(13);
        teksAtas.setTypeface(Typeface.DEFAULT_BOLD);
        kartu.addView(teksAtas);

        TextView teksTengah = new TextView(this);
        teksTengah.setText(tengah);
        teksTengah.setTextColor(Color.WHITE);
        teksTengah.setTextSize(30);
        teksTengah.setTypeface(Typeface.DEFAULT_BOLD);
        teksTengah.setPadding(0, dp(6), 0, dp(4));
        kartu.addView(teksTengah);

        TextView teksBawah = new TextView(this);
        teksBawah.setText(bawah);
        teksBawah.setTextColor(Color.parseColor("#D6DCFF"));
        teksBawah.setTextSize(14);
        kartu.addView(teksBawah);

        return kartu;
    }

    private void tampilPanelHariIni() {
        panelHariIni.setVisibility(View.VISIBLE);
        panelHariIni.setAlpha(0f);
        panelHariIni.setTranslationX(-dp(80));
        panelHariIni.animate().alpha(1f).translationX(0f)
                .setDuration(320)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    private void sembunyiPanelHariIni() {
        panelHariIni.animate().alpha(0f).translationX(-dp(80))
                .setDuration(220)
                .withEndAction(() -> panelHariIni.setVisibility(View.GONE))
                .start();
    }

    // ---------- Mode edit (ikon goyang) ----------

    private void masukModeEdit() {
        if (modeEdit) return;
        modeEdit = true;
        tombolSelesai.setVisibility(View.VISIBLE);
        for (int i = 0; i < semuaIkon.size(); i++) {
            goyang(semuaIkon.get(i), i % 2 == 0);
        }
        Toast.makeText(this, "Mode edit bung, pencet Selesai kalo udah",
                Toast.LENGTH_SHORT).show();
    }

    private void goyang(View ikon, boolean keKanan) {
        if (!modeEdit) {
            ikon.setRotation(0f);
            return;
        }
        ikon.animate()
                .rotation(keKanan ? 2.2f : -2.2f)
                .setDuration(130)
                .withEndAction(() -> goyang(ikon, !keKanan))
                .start();
    }

    private void kembaliTampilanAsli() {
        try {
            startActivity(new Intent(Settings.ACTION_HOME_SETTINGS));
            Toast.makeText(this,
                    "Pilih tampilan asli HP lu di sini bung",
                    Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            startActivity(new Intent(Settings.ACTION_SETTINGS));
        }
    }

    // ---------- Aplikasi bawaan iPhone ----------

    private LinearLayout buatIkonBawaan(String nama, String emoji,
                                        String warna, boolean diDock) {
        LinearLayout kotak = new LinearLayout(this);
        kotak.setOrientation(LinearLayout.VERTICAL);
        kotak.setGravity(Gravity.CENTER_HORIZONTAL);
        kotak.setPadding(dp(6), dp(8), dp(6), dp(8));

        TextView ikon = new TextView(this);
        
        ikon.setBackground(new IkonIOS(nama));
        if (nama.equals("iTama")) {
            ikon.setText("");
            ikon.setBackgroundResource(R.drawable.ic_launcher);
        }
        kotak.addView(ikon, new LinearLayout.LayoutParams(dp(60), dp(60)));

        if (!diDock) {
            TextView label = new TextView(this);
            label.setText(nama);
            label.setTextColor(Color.WHITE);
            label.setTextSize(11);
            label.setGravity(Gravity.CENTER);
            label.setMaxLines(1);
            label.setPadding(0, dp(5), 0, 0);
            kotak.addView(label);

            GridLayout.LayoutParams p = new GridLayout.LayoutParams();
            p.width = 0;
            p.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            kotak.setLayoutParams(p);
        }

        kotak.setOnClickListener(v -> {
            if (modeEdit) { menuHapus(nama, kotak); return; }
            v.animate().scaleX(0.82f).scaleY(0.82f).setDuration(90)
                    .withEndAction(() -> v.animate()
                            .scaleX(1f).scaleY(1f).setDuration(160).start())
                    .start();
            v.postDelayed(() -> aksiBawaan(nama), 170);
        });
        kotak.setOnLongClickListener(v -> {
            masukModeEdit();
            return true;
        });
        if (getSharedPreferences("itama", MODE_PRIVATE)
                .getStringSet("tersembunyi", new java.util.HashSet<>())
                .contains(nama)) {
            kotak.setVisibility(android.view.View.GONE);
        }
        semuaIkon.add(kotak);
        return kotak;
    }
private void menuHapus(String nama, android.view.View kotak) {
    new android.app.AlertDialog.Builder(this)
        .setTitle(nama)
        .setItems(new String[]{"Hapus dari layar utama", "Batal"}, (d, pilih) -> {
            if (pilih == 0) {
                kotak.setVisibility(android.view.View.GONE);
                android.content.SharedPreferences sp =
                    getSharedPreferences("itama", MODE_PRIVATE);
                java.util.Set<String> tersembunyi =
                    new java.util.HashSet<>(sp.getStringSet("tersembunyi", new java.util.HashSet<>()));
                tersembunyi.add(nama);
                sp.edit().putStringSet("tersembunyi", tersembunyi).apply();
            }
        })
        .show();
}
    private void aksiBawaan(String nama) {
        switch (nama) {
            case "Telepon":
                startActivity(new Intent(this, PhoneActivity.class));
                break;
            case "Safari":
                startActivity(new Intent(this, SafariActivity.class));
                break;
            case "Pesan":
                bukaIntent(Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_MESSAGING), "Pesan");
                break;
            case "Musik":
                startActivity(new Intent(this, MusicActivity.class));
                break;
            case "Pengaturan":
                startActivity(new Intent(this, SettingsActivity.class));
                break;
            case "iTama":
                startActivity(new Intent(this, HubActivity.class));
                break;
            case "Kamera":
                startActivity(new Intent(this, CameraActivity.class));
                break;
            case "Foto":
                startActivity(new Intent(this, PhotosActivity.class));
                break;
            case "Jam":
                startActivity(new Intent(this, ClockActivity.class));
                break;
            case "Cuaca":
                startActivity(new Intent(this, WeatherActivity.class));
                break;
            case "Kalkulator":
                startActivity(new Intent(this, CalculatorActivity.class));
                break;
            case "Catatan":
                startActivity(new Intent(this, NotesActivity.class));
                break;
             case "Pengingat":
                startActivity(new Intent(this, RemindersActivity.class));
                break;
            case "Kalender":
                startActivity(new Intent(this, CalendarActivity.class));
                break;
            case "Peta":
                startActivity(new Intent(this, MapsActivity.class));
                break;
            case "Mail":
                startActivity(new Intent(this, MailActivity.class));
                break;
            case "File":
                startActivity(new Intent(this, FilesActivity.class));
                break;
            case "Kesehatan":
                startActivity(new Intent(this, HealthActivity.class));
                break;
        }
    }

    private void bukaIntent(Intent intent, String nama) {
        try {
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, nama + " nggak ketemu bung",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private boolean bukaPaket(String paket) {
        Intent buka = getPackageManager().getLaunchIntentForPackage(paket);
        if (buka != null) {
            startActivity(buka);
            return true;
        }
        return false;
    }

    // ---------- App Store (isi Play Store) ----------

    private LinearLayout buatIkonToko() {
        LinearLayout kotak = new LinearLayout(this);
        kotak.setOrientation(LinearLayout.VERTICAL);
        kotak.setGravity(Gravity.CENTER_HORIZONTAL);
        kotak.setPadding(dp(6), dp(8), dp(6), dp(8));

        TextView ikon = new TextView(this);
        ikon.setBackground(new IkonIOS("Toko"));
        kotak.addView(ikon, new LinearLayout.LayoutParams(dp(60), dp(60)));

        TextView label = new TextView(this);
        label.setText("Toko");
        label.setTextColor(Color.WHITE);
        label.setTextSize(11);
        label.setGravity(Gravity.CENTER);
        label.setPadding(0, dp(5), 0, 0);
        kotak.addView(label);

        kotak.setOnClickListener(v -> {
            if (!modeEdit) tampilPanelToko();
        });
        kotak.setOnLongClickListener(v -> {
            masukModeEdit();
            return true;
        });

        GridLayout.LayoutParams p = new GridLayout.LayoutParams();
        p.width = 0;
        p.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
        kotak.setLayoutParams(p);

        semuaIkon.add(kotak);
        return kotak;
    }

    private FrameLayout buatPanelToko() {
        FrameLayout lapisan = new FrameLayout(this);
        lapisan.setBackgroundColor(Color.WHITE);

        LinearLayout kolom = new LinearLayout(this);
        kolom.setOrientation(LinearLayout.VERTICAL);
        kolom.setPadding(dp(22), dp(54), dp(22), dp(30));

        LinearLayout barisAtas = new LinearLayout(this);
        barisAtas.setOrientation(LinearLayout.HORIZONTAL);
        barisAtas.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout judulKolom = new LinearLayout(this);
        judulKolom.setOrientation(LinearLayout.VERTICAL);
        judulKolom.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView hariIni = new TextView(this);
        hariIni.setText(new SimpleDateFormat("EEEE, d MMMM",
                new Locale("id", "ID")).format(new Date()).toUpperCase());
        hariIni.setTextColor(Color.parseColor("#8E8E93"));
        hariIni.setTextSize(12);
        hariIni.setTypeface(Typeface.DEFAULT_BOLD);
        judulKolom.addView(hariIni);
        TextView judul = new TextView(this);
        judul.setText("Hari Ini");
        judul.setTextColor(Color.BLACK);
        judul.setTextSize(34);
        judul.setTypeface(Typeface.DEFAULT_BOLD);
        judulKolom.addView(judul);
        barisAtas.addView(judulKolom);

        TextView tutup = new TextView(this);
        tutup.setText("✕");
        tutup.setTextColor(Color.parseColor("#007AFF"));
        tutup.setTextSize(20);
        tutup.setGravity(Gravity.CENTER);
        tutup.setOnClickListener(v -> sembunyiPanelToko());
        barisAtas.addView(tutup, new LinearLayout.LayoutParams(dp(44), dp(44)));
        kolom.addView(barisAtas);

        EditText cariToko = new EditText(this);
        cariToko.setHint("🔍  Cari aplikasi");
        cariToko.setHintTextColor(Color.parseColor("#8E8E93"));
        cariToko.setTextColor(Color.BLACK);
        cariToko.setTextSize(16);
        cariToko.setSingleLine(true);
        cariToko.setPadding(dp(18), dp(13), dp(18), dp(13));
        GradientDrawable bgCari = new GradientDrawable();
        bgCari.setCornerRadius(dp(14));
        bgCari.setColor(Color.parseColor("#F2F2F7"));
        cariToko.setBackground(bgCari);
        LinearLayout.LayoutParams cariLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        cariLp.setMargins(0, dp(18), 0, dp(6));
        cariToko.setLayoutParams(cariLp);
        cariToko.setOnEditorActionListener((v, aksi, event) -> {
            String kata = cariToko.getText().toString().trim();
            if (!kata.isEmpty()) {
                bukaPlayStoreCari(kata);
            }
            return true;
        });
        kolom.addView(cariToko);

        LinearLayout daftar = new LinearLayout(this);
        daftar.setOrientation(LinearLayout.VERTICAL);

        LinearLayout unggulan = new LinearLayout(this);
        unggulan.setOrientation(LinearLayout.VERTICAL);
        unggulan.setPadding(dp(22), dp(22), dp(22), dp(22));
        GradientDrawable bgUnggulan = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{Color.parseColor("#5E5CE6"),
                        Color.parseColor("#BF5AF2")});
        bgUnggulan.setCornerRadius(dp(24));
        unggulan.setBackground(bgUnggulan);
        LinearLayout.LayoutParams unggulanLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        unggulanLp.setMargins(0, dp(14), 0, dp(20));
        unggulan.setLayoutParams(unggulanLp);

        TextView labelUnggulan = new TextView(this);
        labelUnggulan.setText("APLIKASI PILIHAN");
        labelUnggulan.setTextColor(Color.argb(200, 255, 255, 255));
        labelUnggulan.setTextSize(12);
        labelUnggulan.setTypeface(Typeface.DEFAULT_BOLD);
        unggulan.addView(labelUnggulan);

        TextView judulUnggulan = new TextView(this);
        judulUnggulan.setText("Yang lagi rame\nminggu ini");
        judulUnggulan.setTextColor(Color.WHITE);
        judulUnggulan.setTextSize(28);
        judulUnggulan.setTypeface(Typeface.DEFAULT_BOLD);
        judulUnggulan.setPadding(0, dp(8), 0, dp(8));
        unggulan.addView(judulUnggulan);

        TextView isiUnggulan = new TextView(this);
        isiUnggulan.setText("Pencet DAPATKAN, unduhnya lewat Play Store.");
        isiUnggulan.setTextColor(Color.argb(220, 255, 255, 255));
        isiUnggulan.setTextSize(14);
        unggulan.addView(isiUnggulan);
        daftar.addView(unggulan);

        TextView judulDaftar = new TextView(this);
        judulDaftar.setText("Populer Sekarang");
        judulDaftar.setTextColor(Color.BLACK);
        judulDaftar.setTextSize(22);
        judulDaftar.setTypeface(Typeface.DEFAULT_BOLD);
        judulDaftar.setPadding(0, 0, 0, dp(10));
        daftar.addView(judulDaftar);

        daftar.addView(barisToko("💬", "WhatsApp Messenger",
                "Pesan dan panggilan", "com.whatsapp"));
        daftar.addView(barisToko("📸", "Instagram",
                "Foto dan video", "com.instagram.android"));
        daftar.addView(barisToko("🎵", "TikTok",
                "Video pendek", "com.zhiliaoapp.musically"));
        daftar.addView(barisToko("▶️", "YouTube",
                "Video dan musik", "com.google.android.youtube"));
        daftar.addView(barisToko("🎧", "Spotify",
                "Musik dan podcast", "com.spotify.music"));
        daftar.addView(barisToko("✈️", "Telegram",
                "Pesan cepat dan aman", "org.telegram.messenger"));
        daftar.addView(barisToko("🛍️", "Shopee",
                "Belanja online", "com.shopee.id"));
        daftar.addView(barisToko("🛒", "Tokopedia",
                "Belanja online", "com.tokopedia.tkpd"));
        daftar.addView(barisToko("🛵", "Gojek",
                "Transportasi dan makanan", "com.gojek.app"));
        daftar.addView(barisToko("🚗", "Grab",
                "Transportasi dan makanan", "com.grabtaxi.passenger"));
        daftar.addView(barisToko("🎬", "Netflix",
                "Film dan serial", "com.netflix.mediaclient"));
        daftar.addView(barisToko("👍", "Facebook",
                "Media sosial", "com.facebook.katana"));

        ScrollView gulir = new ScrollView(this);
        gulir.addView(daftar);
        kolom.addView(gulir, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        LinearLayout tabBar = new LinearLayout(this);
        tabBar.setOrientation(LinearLayout.HORIZONTAL);
        tabBar.setGravity(Gravity.CENTER);
        tabBar.setPadding(0, dp(12), 0, 0);
        tabBar.addView(tabToko("📅", "Hari Ini", true));
        tabBar.addView(tabToko("🎮", "Game", false));
        tabBar.addView(tabToko("📱", "App", false));
        tabBar.addView(tabToko("🕹️", "Arcade", false));
        tabBar.addView(tabToko("🔍", "Cari", false));
        kolom.addView(tabBar);

        lapisan.addView(kolom, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        return lapisan;
    }

    private LinearLayout barisToko(String emoji, String nama,
                                   String keterangan, String paket) {
        LinearLayout baris = new LinearLayout(this);
        baris.setOrientation(LinearLayout.HORIZONTAL);
        baris.setGravity(Gravity.CENTER_VERTICAL);
        baris.setPadding(0, dp(10), 0, dp(10));

        TextView ikon = new TextView(this);
        ikon.setText(emoji);
        ikon.setTextSize(26);
        ikon.setGravity(Gravity.CENTER);
        GradientDrawable bgIkon = new GradientDrawable();
        bgIkon.setCornerRadius(dp(14));
        bgIkon.setColor(Color.parseColor("#F2F2F7"));
        ikon.setBackground(bgIkon);
        baris.addView(ikon, new LinearLayout.LayoutParams(dp(58), dp(58)));

        LinearLayout teks = new LinearLayout(this);
        teks.setOrientation(LinearLayout.VERTICAL);
        teks.setPadding(dp(14), 0, dp(10), 0);
        teks.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView namaTeks = new TextView(this);
        namaTeks.setText(nama);
        namaTeks.setTextColor(Color.BLACK);
        namaTeks.setTextSize(16);
        namaTeks.setTypeface(Typeface.DEFAULT_BOLD);
        namaTeks.setMaxLines(1);
        teks.addView(namaTeks);
        TextView keteranganTeks = new TextView(this);
        keteranganTeks.setText(keterangan);
        keteranganTeks.setTextColor(Color.parseColor("#8E8E93"));
        keteranganTeks.setTextSize(13);
        keteranganTeks.setMaxLines(1);
        teks.addView(keteranganTeks);
        baris.addView(teks);

        boolean sudahAda = false;
        try {
            getPackageManager().getPackageInfo(paket, 0);
            sudahAda = true;
        } catch (Exception e) {
        }

        TextView tombol = new TextView(this);
        tombol.setText(sudahAda ? "BUKA" : "DAPATKAN");
        tombol.setTextColor(Color.parseColor("#007AFF"));
        tombol.setTextSize(13);
        tombol.setTypeface(Typeface.DEFAULT_BOLD);
        tombol.setGravity(Gravity.CENTER);
        tombol.setPadding(dp(18), dp(8), dp(18), dp(8));
        GradientDrawable bgTombol = new GradientDrawable();
        bgTombol.setCornerRadius(dp(18));
        bgTombol.setColor(Color.parseColor("#F2F2F7"));
        tombol.setBackground(bgTombol);
        final boolean bukaSaja = sudahAda;
        tombol.setOnClickListener(v -> {
            if (bukaSaja) {
                bukaPaket(paket);
            } else {
                bukaPlayStore(paket);
            }
        });
        baris.addView(tombol);

        return baris;
    }

    private LinearLayout tabToko(String emoji, String nama, boolean aktif) {
        LinearLayout tab = new LinearLayout(this);
        tab.setOrientation(LinearLayout.VERTICAL);
        tab.setGravity(Gravity.CENTER_HORIZONTAL);
        tab.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView ikon = new TextView(this);
        ikon.setText(emoji);
        ikon.setTextSize(22);
        ikon.setGravity(Gravity.CENTER);
        tab.addView(ikon);

        TextView label = new TextView(this);
        label.setText(nama);
        label.setTextSize(11);
        label.setGravity(Gravity.CENTER);
        label.setTextColor(aktif
                ? Color.parseColor("#007AFF")
                : Color.parseColor("#8E8E93"));
        tab.addView(label);

        return tab;
    }

    private void bukaPlayStore(String paket) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW,
                    Uri.parse("market://details?id=" + paket)));
        } catch (Exception e) {
            startActivity(new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/apps/details?id="
                            + paket)));
        }
    }

    private void bukaPlayStoreCari(String kata) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW,
                    Uri.parse("market://search?q=" + Uri.encode(kata))));
        } catch (Exception e) {
            startActivity(new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/search?q="
                            + Uri.encode(kata))));
        }
    }

    private void tampilPanelToko() {
        panelToko.setVisibility(View.VISIBLE);
        panelToko.setAlpha(0f);
        panelToko.setScaleX(0.94f);
        panelToko.setScaleY(0.94f);
        panelToko.animate().alpha(1f).scaleX(1f).scaleY(1f)
                .setDuration(300)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    private void sembunyiPanelToko() {
        panelToko.animate().alpha(0f).setDuration(200)
                .withEndAction(() -> panelToko.setVisibility(View.GONE))
                .start();
    }

    // ---------- Folder ----------

    private LinearLayout buatIkonFolder(String nama, String emoji, String kelompok) {
        LinearLayout kotak = new LinearLayout(this);
        kotak.setOrientation(LinearLayout.VERTICAL);
        kotak.setGravity(Gravity.CENTER_HORIZONTAL);
        kotak.setPadding(dp(6), dp(8), dp(6), dp(8));

        TextView ikon = new TextView(this);
        ikon.setBackground(new IkonIOS("Folder"));
        kotak.addView(ikon, new LinearLayout.LayoutParams(dp(60), dp(60)));

        TextView label = new TextView(this);
        label.setText(nama);
        label.setTextColor(Color.WHITE);
        label.setTextSize(11);
        label.setGravity(Gravity.CENTER);
        label.setPadding(0, dp(5), 0, 0);
        kotak.addView(label);

        kotak.setOnClickListener(v -> {
            if (!modeEdit) tampilFolder(nama, kelompok);
        });
        kotak.setOnLongClickListener(v -> {
            masukModeEdit();
            return true;
        });

        GridLayout.LayoutParams p = new GridLayout.LayoutParams();
        p.width = 0;
        p.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
        kotak.setLayoutParams(p);

        semuaIkon.add(kotak);
        return kotak;
    }

    private FrameLayout buatPanelFolder() {
        FrameLayout lapisan = new FrameLayout(this);
        lapisan.setBackgroundColor(Color.argb(150, 0, 0, 0));
        lapisan.setOnClickListener(v -> sembunyiFolder());

        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(24), dp(24), dp(24), dp(24));
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(36));
        bg.setColor(Color.argb(225, 40, 42, 58));
        bg.setStroke(dp(1), Color.argb(110, 255, 255, 255));
        panel.setBackground(bg);
        panel.setOnClickListener(v -> { });

        judulFolder = new TextView(this);
        judulFolder.setText("Folder");
        judulFolder.setTextColor(Color.WHITE);
        judulFolder.setTextSize(22);
        judulFolder.setTypeface(Typeface.DEFAULT_BOLD);
        judulFolder.setPadding(dp(4), 0, 0, dp(16));
        panel.addView(judulFolder);

        daftarFolder = new LinearLayout(this);
        daftarFolder.setOrientation(LinearLayout.VERTICAL);

        ScrollView gulir = new ScrollView(this);
        gulir.addView(daftarFolder);
        panel.addView(gulir, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(420)));

        FrameLayout.LayoutParams panelParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        panelParams.gravity = Gravity.CENTER;
        panelParams.setMargins(dp(28), 0, dp(28), 0);
        lapisan.addView(panel, panelParams);

        return lapisan;
    }

    private void tampilFolder(String nama, String kelompok) {
        judulFolder.setText(nama);
        daftarFolder.removeAllViews();
        int isi = 0;
        for (ResolveInfo app : semuaApps) {
            if (kategori(app).equals(kelompok)) {
                daftarFolder.addView(barisAplikasi(app));
                isi++;
            }
        }
        if (isi == 0) {
            daftarFolder.addView(teksKosong("Folder kosong bung"));
        }
        panelFolder.setVisibility(View.VISIBLE);
        panelFolder.setAlpha(0f);
        panelFolder.setScaleX(0.92f);
        panelFolder.setScaleY(0.92f);
        panelFolder.animate().alpha(1f).scaleX(1f).scaleY(1f)
                .setDuration(260)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    private void sembunyiFolder() {
        panelFolder.animate().alpha(0f).setDuration(180)
                .withEndAction(() -> panelFolder.setVisibility(View.GONE))
                .start();
    }

    // ---------- AssistiveTouch ----------

    private TextView buatTombolBantu() {
        TextView tombol = new TextView(this);
        tombol.setText("◎");
        tombol.setTextColor(Color.argb(200, 255, 255, 255));
        tombol.setTextSize(30);
        tombol.setGravity(Gravity.CENTER);
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(Color.argb(110, 90, 90, 95));
        bg.setStroke(dp(1), Color.argb(70, 255, 255, 255));
        tombol.setBackground(bg);
        tombol.setElevation(dp(10));
        FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(dp(56), dp(56));
        p.gravity = Gravity.CENTER_VERTICAL | Gravity.END;
        p.setMargins(0, 0, dp(8), 0);
        tombol.setLayoutParams(p);
        tombol.setOnTouchListener(new View.OnTouchListener() {
            private float awalX, awalY, tombolX, tombolY;
            private boolean bergerak;
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        awalX = event.getRawX(); awalY = event.getRawY();
                        tombolX = v.getX(); tombolY = v.getY();
                        bergerak = false;
                        bg.setColor(Color.argb(220, 40, 40, 42));
                        tombol.setTextColor(Color.WHITE);
                        tombol.setTextSize(40);
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        float dx = event.getRawX() - awalX;
                        float dy = event.getRawY() - awalY;
                        if (Math.abs(dx) > dp(8) || Math.abs(dy) > dp(8)) bergerak = true;
                        v.setX(tombolX + dx); v.setY(tombolY + dy);
                        return true;
                    case MotionEvent.ACTION_UP:
                        bg.setColor(Color.argb(110, 90, 90, 95));
                        tombol.setTextColor(Color.argb(200, 255, 255, 255));
                        tombol.setTextSize(30);
                        View induk = (View) v.getParent();
                        float kanan = induk.getWidth() - v.getWidth() - dp(8);
                        v.animate().x(v.getX() < induk.getWidth() / 2f ? dp(8) : kanan)
                                .setDuration(220)
                                .setInterpolator(new DecelerateInterpolator()).start();
                        if (!bergerak) tampilPanelBantu();
                        return true;
                }
                return false;
            }
        });
        return tombol;
    }

    private FrameLayout buatPanelBantu() {
        FrameLayout lapisan = new FrameLayout(this);
        lapisan.setBackgroundColor(Color.argb(60, 0, 0, 0));
        lapisan.setOnClickListener(v -> sembunyiPanelBantu());
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(16), dp(24), dp(16), dp(16));
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(30));
        bg.setColor(Color.argb(238, 43, 39, 37));
        panel.setBackground(bg);
        panel.setOnClickListener(v -> { });
        gambarHalamanBantu(panel, 0);
        FrameLayout.LayoutParams panelParams = new FrameLayout.LayoutParams(
                dp(340), ViewGroup.LayoutParams.WRAP_CONTENT);
        panelParams.gravity = Gravity.CENTER;
        lapisan.addView(panel, panelParams);
        return lapisan;
    }

    private boolean sedangHening() {
        AudioManager s = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        return s != null && s.getRingerMode() != AudioManager.RINGER_MODE_NORMAL;
    }

    private void gambarHalamanBantu(LinearLayout panel, int halaman) {
        panel.removeAllViews();
        boolean hening = sedangHening();
        String namaBisukan = hening ? "Bunyikan" : "Bisukan";
        int warnaBisukan = hening ? Color.parseColor("#64B5F6") : Color.WHITE;
        int ikonBisukan = hening ? android.R.drawable.ic_lock_silent_mode_off
                : android.R.drawable.ic_lock_silent_mode;
        if (halaman == 0) {
            LinearLayout b1 = barisBantu();
            b1.addView(itemBantu(android.R.drawable.ic_popup_reminder,
                    "Pusat\nNotifikasi", Color.WHITE, v -> {
                        sembunyiPanelBantu(); bukaNotifikasi(); }));
            b1.addView(itemBantu(ikonBisukan, namaBisukan, warnaBisukan,
                    v -> { bisukan(); gambarHalamanBantu(panel, 0); }));
            panel.addView(b1);
            LinearLayout b2 = barisBantu();
            b2.addView(itemBantu(android.R.drawable.btn_star_big_on,
                    "Kustom", Color.WHITE, v -> {
                        sembunyiPanelBantu();
                        startActivity(new Intent(this, SettingsActivity.class)); }));
            b2.addView(itemBantu(android.R.drawable.ic_dialog_dialer,
                    "Perangkat", Color.WHITE, v -> gambarHalamanBantu(panel, 1)));
            panel.addView(b2);
            LinearLayout b3 = barisBantu();
            b3.addView(itemBantu(android.R.drawable.ic_menu_compass,
                    "Gerakan", Color.WHITE, v -> {
                        sembunyiPanelBantu(); tampilPanelCari(); }));
            b3.addView(itemBantu(android.R.drawable.ic_menu_myplaces,
                    "Beranda", Color.WHITE, v -> sembunyiPanelBantu()));
            b3.addView(itemBantu(android.R.drawable.ic_menu_preferences,
                    "Pusat\nKontrol", Color.WHITE, v -> {
                        sembunyiPanelBantu(); tampilPanelKontrol(); }));
            panel.addView(b3);
        } else if (halaman == 1) {
            LinearLayout b1 = barisBantu();
            b1.addView(itemBantu(android.R.drawable.ic_lock_lock,
                    "Kunci\nLayar", Color.WHITE, v -> {
                        sembunyiPanelBantu(); tampilPanelKunci(); }));
            b1.addView(itemBantu(android.R.drawable.ic_menu_rotate,
                    "Putar\nLayar", Color.WHITE, v -> {
                        sembunyiPanelBantu();
                        startActivity(new Intent(Settings.ACTION_DISPLAY_SETTINGS)); }));
            panel.addView(b1);
            LinearLayout b2 = barisBantu();
            b2.addView(itemBantu(android.R.drawable.ic_lock_silent_mode_off,
                    "Volume\nNaik", Color.WHITE, v -> ubahVolume(true)));
            b2.addView(itemBantu(android.R.drawable.ic_media_previous,
                    "", Color.WHITE, v -> gambarHalamanBantu(panel, 0)));
            b2.addView(itemBantu(ikonBisukan, namaBisukan, warnaBisukan,
                    v -> { bisukan(); gambarHalamanBantu(panel, 1); }));
            panel.addView(b2);
            LinearLayout b3 = barisBantu();
            b3.addView(itemBantu(android.R.drawable.ic_lock_silent_mode,
                    "Volume\nTurun", Color.WHITE, v -> ubahVolume(false)));
            b3.addView(itemBantu(android.R.drawable.ic_menu_more,
                    "Lainnya", Color.WHITE, v -> gambarHalamanBantu(panel, 2)));
            panel.addView(b3);
        } else {
            LinearLayout b1 = barisBantu();
            b1.addView(itemBantu(android.R.drawable.ic_menu_gallery,
                    "Pengalih\nApp", Color.WHITE, v -> {
                        sembunyiPanelBantu(); tampilPanelCari(); }));
            b1.addView(itemBantu(android.R.drawable.ic_menu_camera,
                    "Tangkapan\nLayar", Color.WHITE, v ->
                        Toast.makeText(this, "Belum bisa bung", Toast.LENGTH_SHORT).show()));
            panel.addView(b1);
            LinearLayout b2 = barisBantu();
            b2.addView(itemBantu(android.R.drawable.ic_dialog_alert,
                    "SOS", Color.WHITE, v ->
                        Toast.makeText(this, "Belum bisa bung", Toast.LENGTH_SHORT).show()));
            b2.addView(itemBantu(android.R.drawable.ic_media_previous,
                    "", Color.WHITE, v -> gambarHalamanBantu(panel, 1)));
            b2.addView(itemBantu(android.R.drawable.ic_menu_recent_history,
                    "Guncang", Color.WHITE, v ->
                        Toast.makeText(this, "Belum bisa bung", Toast.LENGTH_SHORT).show()));
            panel.addView(b2);
            LinearLayout b3 = barisBantu();
            b3.addView(itemBantu(android.R.drawable.ic_menu_revert,
                    "Mulai\nUlang", Color.WHITE, v ->
                        Toast.makeText(this, "Belum bisa bung", Toast.LENGTH_SHORT).show()));
            b3.addView(itemBantu(android.R.drawable.ic_menu_manage,
                    "Pintasan\nAksesibilitas", Color.WHITE, v -> {
                        sembunyiPanelBantu();
                        startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)); }));
            b3.addView(itemBantu(android.R.drawable.ic_menu_edit,
                    "Keterjangkauan", Color.WHITE, v -> {
                        sembunyiPanelBantu();
                        startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)); }));
            panel.addView(b3);
        }
    }

    private LinearLayout barisBantu() {
        LinearLayout baris = new LinearLayout(this);
        baris.setOrientation(LinearLayout.HORIZONTAL);
        baris.setGravity(Gravity.CENTER);
        baris.setPadding(0, dp(4), 0, dp(12));
        return baris;
    }

    private LinearLayout itemBantu(int ikon, String nama, int warna,
                                   View.OnClickListener aksi) {
        LinearLayout kotak = new LinearLayout(this);
        kotak.setOrientation(LinearLayout.VERTICAL);
        kotak.setGravity(Gravity.CENTER_HORIZONTAL);
        kotak.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        kotak.setOnClickListener(aksi);
        ImageView i = new ImageView(this);
        i.setImageResource(ikon);
        i.setColorFilter(warna);
        kotak.addView(i, new LinearLayout.LayoutParams(dp(40), dp(40)));
        TextView n = new TextView(this);
        n.setText(nama); n.setTextSize(13);
        n.setTextColor(warna); n.setGravity(Gravity.CENTER);
        n.setPadding(0, dp(3), 0, 0);
        kotak.addView(n);
        return kotak;
    }

    private void bisukan() {
        AudioManager suara = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        if (suara == null) return;
        try {
            if (suara.getRingerMode() == AudioManager.RINGER_MODE_NORMAL) {
                suara.setRingerMode(AudioManager.RINGER_MODE_VIBRATE);
                Toast.makeText(this, "Mode Hening Aktif", Toast.LENGTH_SHORT).show();
            } else {
                suara.setRingerMode(AudioManager.RINGER_MODE_NORMAL);
                Toast.makeText(this, "Mode Hening Mati", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            startActivity(new Intent(Settings.ACTION_SOUND_SETTINGS));
        }
    }

    private void ubahVolume(boolean naik) {
        AudioManager suara = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        if (suara == null) return;
        suara.adjustStreamVolume(AudioManager.STREAM_MUSIC,
                naik ? AudioManager.ADJUST_RAISE : AudioManager.ADJUST_LOWER,
                AudioManager.FLAG_SHOW_UI);
    }

    private void bukaNotifikasi() {
        try {
            Object sb = getSystemService("statusbar");
            Class.forName("android.app.StatusBarManager")
                    .getMethod("expandNotificationsPanel").invoke(sb);
        } catch (Exception e) {
            Toast.makeText(this, "Geser dari atas buat notifikasi bung",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void tampilPanelBantu() {
        panelBantu.setVisibility(View.VISIBLE);
        panelBantu.setAlpha(0f);
        panelBantu.setScaleX(0.9f);
        panelBantu.setScaleY(0.9f);
        panelBantu.animate().alpha(1f).scaleX(1f).scaleY(1f)
                .setDuration(240)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    private void sembunyiPanelBantu() {
        panelBantu.animate().alpha(0f).setDuration(180)
                .withEndAction(() -> panelBantu.setVisibility(View.GONE))
                .start();
    }
    
    // ---------- Layar Kunci gaya iPhone + Face ID ----------

    private boolean adaPin() {
        return prefs.getString("pin_kunci", "").length() == 6;
    }

    private boolean faceIdNyala() {
        return adaPin() && prefs.getBoolean("face_id_aktif", false);
    }

    private FrameLayout buatPanelKunci() {
        FrameLayout lapisan = new FrameLayout(this);
        lapisan.setBackgroundColor(Color.parseColor("#10182E"));

        String wallpaper = prefs.getString("wallpaper_uri", null);
        if (wallpaper != null) {
            ImageView latar = new ImageView(this);
            latar.setScaleType(ImageView.ScaleType.CENTER_CROP);
            try {
                latar.setImageURI(Uri.parse(wallpaper));
                lapisan.addView(latar, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT));
            } catch (Exception e) {
            }
        }

        View gelap = new View(this);
        gelap.setBackgroundColor(Color.argb(70, 0, 0, 0));
        lapisan.addView(gelap, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout kolom = new LinearLayout(this);
        kolom.setOrientation(LinearLayout.VERTICAL);
        kolom.setGravity(Gravity.CENTER_HORIZONTAL);
        kolom.setPadding(dp(24), dp(16), dp(24), dp(24));

        LinearLayout statusBar = new LinearLayout(this);
        statusBar.setOrientation(LinearLayout.HORIZONTAL);
        TextView operator = new TextView(this);
        operator.setText("iTama");
        operator.setTextColor(Color.WHITE);
        operator.setTextSize(14);
        operator.setTypeface(Typeface.DEFAULT_BOLD);
        operator.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        statusBar.addView(operator);
        TextView sinyal = new TextView(this);
        sinyal.setText("");
        IkonStatus ikonStatus = new IkonStatus(wifiNyala(), persenAngka());
        ikonStatus.setBounds(0, 0, dp(118), dp(20));
        sinyal.setCompoundDrawables(ikonStatus, null, null, null);
        sinyal.setTextColor(Color.WHITE);
        sinyal.setTextSize(13);
        sinyal.setTypeface(Typeface.DEFAULT_BOLD);
        statusBar.addView(sinyal);
        kolom.addView(statusBar);

        ikonKunci = new TextView(this);
        ikonKunci.setText("🔓");
        ikonKunci.setTextSize(24);
        ikonKunci.setGravity(Gravity.CENTER);
        ikonKunci.setPadding(0, dp(36), 0, 0);
        kolom.addView(ikonKunci);

        TextView tanggal = new TextView(this);
        tanggal.setTextColor(Color.WHITE);
        tanggal.setTextSize(20);
        tanggal.setTypeface(Typeface.DEFAULT_BOLD);
        tanggal.setGravity(Gravity.CENTER);
        tanggal.setPadding(0, dp(14), 0, 0);
        kolom.addView(tanggal);

        TextView jam = new TextView(this);
        jam.setTextColor(Color.argb(225, 255, 255, 255));
        jam.setTextSize(98);
        jam.setTypeface(Typeface.DEFAULT_BOLD);
        jam.setGravity(Gravity.CENTER);
        jam.setShadowLayer(dp(18), 0, dp(4), Color.argb(120, 0, 0, 0));
        kolom.addView(jam);
        jamKunci = jam;

        Runnable perbaruiJam = new Runnable() {
            @Override
            public void run() {
                jam.setText(jamSekarang());
                tanggal.setText(new SimpleDateFormat("EEEE, d MMMM",
                        new Locale("id", "ID")).format(new Date()));
                jam.postDelayed(this, 1000);
            }
        };
        perbaruiJam.run();

        LinearLayout barisWidget = new LinearLayout(this);
        barisWidget.setOrientation(LinearLayout.HORIZONTAL);
        barisWidget.setGravity(Gravity.CENTER);
        barisWidget.addView(pilWidgetKunci("🔋", baterai()));
        barisWidget.addView(pilWidgetKunci("📅",
                new SimpleDateFormat("EEE d", new Locale("id", "ID"))
                        .format(new Date())));
        barisWidget.addView(pilWidgetKunci("☀️", "Cuaca"));
        kolom.addView(barisWidget);

        View ruang = new View(this);
        kolom.addView(ruang, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        LinearLayout barisTombol = new LinearLayout(this);
        barisTombol.setOrientation(LinearLayout.HORIZONTAL);
        barisTombol.setGravity(Gravity.CENTER);

        TextView senter = tombolKaca("🔦");
        senter.setTextSize(24);
        senter.setOnClickListener(v -> gantiSenter());
        LinearLayout.LayoutParams senterLp =
                new LinearLayout.LayoutParams(dp(56), dp(56));
        senterLp.setMargins(0, 0, dp(110), 0);
        barisTombol.addView(senter, senterLp);

        TextView kamera = tombolKaca("📷");
        kamera.setTextSize(24);
        kamera.setOnClickListener(v -> aksiBawaan("Kamera"));
        barisTombol.addView(kamera, new LinearLayout.LayoutParams(dp(56), dp(56)));
        kolom.addView(barisTombol);

        View garis = new View(this);
        GradientDrawable bgGaris = new GradientDrawable();
        bgGaris.setCornerRadius(dp(3));
        bgGaris.setColor(Color.WHITE);
        garis.setBackground(bgGaris);
        LinearLayout.LayoutParams garisLp =
                new LinearLayout.LayoutParams(dp(140), dp(5));
        garisLp.gravity = Gravity.CENTER_HORIZONTAL;
        garisLp.setMargins(0, dp(26), 0, 0);
        kolom.addView(garis, garisLp);

        lapisan.addView(kolom, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        panelPin = buatPanelPin();
        lapisan.addView(panelPin, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        lapisan.setOnTouchListener((v, event) -> {
            if (panelPin.getVisibility() == View.VISIBLE) return true;
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                sentuhAwalY = event.getY();
                return true;
            }
            if (event.getAction() == MotionEvent.ACTION_MOVE) {
                float geser = event.getY() - sentuhAwalY;
                if (geser < 0) {
                    lapisan.setTranslationY(geser);
                }
                return true;
            }
            if (event.getAction() == MotionEvent.ACTION_UP) {
                float geser = sentuhAwalY - event.getY();
                if (geser > dp(90)) {
                    if (!adaPin() || faceBerhasil) {
                        sembunyiPanelKunci();
                    } else {
                        lapisan.animate().translationY(0f).setDuration(200).start();
                        tampilPanelPin();
                    }
                } else {
                    lapisan.animate().translationY(0f).setDuration(200).start();
                }
                return true;
            }
            return true;
        });

        return lapisan;
    }

    private LinearLayout buatPanelPin() {
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setGravity(Gravity.CENTER);
        panel.setBackgroundColor(Color.argb(180, 10, 10, 20));
        panel.setVisibility(View.GONE);

        TextView judul = new TextView(this);
        judul.setText("Masukkan Kode Sandi");
        judul.setTextColor(Color.WHITE);
        judul.setTextSize(20);
        judul.setTypeface(Typeface.DEFAULT_BOLD);
        judul.setGravity(Gravity.CENTER);
        panel.addView(judul);

        titikPin = new TextView(this);
        titikPin.setText("○ ○ ○ ○ ○ ○");
        titikPin.setTextColor(Color.WHITE);
        titikPin.setTextSize(22);
        titikPin.setGravity(Gravity.CENTER);
        titikPin.setPadding(0, dp(18), 0, dp(28));
        panel.addView(titikPin);

        String[][] angka = {{"1", "2", "3"}, {"4", "5", "6"},
                {"7", "8", "9"}, {"", "0", "⌫"}};
        for (String[] baris : angka) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER);
            for (String a : baris) {
                TextView tombol = new TextView(this);
                tombol.setText(a);
                tombol.setTextColor(Color.WHITE);
                tombol.setTextSize(30);
                tombol.setGravity(Gravity.CENTER);
                if (!a.isEmpty()) tombol.setBackground(kaca(dp(40)));
                LinearLayout.LayoutParams lp =
                        new LinearLayout.LayoutParams(dp(80), dp(80));
                lp.setMargins(dp(14), dp(8), dp(14), dp(8));
                tombol.setOnClickListener(v -> ketikPin(a));
                row.addView(tombol, lp);
            }
            panel.addView(row);
        }

        TextView batal = new TextView(this);
        batal.setText("Batal");
        batal.setTextColor(Color.WHITE);
        batal.setTextSize(17);
        batal.setGravity(Gravity.CENTER);
        batal.setPadding(0, dp(24), 0, 0);
        batal.setOnClickListener(v -> panel.setVisibility(View.GONE));
        panel.addView(batal);
        return panel;
    }

    private void tampilPanelPin() {
        pinKetik = "";
        perbaruiTitikPin();
        panelPin.setAlpha(0f);
        panelPin.setVisibility(View.VISIBLE);
        panelPin.animate().alpha(1f).setDuration(250).start();
    }

    private void perbaruiTitikPin() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            sb.append(i < pinKetik.length() ? "●" : "○");
            if (i < 5) sb.append(" ");
        }
        titikPin.setText(sb.toString());
    }

    private void ketikPin(String a) {
        if (a.isEmpty()) return;
        if (a.equals("⌫")) {
            if (!pinKetik.isEmpty())
                pinKetik = pinKetik.substring(0, pinKetik.length() - 1);
        } else if (pinKetik.length() < 6) {
            pinKetik += a;
        }
        perbaruiTitikPin();
        if (pinKetik.length() == 6) {
            if (pinKetik.equals(prefs.getString("pin_kunci", ""))) {
                panelPin.setVisibility(View.GONE);
                faceBerhasil = true;
                sembunyiPanelKunci();
            } else {
                titikPin.animate().translationX(dp(14)).setDuration(50)
                        .withEndAction(() -> titikPin.animate()
                                .translationX(-dp(14)).setDuration(50)
                                .withEndAction(() -> titikPin.animate()
                                        .translationX(0f).setDuration(50).start())
                                .start())
                        .start();
                pinKetik = "";
                titikPin.postDelayed(this::perbaruiTitikPin, 220);
            }
        }
    }

    private TextView pilWidgetKunci(String emoji, String isi) {
        TextView pil = new TextView(this);
        pil.setText(emoji + " " + isi);
        pil.setTextColor(Color.WHITE);
        pil.setTextSize(14);
        pil.setTypeface(Typeface.DEFAULT_BOLD);
        pil.setGravity(Gravity.CENTER);
        pil.setPadding(dp(16), dp(10), dp(16), dp(10));
        pil.setBackground(kaca(dp(22)));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(dp(5), dp(6), dp(5), 0);
        pil.setLayoutParams(lp);
        return pil;
    }

    private void tampilPanelKunci() {
        faceBerhasil = false;
        sedangScan = false;
        panelPin.setVisibility(View.GONE);
        panelKunci.setTranslationY(0f);
        panelKunci.setVisibility(View.VISIBLE);
        panelKunci.setAlpha(0f);
        panelKunci.animate().alpha(1f).setDuration(300).start();

        if (!adaPin()) {
            ikonKunci.setText("🔓");
        } else if (faceIdNyala()) {
            ikonKunci.setText("🙂");
            sedangScan = true;
            ikonKunci.animate().scaleX(1.35f).scaleY(1.35f)
                    .setDuration(450)
                    .withEndAction(() -> ikonKunci.animate()
                            .scaleX(1f).scaleY(1f).setDuration(450)
                            .withEndAction(() -> {
                                if (!sedangScan) return;
                                sedangScan = false;
                                faceBerhasil = true;
                                ikonKunci.setText("🔓");
                            })
                            .start())
                    .start();
        } else {
            ikonKunci.setText("🔒");
        }
    }

    private void sembunyiPanelKunci() {
        sedangScan = false;
        ikonKunci.setText("🔓");
        panelKunci.animate()
                .translationY(-panelKunci.getHeight())
                .alpha(0.4f)
                .setDuration(380)
                .setInterpolator(new DecelerateInterpolator())
                .withEndAction(() -> {
                    panelKunci.setVisibility(View.GONE);
                    panelKunci.setTranslationY(0f);
                    panelKunci.setAlpha(1f);
                })
                .start();
    }
    // ---------- Pengaturan Face ID & Kode Sandi ----------

    private void menuFaceIdPin() {
        String[] pilihan;
        if (!adaPin()) {
            pilihan = new String[]{"Nyalakan Kode Sandi"};
        } else if (faceIdNyala()) {
            pilihan = new String[]{"Ganti Kode Sandi",
                    "Matikan Face ID", "Matikan Kode Sandi"};
        } else {
            pilihan = new String[]{"Ganti Kode Sandi",
                    "Nyalakan Face ID", "Matikan Kode Sandi"};
        }
        new AlertDialog.Builder(this)
                .setTitle("Face ID & Kode Sandi")
                .setItems(pilihan, (dialog, which) -> {
                    String p = pilihan[which];
                    if (p.contains("Kode Sandi") && !p.startsWith("Matikan")) {
                        aturPin(false);
                    } else if (p.equals("Nyalakan Face ID")) {
                        aturFaceId();
                    } else if (p.equals("Matikan Face ID")) {
                        prefs.edit().putBoolean("face_id_aktif", false).apply();
                    } else if (p.equals("Matikan Kode Sandi")) {
                        prefs.edit().remove("pin_kunci")
                                .putBoolean("face_id_aktif", false).apply();
                    }
                })
                .show();
    }

    private void aturPin(boolean konfirmasi) {
        EditText isi = new EditText(this);
        isi.setInputType(android.text.InputType.TYPE_CLASS_NUMBER
                | android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        isi.setHint("6 angka");
        new AlertDialog.Builder(this)
                .setTitle(konfirmasi ? "Masukkan Lagi Kode Sandi"
                        : "Buat Kode Sandi")
                .setView(isi)
                .setPositiveButton("Lanjut", (dialog, which) -> {
                    String pin = isi.getText().toString().trim();
                    if (pin.length() != 6) {
                        aturPin(konfirmasi);
                        return;
                    }
                    if (!konfirmasi) {
                        prefs.edit().putString("pin_sementara", pin).apply();
                        aturPin(true);
                    } else if (pin.equals(prefs.getString("pin_sementara", ""))) {
                        prefs.edit().putString("pin_kunci", pin)
                                .remove("pin_sementara").apply();
                        if (!faceIdNyala()) tawarkanFaceId();
                    } else {
                        aturPin(false);
                    }
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void tawarkanFaceId() {
        new AlertDialog.Builder(this)
                .setTitle("🙂 Face ID")
                .setMessage("Pakai Face ID buat buka iTama?")
                .setPositiveButton("Atur", (dialog, which) -> aturFaceId())
                .setNegativeButton("Nanti Saja", null)
                .show();
    }

    private void aturFaceId() {
        new AlertDialog.Builder(this)
                .setTitle("🙂 Atur Face ID")
                .setMessage("Posisikan wajah di dalam bingkai...\n\nMemindai...")
                .setPositiveButton("Selesai", (dialog, which) ->
                        prefs.edit().putBoolean("face_id_aktif", true).apply())
                .setNegativeButton("Batal", null)
                .show();
    }

    private List<ResolveInfo> aplikasiTampil() {
        Set<String> sembunyi = prefs.getStringSet("sembunyi", new HashSet<>());
        List<ResolveInfo> hasil = new ArrayList<>();
        for (ResolveInfo app : semuaApps) {
            if (!sembunyi.contains(app.activityInfo.packageName)) {
                hasil.add(app);
            }
        }
        return hasil;
    }

    private void menuIkon(String nama, String paket) {
        String[] pilihan = {"Buka " + nama, "Info Aplikasi",
                "Sembunyikan dari Layar Utama"};
        new AlertDialog.Builder(this)
                .setTitle(nama)
                .setItems(pilihan, (dialog, mana) -> {
                    if (mana == 0) {
                        bukaPaket(paket);
                    } else if (mana == 1) {
                        Intent info = new Intent(
                                Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                        info.setData(Uri.parse("package:" + paket));
                        startActivity(info);
                    } else {
                        Set<String> sembunyi = new HashSet<>(
                                prefs.getStringSet("sembunyi", new HashSet<>()));
                        sembunyi.add(paket);
                        prefs.edit().putStringSet("sembunyi", sembunyi).apply();
                        Toast.makeText(this, nama + " disembunyikan bung",
                                Toast.LENGTH_SHORT).show();
                        bangunLayar();
                    }
                })
                .show();
    }

    private TextView tombolKaca(String isi) {
        TextView t = new TextView(this);
        t.setText(isi);
        t.setTextSize(20);
        t.setGravity(Gravity.CENTER);
        t.setBackground(kaca(dp(28)));
        return t;
    }

    // ---------- Widget ----------

    private LinearLayout buatBarisWidget() {
        LinearLayout tumpukan = new LinearLayout(this);
        tumpukan.setOrientation(LinearLayout.VERTICAL);

        LinearLayout baris1 = new LinearLayout(this);
        baris1.setOrientation(LinearLayout.HORIZONTAL);
        baris1.setPadding(0, dp(18), 0, 0);

        String hari = new SimpleDateFormat("EEEE", new Locale("id", "ID"))
                .format(new Date()).toUpperCase();
        String tanggalBesar = new SimpleDateFormat("d", Locale.getDefault())
                .format(new Date());
        String bulan = new SimpleDateFormat("MMMM yyyy", new Locale("id", "ID"))
                .format(new Date());

        baris1.addView(kartuWidget(hari, tanggalBesar, bulan, "#FF453A"));
        baris1.addView(kartuWidget("BATERAI", baterai(),
                "Ketuk Dynamic Island", "#30D158"));
        tumpukan.addView(baris1);

        LinearLayout baris2 = new LinearLayout(this);
        baris2.setOrientation(LinearLayout.HORIZONTAL);
        baris2.setPadding(0, dp(10), 0, 0);
        baris2.addView(kartuWidget("PENYIMPANAN", penyimpananBebas(),
                "dari " + penyimpananTotal(), "#0A84FF"));
        baris2.addView(kartuWidget("APLIKASI", String.valueOf(semuaApps.size()),
                "terpasang di HP ini", "#BF5AF2"));
        tumpukan.addView(baris2);

        return tumpukan;
    }

    private String penyimpananBebas() {
        try {
            StatFs stat = new StatFs(Environment.getDataDirectory().getPath());
            return String.format(Locale.getDefault(), "%.1f GB",
                    stat.getAvailableBytes() / 1073741824.0);
        } catch (Exception e) {
            return "? GB";
        }
    }

    private String penyimpananTotal() {
        try {
            StatFs stat = new StatFs(Environment.getDataDirectory().getPath());
            return String.format(Locale.getDefault(), "%.0f GB",
                    stat.getTotalBytes() / 1073741824.0);
        } catch (Exception e) {
            return "? GB";
        }
    }

    private LinearLayout kartuWidget(String atas, String tengah,
                                     String bawah, String warnaAtas) {
        LinearLayout kartu = new LinearLayout(this);
        kartu.setOrientation(LinearLayout.VERTICAL);
        kartu.setPadding(dp(18), dp(16), dp(18), dp(16));
        kartu.setBackground(kaca(dp(26)));

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp.setMargins(dp(5), 0, dp(5), 0);
        kartu.setLayoutParams(lp);

        TextView teksAtas = new TextView(this);
        teksAtas.setText(atas);
        teksAtas.setTextColor(Color.parseColor(warnaAtas));
        teksAtas.setTextSize(12);
        teksAtas.setTypeface(Typeface.DEFAULT_BOLD);
        kartu.addView(teksAtas);

        TextView teksTengah = new TextView(this);
        teksTengah.setText(tengah);
        teksTengah.setTextColor(Color.WHITE);
        teksTengah.setTextSize(30);
        teksTengah.setTypeface(Typeface.DEFAULT_BOLD);
        teksTengah.setPadding(0, dp(4), 0, dp(2));
        kartu.addView(teksTengah);

        TextView teksBawah = new TextView(this);
        teksBawah.setText(bawah);
        teksBawah.setTextColor(Color.parseColor("#D6DCFF"));
        teksBawah.setTextSize(12);
        kartu.addView(teksBawah);

        return kartu;
    }

    // ---------- App Library + Spotlight ----------

    private FrameLayout buatPanelCari() {
        FrameLayout lapisan = new FrameLayout(this);
        lapisan.setBackgroundColor(Color.argb(225, 18, 20, 34));

        LinearLayout kolom = new LinearLayout(this);
        kolom.setOrientation(LinearLayout.VERTICAL);
        kolom.setPadding(dp(22), dp(64), dp(22), dp(30));

        LinearLayout barisAtas = new LinearLayout(this);
        barisAtas.setOrientation(LinearLayout.HORIZONTAL);
        barisAtas.setGravity(Gravity.CENTER_VERTICAL);

        TextView judul = new TextView(this);
        judul.setText("App Library");
        judul.setTextColor(Color.WHITE);
        judul.setTextSize(28);
        judul.setTypeface(Typeface.DEFAULT_BOLD);
        judul.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        barisAtas.addView(judul);

        TextView tutup = new TextView(this);
        tutup.setText("✕");
        tutup.setTextColor(Color.WHITE);
        tutup.setTextSize(18);
        tutup.setGravity(Gravity.CENTER);
        tutup.setBackground(kaca(dp(20)));
        tutup.setOnClickListener(v -> sembunyiPanelCari());
        barisAtas.addView(tutup, new LinearLayout.LayoutParams(dp(40), dp(40)));
        kolom.addView(barisAtas);

        EditText kolomCari = new EditText(this);
        kolomCari.setHint("Cari aplikasi");
        kolomCari.setHintTextColor(Color.parseColor("#9A9AB0"));
        kolomCari.setTextColor(Color.WHITE);
        kolomCari.setTextSize(16);
        kolomCari.setSingleLine(true);
        kolomCari.setPadding(dp(20), dp(14), dp(20), dp(14));
        GradientDrawable bgCari = new GradientDrawable();
        bgCari.setCornerRadius(dp(18));
        bgCari.setColor(Color.argb(70, 255, 255, 255));
        kolomCari.setBackground(bgCari);
        LinearLayout.LayoutParams cariLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        cariLp.setMargins(0, dp(20), 0, dp(8));
        kolomCari.setLayoutParams(cariLp);
        kolomCari.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {
                isiDaftarCari(s.toString().trim().toLowerCase(Locale.getDefault()));
            }
            @Override public void afterTextChanged(Editable s) { }
        });
        kolom.addView(kolomCari);

        daftarCari = new LinearLayout(this);
        daftarCari.setOrientation(LinearLayout.VERTICAL);

        ScrollView gulir = new ScrollView(this);
        gulir.addView(daftarCari);
        kolom.addView(gulir, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        lapisan.addView(kolom, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        isiDaftarCari("");
        return lapisan;
    }

    private void isiDaftarCari(String kata) {
        daftarCari.removeAllViews();
        PackageManager pm = getPackageManager();

        if (!kata.isEmpty()) {
            int ketemu = 0;
            for (ResolveInfo app : semuaApps) {
                String nama = app.loadLabel(pm).toString();
                if (nama.toLowerCase(Locale.getDefault()).contains(kata)) {
                    daftarCari.addView(barisAplikasi(app));
                    ketemu++;
                }
            }
            if (ketemu == 0) {
                daftarCari.addView(teksKosong("Nggak ketemu bung"));
            }
            return;
        }

        Map<String, List<ResolveInfo>> kelompok = new LinkedHashMap<>();
        kelompok.put("Sosial & Chat", new ArrayList<>());
        kelompok.put("Hiburan", new ArrayList<>());
        kelompok.put("Internet", new ArrayList<>());
        kelompok.put("Alat", new ArrayList<>());
        kelompok.put("Lainnya", new ArrayList<>());

        for (ResolveInfo app : semuaApps) {
            kelompok.get(kategori(app)).add(app);
        }

        for (Map.Entry<String, List<ResolveInfo>> e : kelompok.entrySet()) {
            if (e.getValue().isEmpty()) continue;
            TextView judulKelompok = new TextView(this);
            judulKelompok.setText(e.getKey());
            judulKelompok.setTextColor(Color.parseColor("#C9D4FF"));
            judulKelompok.setTextSize(15);
            judulKelompok.setTypeface(Typeface.DEFAULT_BOLD);
            judulKelompok.setPadding(dp(6), dp(24), 0, dp(8));
            daftarCari.addView(judulKelompok);

            for (ResolveInfo app : e.getValue()) {
                daftarCari.addView(barisAplikasi(app));
            }
        }
    }

    private String kategori(ResolveInfo app) {
        String paket = app.activityInfo.packageName.toLowerCase(Locale.getDefault());
        String nama = app.loadLabel(getPackageManager()).toString()
                .toLowerCase(Locale.getDefault());
        String gabung = paket + " " + nama;

        if (gabung.contains("whatsapp") || gabung.contains("instagram")
                || gabung.contains("facebook") || gabung.contains("telegram")
                || gabung.contains("tiktok") || gabung.contains("twitter")
                || gabung.contains("messenger") || gabung.contains("threads")) {
            return "Sosial & Chat";
        }
        if (gabung.contains("youtube") || gabung.contains("spotify")
                || gabung.contains("netflix") || gabung.contains("music")
                || gabung.contains("musik") || gabung.contains("video")
                || gabung.contains("game")) {
            return "Hiburan";
        }
        if (gabung.contains("chrome") || gabung.contains("browser")
                || gabung.contains("gmail") || gabung.contains("maps")
                || gabung.contains("peta")) {
            return "Internet";
        }
        if (gabung.contains("camera") || gabung.contains("kamera")
                || gabung.contains("photo") || gabung.contains("foto")
                || gabung.contains("gallery") || gabung.contains("galeri")
                || gabung.contains("clock") || gabung.contains("jam")
                || gabung.contains("calculator") || gabung.contains("kalkulator")
                || gabung.contains("settings") || gabung.contains("pengaturan")
                || gabung.contains("calendar") || gabung.contains("kalender")) {
            return "Alat";
        }
        return "Lainnya";
    }

    private LinearLayout barisAplikasi(ResolveInfo app) {
        PackageManager pm = getPackageManager();
        String nama = app.loadLabel(pm).toString();
        String paket = app.activityInfo.packageName;

        LinearLayout baris = new LinearLayout(this);
        baris.setOrientation(LinearLayout.HORIZONTAL);
        baris.setGravity(Gravity.CENTER_VERTICAL);
        baris.setPadding(dp(14), dp(10), dp(14), dp(10));
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(20));
        bg.setColor(Color.argb(45, 255, 255, 255));
        baris.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(4), 0, dp(4));
        baris.setLayoutParams(lp);

        ImageView ikon = new ImageView(this);
        ikon.setImageDrawable(app.loadIcon(pm));
        baris.addView(ikon, new LinearLayout.LayoutParams(dp(46), dp(46)));

        TextView label = new TextView(this);
        label.setText(nama);
        label.setTextColor(Color.WHITE);
        label.setTextSize(16);
        label.setPadding(dp(16), 0, 0, 0);
        baris.addView(label);

        baris.setOnClickListener(v -> bukaPaket(paket));

        return baris;
    }

    private TextView teksKosong(String isi) {
        TextView t = new TextView(this);
        t.setText(isi);
        t.setTextColor(Color.parseColor("#9A9AB0"));
        t.setTextSize(15);
        t.setGravity(Gravity.CENTER);
        t.setPadding(0, dp(40), 0, 0);
        return t;
    }

    private void tampilPanelCari() {
        panelCari.setVisibility(View.VISIBLE);
        panelCari.setAlpha(0f);
        panelCari.setTranslationY(dp(50));
        panelCari.animate().alpha(1f).translationY(0f)
                .setDuration(300)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    private void sembunyiPanelCari() {
        panelCari.animate().alpha(0f).translationY(dp(50))
                .setDuration(220)
                .withEndAction(() -> panelCari.setVisibility(View.GONE))
                .start();
    }

    // ---------- Control Center gaya foto iPhone ----------

    private FrameLayout buatPanelKontrol() {
        FrameLayout lapisan = new FrameLayout(this);
        lapisan.setBackgroundColor(Color.argb(150, 22, 24, 38));
        lapisan.setOnClickListener(v -> sembunyiPanelKontrol());

        LinearLayout kolom = new LinearLayout(this);
        kolom.setOrientation(LinearLayout.VERTICAL);
        kolom.setPadding(dp(22), dp(54), dp(22), dp(30));
        kolom.setOnClickListener(v -> { });

        LinearLayout barisAtas = new LinearLayout(this);
        barisAtas.setOrientation(LinearLayout.HORIZONTAL);
        TextView tambah = new TextView(this);
        tambah.setText("＋");
        tambah.setTextColor(Color.WHITE);
        tambah.setTextSize(22);
        tambah.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        barisAtas.addView(tambah);
        TextView daya = new TextView(this);
        daya.setText("⏻");
        daya.setTextColor(Color.WHITE);
        daya.setTextSize(22);
        daya.setOnClickListener(v -> {
            sembunyiPanelKontrol();
            tampilPanelKunci();
        });
        barisAtas.addView(daya);
        kolom.addView(barisAtas);

        LinearLayout barisPil = new LinearLayout(this);
        barisPil.setOrientation(LinearLayout.HORIZONTAL);
        barisPil.setPadding(0, dp(20), 0, 0);

        LinearLayout kolomPil = new LinearLayout(this);
        kolomPil.setOrientation(LinearLayout.VERTICAL);
        kolomPil.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        kolomPil.addView(pilKontrol("🛜", "Wi-Fi",
                wifiNyala() ? "Terhubung" : "Mati", wifiNyala(),
                v -> startActivity(new Intent(Settings.ACTION_WIFI_SETTINGS))));
        kolomPil.addView(pilKontrol("📶", "Data Seluler", "Aktif", true,
                v -> startActivity(new Intent(Settings.ACTION_DATA_ROAMING_SETTINGS))));
        barisPil.addView(kolomPil);

        LinearLayout musik = new LinearLayout(this);
        musik.setOrientation(LinearLayout.VERTICAL);
        musik.setPadding(dp(18), dp(16), dp(18), dp(16));
        musik.setBackground(kaca(dp(30)));
        LinearLayout.LayoutParams musikLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        musikLp.setMargins(dp(12), 0, 0, 0);
        musik.setLayoutParams(musikLp);

        TextView ikonMusik = new TextView(this);
        ikonMusik.setText("🎵");
        ikonMusik.setTextSize(26);
        musik.addView(ikonMusik);

        TextView judulMusik = new TextView(this);
        judulMusik.setText("Tidak Diputar");
        judulMusik.setTextColor(Color.WHITE);
        judulMusik.setTextSize(16);
        judulMusik.setTypeface(Typeface.DEFAULT_BOLD);
        judulMusik.setPadding(0, dp(10), 0, dp(14));
        musik.addView(judulMusik);

        LinearLayout tombolMusik = new LinearLayout(this);
        tombolMusik.setOrientation(LinearLayout.HORIZONTAL);
        tombolMusik.setGravity(Gravity.CENTER);
        tombolMusik.addView(tombolMedia("⏮", KeyEvent.KEYCODE_MEDIA_PREVIOUS));
        tombolMusik.addView(tombolMedia("▶️", KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE));
        tombolMusik.addView(tombolMedia("⏭", KeyEvent.KEYCODE_MEDIA_NEXT));
        musik.addView(tombolMusik);
        barisPil.addView(musik);
        kolom.addView(barisPil);

        LinearLayout barisLingkaran = barisKontrol();
        barisLingkaran.setPadding(0, dp(24), 0, 0);
        barisLingkaran.addView(saklarKontrol("✈️", "Pesawat", false, v ->
                startActivity(new Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS))));
        barisLingkaran.addView(saklarKontrol("🛜", "Bluetooth", bluetoothNyala(), v ->
                startActivity(new Intent(Settings.ACTION_BLUETOOTH_SETTINGS))));
        barisLingkaran.addView(saklarKontrol("🔕", "Senyap", false, v ->
                startActivity(new Intent(Settings.ACTION_SOUND_SETTINGS))));
        barisLingkaran.addView(saklarKontrol("🔒", "Rotasi", false, v ->
                startActivity(new Intent(Settings.ACTION_DISPLAY_SETTINGS))));
        kolom.addView(barisLingkaran);

        LinearLayout barisFokus = new LinearLayout(this);
        barisFokus.setOrientation(LinearLayout.HORIZONTAL);
        barisFokus.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout fokus = pilKontrol("🌙", "Fokus", "Mati", false,
                v -> startActivity(new Intent(Settings.ACTION_SETTINGS)));
        fokus.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 2f));
        barisFokus.addView(fokus);
        barisFokus.addView(saklarKontrol("🔦", "Senter", senterNyala, v -> {
            gantiSenter();
            bangunLayar();
            tampilPanelKontrol();
        }));
        barisFokus.addView(saklarKontrol("📷", "Kamera", false,
                v -> aksiBawaan("Kamera")));
        kolom.addView(barisFokus);

        LinearLayout barisKapsul = new LinearLayout(this);
        barisKapsul.setOrientation(LinearLayout.HORIZONTAL);
        barisKapsul.setGravity(Gravity.CENTER);
        barisKapsul.setPadding(0, dp(22), 0, 0);
        barisKapsul.addView(kapsulTegak("☀️", 0.7f, 0));
        AudioManager suara = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        float volumeAwal = (float) suara.getStreamVolume(AudioManager.STREAM_MUSIC)
                / Math.max(1, suara.getStreamMaxVolume(AudioManager.STREAM_MUSIC));
        barisKapsul.addView(kapsulTegak("🔊", volumeAwal, 1));
        kolom.addView(barisKapsul);

        View ruang = new View(this);
        kolom.addView(ruang, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        TextView kembali = new TextView(this);
        kembali.setText("↩  Kembali ke Tampilan Asli");
        kembali.setTextColor(Color.WHITE);
        kembali.setTextSize(16);
        kembali.setTypeface(Typeface.DEFAULT_BOLD);
        kembali.setGravity(Gravity.CENTER);
        kembali.setPadding(dp(20), dp(16), dp(20), dp(16));
        kembali.setBackground(kaca(dp(28)));
        kembali.setOnClickListener(v -> kembaliTampilanAsli());
        kolom.addView(kembali);

        TextView bateraiTeks = new TextView(this);
        bateraiTeks.setText(baterai());
        bateraiTeks.setTextColor(Color.parseColor("#C9D4FF"));
        bateraiTeks.setTextSize(13);
        bateraiTeks.setGravity(Gravity.CENTER);
        bateraiTeks.setPadding(0, dp(14), 0, 0);
        kolom.addView(bateraiTeks);

        lapisan.addView(kolom, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        return lapisan;
    }

    private LinearLayout pilKontrol(String ikon, String nama, String status,
                                     boolean nyala, View.OnClickListener aksi) {
        LinearLayout pil = new LinearLayout(this);
        pil.setOrientation(LinearLayout.HORIZONTAL);
        pil.setGravity(Gravity.CENTER_VERTICAL);
        pil.setPadding(dp(14), dp(12), dp(14), dp(12));
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(30));
        bg.setColor(nyala
                ? Color.parseColor("#0A84FF")
                : Color.argb(80, 255, 255, 255));
        pil.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(5), dp(5), dp(5));
        pil.setLayoutParams(lp);
        pil.setOnClickListener(aksi);

        TextView ikonTeks = new TextView(this);
        ikonTeks.setText(ikon);
        ikonTeks.setTextSize(22);
        pil.addView(ikonTeks);

        LinearLayout teks = new LinearLayout(this);
        teks.setOrientation(LinearLayout.VERTICAL);
        teks.setPadding(dp(12), 0, 0, 0);
        TextView namaTeks = new TextView(this);
        namaTeks.setText(nama);
        namaTeks.setTextColor(Color.WHITE);
        namaTeks.setTextSize(14);
        namaTeks.setTypeface(Typeface.DEFAULT_BOLD);
        teks.addView(namaTeks);
        TextView statusTeks = new TextView(this);
        statusTeks.setText(status);
        statusTeks.setTextColor(Color.parseColor("#D6DCFF"));
        statusTeks.setTextSize(12);
        teks.addView(statusTeks);
        pil.addView(teks);

        return pil;
    }

    private TextView tombolMedia(String ikon, int kodeTombol) {
        TextView t = new TextView(this);
        t.setText(ikon);
        t.setTextSize(22);
        t.setGravity(Gravity.CENTER);
        t.setPadding(dp(14), dp(6), dp(14), dp(6));
        t.setOnClickListener(v -> {
            AudioManager suara =
                    (AudioManager) getSystemService(Context.AUDIO_SERVICE);
            suara.dispatchMediaKeyEvent(
                    new KeyEvent(KeyEvent.ACTION_DOWN, kodeTombol));
            suara.dispatchMediaKeyEvent(
                    new KeyEvent(KeyEvent.ACTION_UP, kodeTombol));
        });
        return t;
    }

    private FrameLayout kapsulTegak(String ikon, float awal, int jenis) {
        FrameLayout kapsul = new FrameLayout(this);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(36));
        bg.setColor(Color.argb(80, 255, 255, 255));
        kapsul.setBackground(bg);
        LinearLayout.LayoutParams lp =
                new LinearLayout.LayoutParams(dp(76), dp(190));
        lp.setMargins(dp(10), 0, dp(10), 0);
        kapsul.setLayoutParams(lp);

        View isiKapsul = new View(this);
        GradientDrawable bgIsi = new GradientDrawable();
        bgIsi.setCornerRadius(dp(36));
        bgIsi.setColor(Color.WHITE);
        isiKapsul.setBackground(bgIsi);
        FrameLayout.LayoutParams isiLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                Math.round(dp(190) * awal));
        isiLp.gravity = Gravity.BOTTOM;
        kapsul.addView(isiKapsul, isiLp);

        TextView ikonTeks = new TextView(this);
        ikonTeks.setText(ikon);
        ikonTeks.setTextSize(22);
        ikonTeks.setGravity(Gravity.CENTER);
        FrameLayout.LayoutParams ikonLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        ikonLp.gravity = Gravity.BOTTOM;
        ikonLp.setMargins(0, 0, 0, dp(16));
        kapsul.addView(ikonTeks, ikonLp);

        kapsul.setOnTouchListener((v, event) -> {
            float rasio = 1f - (event.getY() / v.getHeight());
            rasio = Math.max(0.03f, Math.min(1f, rasio));
            FrameLayout.LayoutParams p =
                    (FrameLayout.LayoutParams) isiKapsul.getLayoutParams();
            p.height = Math.round(v.getHeight() * rasio);
            isiKapsul.setLayoutParams(p);

            if (jenis == 0) {
                WindowManager.LayoutParams wl = getWindow().getAttributes();
                wl.screenBrightness = Math.max(0.05f, rasio);
                getWindow().setAttributes(wl);
            } else {
                AudioManager suara =
                        (AudioManager) getSystemService(Context.AUDIO_SERVICE);
                int maks = suara.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
                suara.setStreamVolume(AudioManager.STREAM_MUSIC,
                        Math.round(maks * rasio), 0);
            }
            return true;
        });

        return kapsul;
    }

    private LinearLayout barisKontrol() {
        LinearLayout baris = new LinearLayout(this);
        baris.setOrientation(LinearLayout.HORIZONTAL);
        baris.setGravity(Gravity.CENTER);
        baris.setPadding(0, 0, 0, dp(16));
        return baris;
    }

        private LinearLayout saklarKontrol(String ikon, String nama, boolean nyala,
                                       View.OnClickListener aksi) {
        LinearLayout kotak = new LinearLayout(this);
        kotak.setOrientation(LinearLayout.VERTICAL);
        kotak.setGravity(Gravity.CENTER_HORIZONTAL);
        kotak.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        kotak.setOnClickListener(aksi);

        String n = nama.toLowerCase();
        int warna = Color.parseColor("#0A84FF");
        if (n.contains("pesawat")) warna = Color.parseColor("#FF9F0A");
        else if (n.contains("fokus") || n.contains("jangan ganggu"))
            warna = Color.parseColor("#5E5CE6");
        else if (n.contains("gelap")) warna = Color.parseColor("#1C1C1E");
        else if (n.contains("senter")) warna = Color.parseColor("#0A84FF");
        else if (n.contains("kamera")) warna = Color.parseColor("#48484A");
        else if (n.contains("rotasi") || n.contains("kunci"))
            warna = Color.parseColor("#FF453A");

        TextView lingkaran = new TextView(this);
        lingkaran.setText(ikon);
        lingkaran.setTextSize(26);
        lingkaran.setTextColor(Color.WHITE);
        lingkaran.setGravity(Gravity.CENTER);
        lingkaran.setBackground(new KacaBulat(nyala, warna));
        kotak.addView(lingkaran, new LinearLayout.LayoutParams(dp(68), dp(68)));
        return kotak;
    }

    private void tampilPanelKontrol() {
        panelKontrol.setVisibility(View.VISIBLE);
        panelKontrol.setAlpha(0f);
        panelKontrol.setTranslationY(-dp(60));
        panelKontrol.animate().alpha(1f).translationY(0f)
                .setDuration(320)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    private void sembunyiPanelKontrol() {
        panelKontrol.animate().alpha(0f).translationY(-dp(60))
                .setDuration(220)
                .withEndAction(() -> panelKontrol.setVisibility(View.GONE))
                .start();
    }

    private boolean wifiNyala() {
        try {
            WifiManager wifi = (WifiManager) getApplicationContext()
                    .getSystemService(Context.WIFI_SERVICE);
            return wifi != null && wifi.isWifiEnabled();
        } catch (Exception e) {
            return false;
        }
    }

    private boolean bluetoothNyala() {
        try {
            BluetoothAdapter bt = BluetoothAdapter.getDefaultAdapter();
            return bt != null && bt.isEnabled();
        } catch (Exception e) {
            return false;
        }
    }

    private static final int IZIN_KAMERA_SENTER = 920;

    private void gantiSenter() {
        if (checkSelfPermission(Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.CAMERA},
                    IZIN_KAMERA_SENTER);
            return;
        }
        try {
            CameraManager kamera =
                    (CameraManager) getSystemService(Context.CAMERA_SERVICE);
            String idFlash = null;
            for (String id : kamera.getCameraIdList()) {
                CameraCharacteristics karakter = kamera.getCameraCharacteristics(id);
                Boolean adaFlash = karakter.get(
                        CameraCharacteristics.FLASH_INFO_AVAILABLE);
                if (Boolean.TRUE.equals(adaFlash)) {
                    idFlash = id;
                    break;
                }
            }
            if (idFlash == null) {
                Toast.makeText(this, "Perangkat ini tidak memiliki flash kamera",
                        Toast.LENGTH_SHORT).show();
                return;
            }
            boolean statusBaru = !senterNyala;
            kamera.setTorchMode(idFlash, statusBaru);
            senterNyala = statusBaru;
        } catch (Exception e) {
            Toast.makeText(this, "Senter tidak tersedia atau sedang digunakan",
                    Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
            String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == IZIN_KAMERA_SENTER) {
            if (grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                gantiSenter();
            } else {
                Toast.makeText(this, "Izin kamera diperlukan untuk menggunakan senter",
                        Toast.LENGTH_SHORT).show();
            }
        }
    }

    // ---------- Dynamic Island ----------

    private TextView buatDynamicIsland() {
        TextView island = new TextView(this);
        island.setTextColor(Color.WHITE);
        island.setGravity(Gravity.CENTER);
        island.setTypeface(Typeface.DEFAULT_BOLD);
        island.setElevation(dp(8));

        GradientDrawable pil = new GradientDrawable();
        pil.setShape(GradientDrawable.RECTANGLE);
        pil.setCornerRadius(dp(40));
        pil.setColor(Color.BLACK);
        island.setBackground(pil);

        FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(dp(126), dp(36));
        p.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        p.setMargins(0, dp(10), 0, 0);
        island.setLayoutParams(p);

        tampilIslandKecil(island);

        island.setOnClickListener(v -> {
            islandMelebar = !islandMelebar;
            if (islandMelebar) {
                animasiIsland(island, dp(126), dp(320), dp(36), dp(92));
                island.setTextSize(17);
                island.setText("iTama\n" + jamSekarang() + "  •  " + baterai());
            } else {
                animasiIsland(island, dp(320), dp(126), dp(92), dp(36));
                tampilIslandKecil(island);
            }
        });

        island.setOnLongClickListener(v -> {
            tampilPanelKunci();
            return true;
        });

        return island;
    }

    private void tampilIslandKecil(TextView island) {
        island.setTextSize(13);
        pulau = island;
        android.media.AudioManager audio = (android.media.AudioManager) getSystemService(AUDIO_SERVICE);
        android.os.BatteryManager daya = (android.os.BatteryManager) getSystemService(BATTERY_SERVICE);
        island.setText(audio.isMusicActive() ? "♪  Memutar" : daya.isCharging() ? "⚡  " + baterai() : "");
    }

    private void animasiIsland(TextView island,
                               int lebarAwal, int lebarAkhir,
                               int tinggiAwal, int tinggiAkhir) {
        ValueAnimator animasi = ValueAnimator.ofFloat(0f, 1f);
        animasi.setDuration(380);
        animasi.setInterpolator(new DecelerateInterpolator());
        animasi.addUpdateListener(a -> {
            float t = (float) a.getAnimatedValue();
            FrameLayout.LayoutParams p =
                    (FrameLayout.LayoutParams) island.getLayoutParams();
            p.width = Math.round(lebarAwal + (lebarAkhir - lebarAwal) * t);
            p.height = Math.round(tinggiAwal + (tinggiAkhir - tinggiAwal) * t);
            island.setLayoutParams(p);
        });
        animasi.start();
    }

    private String jamSekarang() {
        return new SimpleDateFormat("HH.mm", Locale.getDefault())
                .format(new Date());
    }
    private int persenAngka() {
        Intent status = registerReceiver(null,
                new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if (status == null) return 0;
        int level = status.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
        int skala = status.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
        return (level >= 0 && skala > 0)
                ? Math.round(level * 100f / skala) : 0;
    }
    private String baterai() {
        Intent status = registerReceiver(null,
                new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if (status == null) return "🔋 ?";
        int level = status.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
        int skala = status.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
        int persen = (level >= 0 && skala > 0)
                ? Math.round(level * 100f / skala) : 0;
        int ngecas = status.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
        boolean lagiNgecas =
                ngecas == BatteryManager.BATTERY_STATUS_CHARGING
                        || ngecas == BatteryManager.BATTERY_STATUS_FULL;
        return (lagiNgecas ? "⚡ " : "🔋 ") + persen + "%";
    }

    // ---------- Aplikasi ----------

    private List<ResolveInfo> ambilAplikasi() {
        Intent intent = new Intent(Intent.ACTION_MAIN, null);
        intent.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> apps = getPackageManager()
                .queryIntentActivities(intent, 0);
        Collections.sort(apps, (a, b) ->
                a.loadLabel(getPackageManager()).toString()
                        .compareToIgnoreCase(
                                b.loadLabel(getPackageManager()).toString()));
        return apps;
    }

    private LinearLayout buatIkon(ResolveInfo app, boolean diDock) {
        PackageManager pm = getPackageManager();
        String nama = app.loadLabel(pm).toString();
        String paket = app.activityInfo.packageName;

        LinearLayout kotak = new LinearLayout(this);
        kotak.setOrientation(LinearLayout.VERTICAL);
        kotak.setGravity(Gravity.CENTER_HORIZONTAL);
        kotak.setPadding(dp(6), dp(8), dp(6), dp(8));

        ImageView ikon = new ImageView(this);
        ikon.setImageDrawable(new IkonIOS(app.loadIcon(pm)));
        kotak.addView(ikon, new LinearLayout.LayoutParams(dp(60), dp(60)));

        boolean tampilNama = prefs.getBoolean("tampil_nama", true);
        if (!diDock && tampilNama) {
            TextView label = new TextView(this);
            label.setText(nama);
            label.setTextColor(Color.WHITE);
            label.setTextSize(11);
            label.setGravity(Gravity.CENTER);
            label.setMaxLines(1);
            label.setPadding(0, dp(5), 0, 0);
            kotak.addView(label);
        }

        kotak.setOnClickListener(v -> {
            if (modeEdit) {
                menuIkon(nama, paket);
                return;
            }
            v.animate().scaleX(0.82f).scaleY(0.82f).setDuration(90)
                    .withEndAction(() -> v.animate()
                            .scaleX(1f).scaleY(1f).setDuration(160).start())
                    .start();
            v.postDelayed(() -> bukaPaket(paket), 170);
        });

        kotak.setOnLongClickListener(v -> {
            masukModeEdit();
            return true;
        });

        if (!diDock) {
            GridLayout.LayoutParams p = new GridLayout.LayoutParams();
            p.width = 0;
            p.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            kotak.setLayoutParams(p);
        }

        semuaIkon.add(kotak);
        return kotak;
    }

    private GradientDrawable kaca(int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.RECTANGLE);
        d.setCornerRadius(radius);
        d.setColor(Color.argb(70, 255, 255, 255));
        d.setStroke(dp(1), Color.argb(120, 255, 255, 255));
        return d;
    }

    private int dp(int nilai) {
        return Math.round(nilai * getResources().getDisplayMetrics().density);
    }
}
