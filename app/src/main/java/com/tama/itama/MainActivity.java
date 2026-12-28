package com.tama.itama;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {

    private SharedPreferences prefs;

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
        // Balik dari pengaturan, gambar ulang biar
        // wallpaper dan nama aplikasi langsung nyesuaiin.
        bangunLayar();
    }

    private void bangunLayar() {
        List<ResolveInfo> apps = ambilAplikasi();

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.parseColor("#1B2A4A"));

        // Wallpaper pilihan dari pengaturan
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
                // Gambarnya udah nggak bisa dibaca,
                // biarin pake warna latar bawaan.
            }
        }

        LinearLayout isi = new LinearLayout(this);
        isi.setOrientation(LinearLayout.VERTICAL);
        isi.setPadding(dp(20), dp(56), dp(20), dp(130));

        TextView tanggal = new TextView(this);
        tanggal.setText(new SimpleDateFormat("EEEE, d MMMM", new Locale("id", "ID"))
                .format(new Date()));
        tanggal.setTextColor(Color.WHITE);
        tanggal.setTextSize(17);
        tanggal.setGravity(Gravity.CENTER);
        isi.addView(tanggal);

        TextView jam = new TextView(this);
        jam.setText(new SimpleDateFormat("HH.mm", Locale.getDefault()).format(new Date()));
        jam.setTextColor(Color.WHITE);
        jam.setTextSize(76);
        jam.setGravity(Gravity.CENTER);
        isi.addView(jam);

        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(4);
        grid.setPadding(0, dp(28), 0, 0);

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

        // Tombol pengaturan, kaca di pojok kanan atas
        TextView tombolPengaturan = new TextView(this);
        tombolPengaturan.setText("⚙️");
        tombolPengaturan.setTextSize(20);
        tombolPengaturan.setGravity(Gravity.CENTER);
        tombolPengaturan.setBackground(kaca(dp(22)));
        tombolPengaturan.setOnClickListener(v ->
                startActivity(new Intent(this, SettingsActivity.class)));

        FrameLayout.LayoutParams tombolParams = new FrameLayout.LayoutParams(dp(44), dp(44));
        tombolParams.gravity = Gravity.TOP | Gravity.END;
        tombolParams.setMargins(0, dp(48), dp(18), 0);
        root.addView(tombolPengaturan, tombolParams);

        setContentView(root);
    }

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
            Intent buka = pm.getLaunchIntentForPackage(paket);
            if (buka != null) {
                startActivity(buka);
            } else {
                Toast.makeText(this, "Nggak bisa dibuka bung",
                        Toast.LENGTH_SHORT).show();
            }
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
