package com.tama.itama;

import android.animation.ValueAnimator;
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
import android.media.AudioManager;
import android.net.Uri;
import android.net.wifi.WifiManager;
import android.os.BatteryManager;
import android.os.Bundle;
import android.os.Environment;
import android.os.StatFs;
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
    private FrameLayout panelKontrol;
    private FrameLayout panelCari;
    private FrameLayout panelKunci;
    private FrameLayout panelBantu;
    private FrameLayout panelFolder;
    private LinearLayout daftarCari;
    private LinearLayout daftarFolder;
    private TextView judulFolder;
    private List<ResolveInfo> semuaApps = new ArrayList<>();
    private float sentuhAwalY = 0f;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("itama", MODE_PRIVATE);
        UpdateChecker.cek(this);
        bangunLayar();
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

    private void bangunLayar() {
        sembunyikanBarAndroid();
        islandMelebar = false;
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
        isi.setPadding(dp(20), dp(76), dp(20), dp(190));

        TextView tanggal = new TextView(this);
        tanggal.setText(new SimpleDateFormat("EEEE, d MMMM", new Locale("id", "ID"))
                .format(new Date()));
        tanggal.setTextColor(Color.WHITE);
        tanggal.setTextSize(17);
        tanggal.setGravity(Gravity.CENTER);
        isi.addView(tanggal);

        TextView jam = new TextView(this);
        jam.setText(jamSekarang());
        jam.setTextColor(Color.WHITE);
        jam.setTextSize(76);
        jam.setGravity(Gravity.CENTER);
        isi.addView(jam);

        isi.addView(buatBarisWidget());

        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(4);
        grid.setPadding(0, dp(28), 0, 0);
        grid.addView(buatIkonFolder("Sosial", "💬", "Sosial & Chat"));
        grid.addView(buatIkonFolder("Hiburan", "🎬", "Hiburan"));
        grid.addView(buatIkonFolder("Internet", "🌐", "Internet"));
        grid.addView(buatIkonFolder("Alat", "🧰", "Alat"));
        for (ResolveInfo app : apps) {
            grid.addView(buatIkon(app, false));
        }
        isi.addView(grid);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(isi);
        root.addView(scroll, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout dock = new LinearLayout(this);
        dock.setOrientation(LinearLayout.HORIZONTAL);
        dock.setGravity(Gravity.CENTER);
        dock.setPadding(dp(14), dp(12), dp(14), dp(12));
        dock.setBackground(kaca(dp(34)));
        for (int i = 0; i < Math.min(4, apps.size()); i++) {
            dock.addView(buatIkon(apps.get(i), true));
        }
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

        int jumlahHalaman = Math.max(1, (apps.size() + 23) / 24);
        StringBuilder titik = new StringBuilder();
        for (int i = 0; i < jumlahHalaman; i++) {
            titik.append(i == 0 ? "● " : "○ ");
        }
        TextView titikHalaman = new TextView(this);
        titikHalaman.setText(titik.toString().trim());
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

        TextView tombolPengaturan = tombolKaca("⚙️");
        tombolPengaturan.setOnClickListener(v ->
                startActivity(new Intent(this, SettingsActivity.class)));
        FrameLayout.LayoutParams tombolParams =
                new FrameLayout.LayoutParams(dp(44), dp(44));
        tombolParams.gravity = Gravity.TOP | Gravity.END;
        tombolParams.setMargins(0, dp(48), dp(18), 0);
        root.addView(tombolPengaturan, tombolParams);

        TextView tombolKontrol = tombolKaca("🎛️");
        tombolKontrol.setOnClickListener(v -> tampilPanelKontrol());
        FrameLayout.LayoutParams kontrolParams =
                new FrameLayout.LayoutParams(dp(44), dp(44));
        kontrolParams.gravity = Gravity.TOP | Gravity.START;
        kontrolParams.setMargins(dp(18), dp(48), 0, 0);
        root.addView(tombolKontrol, kontrolParams);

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

        TextView statusKanan = new TextView(this);
        statusKanan.setText("▂▄▆█  " + (wifiNyala() ? "🛜  " : "") + baterai());
        statusKanan.setTextColor(Color.WHITE);
        statusKanan.setTextSize(13);
        statusKanan.setTypeface(Typeface.DEFAULT_BOLD);
        FrameLayout.LayoutParams statusParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        statusParams.gravity = Gravity.TOP | Gravity.END;
        statusParams.setMargins(0, dp(16), dp(26), 0);
        root.addView(statusKanan, statusParams);

        root.addView(buatDynamicIsland());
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

    // ---------- Folder ----------

    private LinearLayout buatIkonFolder(String nama, String emoji, String kelompok) {
        LinearLayout kotak = new LinearLayout(this);
        kotak.setOrientation(LinearLayout.VERTICAL);
        kotak.setGravity(Gravity.CENTER_HORIZONTAL);
        kotak.setPadding(dp(6), dp(8), dp(6), dp(8));

        TextView ikon = new TextView(this);
        ikon.setText(emoji);
        ikon.setTextSize(28);
        ikon.setGravity(Gravity.CENTER);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(16));
        bg.setColor(Color.argb(110, 255, 255, 255));
        bg.setStroke(dp(1), Color.argb(140, 255, 255, 255));
        ikon.setBackground(bg);
        kotak.addView(ikon, new LinearLayout.LayoutParams(dp(60), dp(60)));

        TextView label = new TextView(this);
        label.setText(nama);
        label.setTextColor(Color.WHITE);
        label.setTextSize(11);
        label.setGravity(Gravity.CENTER);
        label.setPadding(0, dp(5), 0, 0);
        kotak.addView(label);

        kotak.setOnClickListener(v -> tampilFolder(nama, kelompok));

        GridLayout.LayoutParams p = new GridLayout.LayoutParams();
        p.width = 0;
        p.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
        kotak.setLayoutParams(p);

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
        tombol.setTextColor(Color.WHITE);
        tombol.setTextSize(30);
        tombol.setGravity(Gravity.CENTER);
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(Color.argb(150, 30, 30, 40));
        bg.setStroke(dp(1), Color.argb(160, 255, 255, 255));
        tombol.setBackground(bg);
        tombol.setElevation(dp(10));

        FrameLayout.LayoutParams p =
                new FrameLayout.LayoutParams(dp(58), dp(58));
        p.gravity = Gravity.CENTER_VERTICAL | Gravity.END;
        p.setMargins(0, 0, dp(10), 0);
        tombol.setLayoutParams(p);

        tombol.setOnTouchListener(new View.OnTouchListener() {
            private float awalX, awalY, tombolX, tombolY;
            private boolean bergerak;

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        awalX = event.getRawX();
                        awalY = event.getRawY();
                        tombolX = v.getX();
                        tombolY = v.getY();
                        bergerak = false;
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        float dx = event.getRawX() - awalX;
                        float dy = event.getRawY() - awalY;
                        if (Math.abs(dx) > dp(8) || Math.abs(dy) > dp(8)) {
                            bergerak = true;
                        }
                        v.setX(tombolX + dx);
                        v.setY(tombolY + dy);
                        return true;
                    case MotionEvent.ACTION_UP:
                        if (!bergerak) {
                            tampilPanelBantu();
                        }
                        return true;
                }
                return false;
            }
        });

        return tombol;
    }

    private FrameLayout buatPanelBantu() {
        FrameLayout lapisan = new FrameLayout(this);
        lapisan.setBackgroundColor(Color.argb(110, 0, 0, 0));
        lapisan.setOnClickListener(v -> sembunyiPanelBantu());

        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(24), dp(24), dp(24), dp(24));
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(36));
        bg.setColor(Color.argb(225, 35, 37, 52));
        bg.setStroke(dp(1), Color.argb(110, 255, 255, 255));
        panel.setBackground(bg);
        panel.setOnClickListener(v -> { });

        LinearLayout baris1 = barisKontrol();
        baris1.addView(saklarKontrol("🔒", "Kunci", false, v -> {
            sembunyiPanelBantu();
            tampilPanelKunci();
        }));
        baris1.addView(saklarKontrol("🎛️", "Kontrol", false, v -> {
            sembunyiPanelBantu();
            tampilPanelKontrol();
        }));
        baris1.addView(saklarKontrol("🔍", "Cari", false, v -> {
            sembunyiPanelBantu();
            tampilPanelCari();
        }));
        panel.addView(baris1);

        LinearLayout baris2 = barisKontrol();
        baris2.addView(saklarKontrol("⚙️", "Atur", false, v -> {
            sembunyiPanelBantu();
            startActivity(new Intent(this, SettingsActivity.class));
        }));
        baris2.addView(saklarKontrol("🔦", "Senter", senterNyala, v -> {
            gantiSenter();
            sembunyiPanelBantu();
        }));
        baris2.addView(saklarKontrol("↩️", "Asli", false, v -> {
            sembunyiPanelBantu();
            kembaliTampilanAsli();
        }));
        panel.addView(baris2);

        FrameLayout.LayoutParams panelParams = new FrameLayout.LayoutParams(
                dp(300), ViewGroup.LayoutParams.WRAP_CONTENT);
        panelParams.gravity = Gravity.CENTER;
        lapisan.addView(panel, panelParams);

        return lapisan;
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

    // ---------- Layar Kunci ----------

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
        gelap.setBackgroundColor(Color.argb(90, 0, 0, 0));
        lapisan.addView(gelap, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout kolom = new LinearLayout(this);
        kolom.setOrientation(LinearLayout.VERTICAL);
        kolom.setGravity(Gravity.CENTER_HORIZONTAL);
        kolom.setPadding(dp(24), dp(90), dp(24), dp(40));

        TextView kunci = new TextView(this);
        kunci.setText("🔒");
        kunci.setTextSize(22);
        kunci.setGravity(Gravity.CENTER);
        kolom.addView(kunci);

        TextView tanggal = new TextView(this);
        tanggal.setText(new SimpleDateFormat("EEEE, d MMMM", new Locale("id", "ID"))
                .format(new Date()));
        tanggal.setTextColor(Color.WHITE);
        tanggal.setTextSize(20);
        tanggal.setTypeface(Typeface.DEFAULT_BOLD);
        tanggal.setGravity(Gravity.CENTER);
        tanggal.setPadding(0, dp(18), 0, 0);
        kolom.addView(tanggal);

        TextView jam = new TextView(this);
        jam.setText(jamSekarang());
        jam.setTextColor(Color.WHITE);
        jam.setTextSize(92);
        jam.setTypeface(Typeface.DEFAULT_BOLD);
        jam.setGravity(Gravity.CENTER);
        kolom.addView(jam);

        TextView bateraiTeks = new TextView(this);
        bateraiTeks.setText(baterai());
        bateraiTeks.setTextColor(Color.parseColor("#D6DCFF"));
        bateraiTeks.setTextSize(15);
        bateraiTeks.setGravity(Gravity.CENTER);
        kolom.addView(bateraiTeks);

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
        senterLp.setMargins(0, 0, dp(90), 0);
        barisTombol.addView(senter, senterLp);

        TextView kamera = tombolKaca("📷");
        kamera.setTextSize(24);
        kamera.setOnClickListener(v -> {
            try {
                startActivity(new Intent("android.media.action.IMAGE_CAPTURE"));
            } catch (Exception e) {
                Toast.makeText(this, "Kamera nggak ketemu bung",
                        Toast.LENGTH_SHORT).show();
            }
        });
        barisTombol.addView(kamera, new LinearLayout.LayoutParams(dp(56), dp(56)));
        kolom.addView(barisTombol);

        TextView petunjuk = new TextView(this);
        petunjuk.setText("Geser ke atas untuk membuka");
        petunjuk.setTextColor(Color.WHITE);
        petunjuk.setTextSize(13);
        petunjuk.setGravity(Gravity.CENTER);
        petunjuk.setPadding(0, dp(26), 0, dp(14));
        kolom.addView(petunjuk);

        View garis = new View(this);
        GradientDrawable bgGaris = new GradientDrawable();
        bgGaris.setCornerRadius(dp(3));
        bgGaris.setColor(Color.WHITE);
        garis.setBackground(bgGaris);
        LinearLayout.LayoutParams garisLp =
                new LinearLayout.LayoutParams(dp(140), dp(5));
        garisLp.gravity = Gravity.CENTER_HORIZONTAL;
        kolom.addView(garis, garisLp);

        lapisan.addView(kolom, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        lapisan.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                sentuhAwalY = event.getY();
                return true;
            }
            if (event.getAction() == MotionEvent.ACTION_UP) {
                float geser = sentuhAwalY - event.getY();
                if (geser > dp(90)) {
                    sembunyiPanelKunci();
                }
                return true;
            }
            return true;
        });

        return lapisan;
    }

    private void tampilPanelKunci() {
        panelKunci.setVisibility(View.VISIBLE);
        panelKunci.setAlpha(0f);
        panelKunci.animate().alpha(1f).setDuration(300).start();
    }

    private void sembunyiPanelKunci() {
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
                        Intent buka = getPackageManager()
                                .getLaunchIntentForPackage(paket);
                        if (buka != null) startActivity(buka);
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

        baris.setOnClickListener(v -> {
            Intent buka = pm.getLaunchIntentForPackage(paket);
            if (buka != null) startActivity(buka);
        });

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
        lapisan.setBackgroundColor(Color.argb(235, 22, 24, 38));
        lapisan.setOnClickListener(v -> sembunyiPanelKontrol());

        LinearLayout kolom = new LinearLayout(this);
        kolom.setOrientation(LinearLayout.VERTICAL);
        kolom.setPadding(dp(22), dp(54), dp(22), dp(30));
        kolom.setOnClickListener(v -> { });

        // Baris atas: + dan power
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

        // Pil Wi-Fi/Data + kartu musik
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

        // Baris lingkaran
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

        // Pil Fokus + senter + kamera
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
        barisFokus.addView(saklarKontrol("📷", "Kamera", false, v -> {
            try {
                startActivity(new Intent("android.media.action.IMAGE_CAPTURE"));
            } catch (Exception e) {
                Toast.makeText(this, "Kamera nggak ketemu bung",
                        Toast.LENGTH_SHORT).show();
            }
        }));
        kolom.addView(barisFokus);

        // Kapsul tegak kecerahan + volume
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

        // Kembali ke tampilan asli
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

        TextView lingkaran = new TextView(this);
        lingkaran.setText(ikon);
        lingkaran.setTextSize(24);
        lingkaran.setGravity(Gravity.CENTER);
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(nyala
                ? Color.parseColor("#0A84FF")
                : Color.argb(90, 255, 255, 255));
        lingkaran.setBackground(bg);
        kotak.addView(lingkaran, new LinearLayout.LayoutParams(dp(62), dp(62)));

        TextView label = new TextView(this);
        label.setText(nama);
        label.setTextColor(Color.WHITE);
        label.setTextSize(11);
        label.setGravity(Gravity.CENTER);
        label.setPadding(0, dp(6), 0, 0);
        kotak.addView(label);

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

    private void gantiSenter() {
        try {
            CameraManager kamera =
                    (CameraManager) getSystemService(Context.CAMERA_SERVICE);
            String id = kamera.getCameraIdList()[0];
            senterNyala = !senterNyala;
            kamera.setTorchMode(id, senterNyala);
        } catch (Exception e) {
            Toast.makeText(this, "Senter nggak bisa bung",
                    Toast.LENGTH_SHORT).show();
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
        island.setText("●  " + jamSekarang());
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

    private String baterai() {
        Intent status = registerReceiver(null,
                new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if (status == null) return "🔋 ?";
        int level = status.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
        int skala = status.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
        int persen = Math.round(level * 100f / skala);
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
        ikon.setImageDrawable(app.loadIcon(pm));
        ikon.setBackground(kaca(dp(16)));
        ikon.setPadding(dp(4), dp(4), dp(4), dp(4));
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
            v.animate().scaleX(0.82f).scaleY(0.82f).setDuration(90)
                    .withEndAction(() -> v.animate()
                            .scaleX(1f).scaleY(1f).setDuration(160).start())
                    .start();
            Intent buka = pm.getLaunchIntentForPackage(paket);
            if (buka != null) {
                v.postDelayed(() -> startActivity(buka), 170);
            } else {
                Toast.makeText(this, "Nggak bisa dibuka bung",
                        Toast.LENGTH_SHORT).show();
            }
        });

        kotak.setOnLongClickListener(v -> {
            menuIkon(nama, paket);
            return true;
        });

        if (!diDock) {
            GridLayout.LayoutParams p = new GridLayout.LayoutParams();
            p.width = 0;
            p.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            kotak.setLayoutParams(p);
        }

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
