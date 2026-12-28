package com.tama.itama;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.BatteryManager;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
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
    private boolean islandMelebar = false;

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

    private void bangunLayar() {
        islandMelebar = false;
        List<ResolveInfo> apps = ambilAplikasi();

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
        isi.setPadding(dp(20), dp(76), dp(20), dp(130));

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

        root.addView(buatDynamicIsland());

        setContentView(root);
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
        p.setMargins(0, dp(14), 0, 0);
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
