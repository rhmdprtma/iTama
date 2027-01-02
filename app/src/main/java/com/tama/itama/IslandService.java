package com.tama.itama;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class IslandService extends Service {

    private WindowManager wm;
    private TextView island;
    private WindowManager.LayoutParams params;
    private int keadaan = 0; // 0 kecil, 1 melebar, 2 gede
    private final Handler handler = new Handler(Looper.getMainLooper());
    private BroadcastReceiver penerimaBaterai;
    private final Runnable susutNanti = () -> ubahKeadaan(0);

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (island == null) {
            bangunIsland();
            daftarPenerimaBaterai();
        }
        if (intent != null && intent.getAction() != null) {
            switch (intent.getAction()) {
                case "com.tama.itama.NOTIF_MASUK":
                    tampilNotifikasi();
                    break;
                case "com.tama.itama.MUSIK":
                    tampilMusik();
                    break;
                case "com.tama.itama.MUSIK_BERHENTI":
                    handler.removeCallbacks(susutNanti);
                    ubahKeadaan(0);
                    break;
            }
        }
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
        if (penerimaBaterai != null) {
            try { unregisterReceiver(penerimaBaterai); } catch (Exception e) { }
        }
        if (island != null && wm != null) {
            try { wm.removeView(island); } catch (Exception e) { }
            island = null;
        }
    }

    private void bangunIsland() {
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);

        island = new TextView(this);
        island.setTextColor(Color.WHITE);
        island.setGravity(Gravity.CENTER);
        island.setTypeface(Typeface.DEFAULT_BOLD);
        island.setPadding(dp(16), dp(6), dp(16), dp(6));
        island.setMaxLines(3);
        island.setEllipsize(TextUtils.TruncateAt.END);

        GradientDrawable pil = new GradientDrawable();
        pil.setShape(GradientDrawable.RECTANGLE);
        pil.setCornerRadius(dp(40));
        pil.setColor(Color.BLACK);
        island.setBackground(pil);

        int jenis = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;

        params = new WindowManager.LayoutParams(
                dp(126), dp(36), jenis,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        params.y = dp(10);

        pasangSentuhan();
        tampilKecil();
        wm.addView(island, params);
    }

    private void pasangSentuhan() {
        island.setOnTouchListener(new View.OnTouchListener() {
            private float awalY;
            private long awalWaktu;
            private boolean sudahGeser;

            @Override
            public boolean onTouch(View v, MotionEvent e) {
                if (e.getAction() == MotionEvent.ACTION_DOWN) {
                    awalY = e.getRawY();
                    awalWaktu = System.currentTimeMillis();
                    sudahGeser = false;
                    return true;
                }
                if (e.getAction() == MotionEvent.ACTION_MOVE) {
                    if (awalY - e.getRawY() > dp(24)) {
                        sudahGeser = true;
                    }
                    return true;
                }
                if (e.getAction() == MotionEvent.ACTION_UP) {
                    long lama = System.currentTimeMillis() - awalWaktu;
                    handler.removeCallbacks(susutNanti);
                    if (sudahGeser) {
                        ubahKeadaan(0);
                    } else if (lama >= 450) {
                        ubahKeadaan(2);
                    } else {
                        ubahKeadaan(keadaan == 0 ? 1 : 0);
                    }
                    return true;
                }
                return false;
            }
        });
    }

    private void ubahKeadaan(int baru) {
        keadaan = baru;
        int lebar = baru == 0 ? lebarKecil() : baru == 1 ? dp(320) : dp(340);
        int tinggi = baru == 0 ? dp(36) : baru == 1 ? dp(92) : dp(150);
        animasiUkuran(lebar, tinggi);
        if (baru == 0) {
            tampilKecil();
        } else if (baru == 1) {
            island.setTextSize(17);
            if (NotifService.adaMusik) {
                island.setText("♪ " + NotifService.lagu
                        + "\n" + NotifService.artis);
            } else {
                island.setText("iTama\n" + jam() + "  •  " + baterai());
            }
        } else {
            island.setTextSize(16);
            if (NotifService.adaMusik) {
                island.setText("♪ " + NotifService.lagu
                        + "\n" + NotifService.artis
                        + "\n" + jam() + "  •  " + baterai());
            } else {
                island.setText("iTama\n" + jam() + "  •  " + baterai()
                        + "\nGeser ke atas buat nyusut");
            }
        }
    }

    private int lebarKecil() {
        return NotifService.adaMusik ? dp(210) : dp(126);
    }

    // Musik jalan/ganti lagu
    private void tampilMusik() {
        if (keadaan == 0) {
            animasiUkuran(lebarKecil(), dp(36));
            tampilKecil();
        } else {
            ubahKeadaan(keadaan);
        }
    }

    // Notifikasi masuk: melebar, tampilin, nyusut sendiri
    private void tampilNotifikasi() {
        String judul = NotifService.judulTerakhir;
        String isi = NotifService.isiTerakhir;
        if (judul.isEmpty() && isi.isEmpty()) return;

        handler.removeCallbacks(susutNanti);
        keadaan = 1;
        animasiUkuran(dp(320), dp(92));
        island.setTextSize(16);
        if (isi.isEmpty()) {
            island.setText("🔔 " + judul);
        } else if (judul.isEmpty()) {
            island.setText("🔔 " + isi);
        } else {
            island.setText("🔔 " + judul + "\n" + isi);
        }
        handler.postDelayed(susutNanti, 4000);
    }

    private void tampilKecil() {
        island.setTextSize(13);
        if (NotifService.adaMusik) {
            island.setMaxLines(1);
            island.setText("♪  " + NotifService.lagu);
        } else {
            island.setMaxLines(3);
            island.setText("●  " + jam());
        }
    }

    private void animasiUkuran(final int lebarAkhir, final int tinggiAkhir) {
        final int lebarAwal = params.width;
        final int tinggiAwal = params.height;
        final long mulai = System.currentTimeMillis();
        final DecelerateInterpolator lembut = new DecelerateInterpolator();

        handler.post(new Runnable() {
            @Override
            public void run() {
                float t = (System.currentTimeMillis() - mulai) / 380f;
                if (t >= 1f) t = 1f;
                float f = lembut.getInterpolation(t);
                params.width = Math.round(lebarAwal + (lebarAkhir - lebarAwal) * f);
                params.height = Math.round(tinggiAwal + (tinggiAkhir - tinggiAwal) * f);
                try { wm.updateViewLayout(island, params); } catch (Exception e) { }
                if (t < 1f) handler.postDelayed(this, 16);
            }
        });
    }

    private void daftarPenerimaBaterai() {
        penerimaBaterai = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                if (Intent.ACTION_POWER_CONNECTED.equals(intent.getAction())) {
                    handler.removeCallbacks(susutNanti);
                    keadaan = 1;
                    animasiUkuran(dp(320), dp(92));
                    island.setTextSize(20);
                    island.setText("⚡ " + baterai());
                    handler.postDelayed(susutNanti, 3000);
                }
            }
        };
        IntentFilter saringan = new IntentFilter(Intent.ACTION_POWER_CONNECTED);
        registerReceiver(penerimaBaterai, saringan);
    }

    private String jam() {
        return new SimpleDateFormat("HH.mm", Locale.getDefault()).format(new Date());
    }

    private String baterai() {
        Intent status = registerReceiver(null,
                new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if (status == null) return "🔋 ?";
        int level = status.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
        int skala = status.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
        int persen = Math.round(level * 100f / skala);
        int ngecas = status.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
        boolean lagiNgecas = ngecas == BatteryManager.BATTERY_STATUS_CHARGING
                || ngecas == BatteryManager.BATTERY_STATUS_FULL;
        return (lagiNgecas ? "⚡ " : "🔋 ") + persen + "%";
    }

    private int dp(int nilai) {
        return Math.round(nilai * getResources().getDisplayMetrics().density);
    }
}
