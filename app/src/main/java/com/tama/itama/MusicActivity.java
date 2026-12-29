package com.tama.itama;

import android.Manifest;
import android.app.Activity;
import android.content.ContentUris;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;

public class MusicActivity extends Activity {

    private LinearLayout daftarView;
    private TextView status;
    private TextView sekarang;
    private TextView tombolPutar;
    private MediaPlayer player;
    private final ArrayList<String> judulLagu = new ArrayList<>();
    private final ArrayList<String> artisLagu = new ArrayList<>();
    private final ArrayList<Uri> uriLagu = new ArrayList<>();
    private int indexSekarang = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.WHITE);
        root.setPadding(dp(20), dp(48), dp(20), dp(20));

        TextView judul = new TextView(this);
        judul.setText("Musik");
        judul.setTextSize(34);
        judul.setTextColor(Color.BLACK);
        judul.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(judul);

        status = new TextView(this);
        status.setTextSize(15);
        status.setTextColor(Color.parseColor("#8E8E93"));
        status.setPadding(0, dp(4), 0, dp(12));
        root.addView(status);

        ScrollView scroll = new ScrollView(this);
        daftarView = new LinearLayout(this);
        daftarView.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(daftarView);
        root.addView(scroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));

        sekarang = new TextView(this);
        sekarang.setText("Belum ada lagu diputar");
        sekarang.setTextSize(16);
        sekarang.setTextColor(Color.BLACK);
        sekarang.setTypeface(Typeface.DEFAULT_BOLD);
        sekarang.setPadding(0, dp(14), 0, dp(4));
        root.addView(sekarang);

        LinearLayout kontrol = new LinearLayout(this);
        String[] ikon = {"⏮", "▶", "⏭"};
        for (int i = 0; i < ikon.length; i++) {
            final int idx = i;
            TextView t = new TextView(this);
            t.setText(ikon[i]);
            t.setTextSize(30);
            t.setTextColor(Color.parseColor("#FA2D48"));
            t.setGravity(android.view.Gravity.CENTER);
            t.setPadding(0, dp(8), 0, dp(8));
            t.setOnClickListener(v -> {
                if (idx == 0) putar(indexSekarang - 1);
                if (idx == 1) jedaAtauLanjut();
                if (idx == 2) putar(indexSekarang + 1);
            });
            if (i == 1) tombolPutar = t;
            kontrol.addView(t, new LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        }
        root.addView(kontrol);
        setContentView(root);

        String izin = Build.VERSION.SDK_INT >= 33
                ? Manifest.permission.READ_MEDIA_AUDIO
                : Manifest.permission.READ_EXTERNAL_STORAGE;
        if (checkSelfPermission(izin) == PackageManager.PERMISSION_GRANTED) {
            muatLagu();
        } else {
            status.setText("Izinkan akses musik ya bung");
            requestPermissions(new String[]{izin}, 1);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
            String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            muatLagu();
        } else {
            status.setText("Akses musik ditolak bung");
        }
    }

    private void muatLagu() {
        judulLagu.clear();
        artisLagu.clear();
        uriLagu.clear();
        Uri koleksi = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
        String[] kolom = {MediaStore.Audio.Media._ID,
                MediaStore.Audio.Media.TITLE,
                MediaStore.Audio.Media.ARTIST};
        Cursor c = null;
        try {
            c = getContentResolver().query(koleksi, kolom,
                    MediaStore.Audio.Media.IS_MUSIC + " != 0", null,
                    MediaStore.Audio.Media.TITLE + " ASC");
            if (c != null) {
                while (c.moveToNext()) {
                    uriLagu.add(ContentUris.withAppendedId(koleksi, c.getLong(0)));
                    String judul = c.getString(1);
                    judulLagu.add(judul == null ? "Tanpa judul" : judul);
                    String artis = c.getString(2);
                    artisLagu.add(artis == null ? "Artis tidak dikenal" : artis);
                }
            }
        } catch (SecurityException e) {
            status.setText("Akses musik belum diizinkan");
            return;
        } catch (Exception e) {
            status.setText("Musik gagal dimuat");
            return;
        } finally {
            if (c != null) c.close();
        }

        status.setText(judulLagu.isEmpty()
                ? "Nggak ada lagu di HP bung"
                : judulLagu.size() + " lagu");
        daftarView.removeAllViews();
        for (int i = 0; i < judulLagu.size(); i++) {
            final int idx = i;
            LinearLayout baris = new LinearLayout(this);
            baris.setOrientation(LinearLayout.VERTICAL);
            baris.setPadding(dp(4), dp(10), dp(4), dp(10));

            TextView t1 = new TextView(this);
            t1.setText(judulLagu.get(i));
            t1.setTextSize(16);
            t1.setTextColor(Color.BLACK);
            baris.addView(t1);

            TextView t2 = new TextView(this);
            t2.setText(artisLagu.get(i));
            t2.setTextSize(13);
            t2.setTextColor(Color.parseColor("#8E8E93"));
            baris.addView(t2);

            baris.setOnClickListener(v -> putar(idx));
            daftarView.addView(baris);
        }
    }

    private void putar(int idx) {
        if (uriLagu.isEmpty()) return;
        if (idx < 0) idx = uriLagu.size() - 1;
        if (idx >= uriLagu.size()) idx = 0;
        indexSekarang = idx;
        final int laguIdx = idx;
        if (player != null) {
            try { player.reset(); } catch (Exception ignored) { }
            player.release();
            player = null;
        }
        final MediaPlayer next = new MediaPlayer();
        player = next;
        sekarang.setText("Memuat: " + judulLagu.get(idx));
        tombolPutar.setText("…");
        try {
            next.setDataSource(this, uriLagu.get(idx));
            next.setOnPreparedListener(mp -> {
                if (player != next || isFinishing()) return;
                mp.start();
                sekarang.setText(judulLagu.get(laguIdx));
                tombolPutar.setText("⏸");
            });
            next.setOnCompletionListener(mp -> {
                if (player == next && !uriLagu.isEmpty()) putar(indexSekarang + 1);
            });
            next.setOnErrorListener((mp, what, extra) -> {
                if (player == next) {
                    sekarang.setText("Lagu gagal diputar");
                    tombolPutar.setText("▶");
                    mp.release();
                    player = null;
                }
                return true;
            });
            next.prepareAsync();
        } catch (Exception e) {
            next.release();
            if (player == next) player = null;
            sekarang.setText("Lagu gagal diputar bung");
            tombolPutar.setText("▶");
        }
    }

    private void jedaAtauLanjut() {
        if (player == null) {
            putar(0);
            return;
        }
        try {
            if (player.isPlaying()) {
                player.pause();
                tombolPutar.setText("▶");
            } else {
                player.start();
                tombolPutar.setText("⏸");
            }
        } catch (IllegalStateException e) {
            tombolPutar.setText("▶");
        }
    }

    @Override
    protected void onDestroy() {
        if (player != null) {
            player.release();
            player = null;
        }
        super.onDestroy();
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }
}
