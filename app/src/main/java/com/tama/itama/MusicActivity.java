package com.tama.itama;

import android.Manifest;
import android.app.Activity;
import android.content.ContentUris;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Locale;

public class MusicActivity extends Activity {

    private boolean gelap;
    private int BG, TEKS, ABU, GARIS, KARTU;
    private final int MERAH = Color.parseColor("#FA2D48");

    private LinearLayout daftarView;
    private TextView status, miniJudul, miniArtis, tombolPutarMini;
    private TextView besarJudul, besarArtis, tombolPutarBesar;
    private TextView waktuJalan, waktuSisa;
    private SeekBar garisLagu;
    private FrameLayout layarBesar;
    private MediaPlayer player;
    private final ArrayList<String> judulLagu = new ArrayList<>();
    private final ArrayList<String> artisLagu = new ArrayList<>();
    private final ArrayList<Uri> uriLagu = new ArrayList<>();
    private int indexSekarang = -1;
    private int tab = 3;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable detak = new Runnable() {
        @Override public void run() {
            segarkanGaris();
            handler.postDelayed(this, 500);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        gelap = (getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        BG = gelap ? Color.BLACK : Color.WHITE;
        TEKS = gelap ? Color.WHITE : Color.BLACK;
        ABU = Color.parseColor("#8E8E93");
        GARIS = gelap ? Color.parseColor("#2C2C2E")
                : Color.parseColor("#E5E5EA");
        KARTU = gelap ? Color.parseColor("#1C1C1E")
                : Color.parseColor("#F2F2F7");
        bangun();

        String izin = Build.VERSION.SDK_INT >= 33
                ? Manifest.permission.READ_MEDIA_AUDIO
                : Manifest.permission.READ_EXTERNAL_STORAGE;
        if (checkSelfPermission(izin) == PackageManager.PERMISSION_GRANTED) {
            muatLagu();
        } else {
            status.setText("Izinkan akses musik ya bung");
            requestPermissions(new String[]{izin}, 1);
        }
        handler.post(detak);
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

    private TextView sampul(int ukuran, int huruf) {
        TextView t = teks("♪", huruf, Color.WHITE, true);
        t.setGravity(Gravity.CENTER);
        GradientDrawable d = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{Color.parseColor("#FC5C7D"),
                        Color.parseColor("#FA2D48")});
        d.setCornerRadius(dp(ukuran / 6));
        t.setBackground(d);
        t.setLayoutParams(new LinearLayout.LayoutParams(dp(ukuran), dp(ukuran)));
        return t;
    }

    private void bangun() {
        FrameLayout bingkai = new FrameLayout(this);
        bingkai.setBackgroundColor(BG);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(48), dp(20), dp(170));

        String[] judulTab = {"Beranda", "Baru", "Radio", "Perpustakaan", "Cari"};
        LinearLayout atas = new LinearLayout(this);
        atas.setGravity(Gravity.CENTER_VERTICAL);
        atas.addView(teks(judulTab[tab], 34, TEKS, true),
                new LinearLayout.LayoutParams(0, -2, 1));
        TextView profil = teks("T", 16, Color.WHITE, true);
        profil.setGravity(Gravity.CENTER);
        GradientDrawable bulat = new GradientDrawable();
        bulat.setShape(GradientDrawable.OVAL);
        bulat.setColor(MERAH);
        profil.setBackground(bulat);
        atas.addView(profil, new LinearLayout.LayoutParams(dp(38), dp(38)));
        root.addView(atas);

        status = teks("", 15, ABU, false);
        status.setPadding(0, dp(4), 0, dp(10));
        root.addView(status);

        ScrollView scroll = new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);
        daftarView = new LinearLayout(this);
        daftarView.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(daftarView);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        bingkai.addView(root);

        bingkai.addView(pemutarMini());
        bingkai.addView(tabBar(judulTab));
        layarBesar = buatLayarBesar();
        layarBesar.setVisibility(View.GONE);
        bingkai.addView(layarBesar);
        setContentView(bingkai);
        gambarDaftar();
    }

    private LinearLayout pemutarMini() {
        LinearLayout mini = new LinearLayout(this);
        mini.setGravity(Gravity.CENTER_VERTICAL);
        mini.setBackground(latar(KARTU, 18));
        mini.setPadding(dp(10), dp(8), dp(14), dp(8));
        FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT);
        p.gravity = Gravity.BOTTOM;
        p.setMargins(dp(12), 0, dp(12), dp(96));
        mini.setLayoutParams(p);

        mini.addView(sampul(48, 24));
        LinearLayout nama = new LinearLayout(this);
        nama.setOrientation(LinearLayout.VERTICAL);
        nama.setPadding(dp(12), 0, 0, 0);
        miniJudul = teks("Belum ada lagu", 16, TEKS, true);
        miniJudul.setMaxLines(1);
        miniArtis = teks("Pilih lagu dari Perpustakaan", 14, ABU, false);
        miniArtis.setMaxLines(1);
        nama.addView(miniJudul);
        nama.addView(miniArtis);
        mini.addView(nama, new LinearLayout.LayoutParams(0, -2, 1));

        tombolPutarMini = teks("▶", 28, TEKS, false);
        tombolPutarMini.setPadding(dp(14), dp(6), dp(6), dp(6));
        tombolPutarMini.setOnClickListener(v -> jedaAtauLanjut());
        mini.addView(tombolPutarMini);
        TextView berikut = teks("⏭", 24, TEKS, false);
        berikut.setPadding(dp(8), dp(6), dp(4), dp(6));
        berikut.setOnClickListener(v -> putar(indexSekarang + 1));
        mini.addView(berikut);

        mini.setOnClickListener(v -> {
            if (indexSekarang >= 0) layarBesar.setVisibility(View.VISIBLE);
        });
        return mini;
    }

    private LinearLayout tabBar(String[] judulTab) {
        LinearLayout bawah = new LinearLayout(this);
        bawah.setBackground(latar(KARTU, 100));
        bawah.setPadding(dp(6), dp(6), dp(6), dp(6));
        FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT);
        p.gravity = Gravity.BOTTOM;
        p.setMargins(dp(12), 0, dp(12), dp(26));
        bawah.setLayoutParams(p);

        String[] ikon = {"▶", "▦", "📻", "♪", "⌕"};
        for (int i = 0; i < 5; i++) {
            final int idx = i;
            LinearLayout sel = new LinearLayout(this);
            sel.setOrientation(LinearLayout.VERTICAL);
            sel.setGravity(Gravity.CENTER);
            sel.setPadding(0, dp(6), 0, dp(6));
            if (tab == i) sel.setBackground(latar(gelap
                    ? Color.parseColor("#3A3A3C")
                    : Color.parseColor("#E5E5EA"), 100));
            int warna = tab == i ? MERAH : ABU;
            TextView ik = teks(ikon[i], 17, warna, false);
            ik.setGravity(Gravity.CENTER);
            TextView nama = teks(judulTab[i], 9, warna, false);
            nama.setGravity(Gravity.CENTER);
            sel.addView(ik);
            sel.addView(nama);
            sel.setOnClickListener(v -> {
                tab = idx;
                String judul = miniJudul.getText().toString();
                String artis = miniArtis.getText().toString();
                String putar = tombolPutarMini.getText().toString();
                bangun();
                miniJudul.setText(judul);
                miniArtis.setText(artis);
                tombolPutarMini.setText(putar);
                if (indexSekarang >= 0) {
                    besarJudul.setText(judulLagu.get(indexSekarang));
                    besarArtis.setText(artisLagu.get(indexSekarang));
                    tombolPutarBesar.setText(putar.equals("⏸") ? "⏸" : "▶");
                }
            });
            bawah.addView(sel, new LinearLayout.LayoutParams(0, -2, 1));
        }
        return bawah;
    }

    private FrameLayout buatLayarBesar() {
        FrameLayout layar = new FrameLayout(this);
        layar.setBackgroundColor(BG);
        LinearLayout kolom = new LinearLayout(this);
        kolom.setOrientation(LinearLayout.VERTICAL);
        kolom.setGravity(Gravity.CENTER_HORIZONTAL);
        kolom.setPadding(dp(36), dp(56), dp(36), dp(40));

        View pegangan = new View(this);
        pegangan.setBackground(latar(ABU, 100));
        LinearLayout.LayoutParams peganganP =
                new LinearLayout.LayoutParams(dp(38), dp(5));
        peganganP.bottomMargin = dp(34);
        kolom.addView(pegangan, peganganP);
        pegangan.setOnClickListener(v -> layar.setVisibility(View.GONE));

        kolom.addView(sampul(300, 130));

        besarJudul = teks("", 22, TEKS, true);
        besarJudul.setGravity(Gravity.CENTER);
        besarJudul.setPadding(0, dp(30), 0, dp(2));
        kolom.addView(besarJudul);
        besarArtis = teks("", 19, ABU, false);
        besarArtis.setGravity(Gravity.CENTER);
        kolom.addView(besarArtis);

        garisLagu = new SeekBar(this);
        LinearLayout.LayoutParams garisP = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        garisP.topMargin = dp(26);
        kolom.addView(garisLagu, garisP);
        garisLagu.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {
                    public void onProgressChanged(SeekBar s, int nilai,
                                                  boolean dariUser) {
                        if (dariUser && player != null) {
                            try { player.seekTo(nilai); }
                            catch (Exception ignored) { }
                        }
                    }
                    public void onStartTrackingTouch(SeekBar s) { }
                    public void onStopTrackingTouch(SeekBar s) { }
                });

        LinearLayout waktu = new LinearLayout(this);
        waktuJalan = teks("0:00", 12, ABU, false);
        waktuSisa = teks("-0:00", 12, ABU, false);
        waktuSisa.setGravity(Gravity.END);
        waktu.addView(waktuJalan, new LinearLayout.LayoutParams(0, -2, 1));
        waktu.addView(waktuSisa, new LinearLayout.LayoutParams(0, -2, 1));
        kolom.addView(waktu);

        LinearLayout kontrol = new LinearLayout(this);
        kontrol.setGravity(Gravity.CENTER);
        kontrol.setPadding(0, dp(24), 0, dp(24));
        TextView mundur = teks("⏮", 40, TEKS, false);
        mundur.setPadding(dp(26), 0, dp(26), 0);
        mundur.setOnClickListener(v -> putar(indexSekarang - 1));
        kontrol.addView(mundur);
        tombolPutarBesar = teks("▶", 62, TEKS, false);
        tombolPutarBesar.setPadding(dp(26), 0, dp(26), 0);
        tombolPutarBesar.setOnClickListener(v -> jedaAtauLanjut());
        kontrol.addView(tombolPutarBesar);
        TextView maju = teks("⏭", 40, TEKS, false);
        maju.setPadding(dp(26), 0, dp(26), 0);
        maju.setOnClickListener(v -> putar(indexSekarang + 1));
        kontrol.addView(maju);
        kolom.addView(kontrol);

        TextView tutup = teks("⌄", 30, ABU, false);
        tutup.setOnClickListener(v -> layar.setVisibility(View.GONE));
        kolom.addView(tutup);

        layar.addView(kolom);
        return layar;
    }

    private void gambarDaftar() {
        if (daftarView == null) return;
        daftarView.removeAllViews();
        if (tab != 3 && tab != 0) {
            TextView kosong = teks(tab == 2
                    ? "Radio belum bisa bung"
                    : "Belum ada isinya bung", 18, ABU, true);
            kosong.setGravity(Gravity.CENTER);
            kosong.setPadding(0, dp(70), 0, 0);
            daftarView.addView(kosong);
            return;
        }
        if (tab == 0) {
            TextView label = teks("Diputar Terakhir", 20, TEKS, true);
            label.setPadding(0, dp(8), 0, dp(10));
            daftarView.addView(label);
        }
        for (int i = 0; i < judulLagu.size(); i++) {
            final int idx = i;
            LinearLayout baris = new LinearLayout(this);
            baris.setGravity(Gravity.CENTER_VERTICAL);
            baris.setPadding(dp(2), dp(8), dp(2), dp(8));
            baris.addView(sampul(48, 24));
            LinearLayout nama = new LinearLayout(this);
            nama.setOrientation(LinearLayout.VERTICAL);
            nama.setPadding(dp(14), 0, 0, 0);
            TextView t1 = teks(judulLagu.get(i), 16,
                    i == indexSekarang ? MERAH : TEKS, false);
            t1.setMaxLines(1);
            TextView t2 = teks(artisLagu.get(i), 14, ABU, false);
            t2.setMaxLines(1);
            nama.addView(t1);
            nama.addView(t2);
            baris.addView(nama, new LinearLayout.LayoutParams(0, -2, 1));
            baris.addView(teks("•••", 16, ABU, true));
            baris.setOnClickListener(v -> putar(idx));
            daftarView.addView(baris);
            View garis = new View(this);
            garis.setBackgroundColor(GARIS);
            LinearLayout.LayoutParams gp = new LinearLayout.LayoutParams(-1, dp(1));
            gp.leftMargin = dp(64);
            daftarView.addView(garis, gp);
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
                MediaStore.Audio.Media.TITLE, MediaStore.Audio.Media.ARTIST};
        try (Cursor c = getContentResolver().query(koleksi, kolom,
                MediaStore.Audio.Media.IS_MUSIC + " != 0", null,
                MediaStore.Audio.Media.TITLE + " ASC")) {
            if (c != null) {
                while (c.moveToNext()) {
                    uriLagu.add(ContentUris.withAppendedId(koleksi, c.getLong(0)));
                    judulLagu.add(c.getString(1) == null
                            ? "Tanpa judul" : c.getString(1));
                    artisLagu.add(c.getString(2) == null
                            ? "Artis tidak dikenal" : c.getString(2));
                }
            }
        } catch (Exception e) {
            status.setText("Musik gagal dimuat");
            return;
        }
        status.setText(judulLagu.isEmpty()
                ? "Nggak ada lagu di HP bung" : judulLagu.size() + " lagu");
        gambarDaftar();
    }

    private void putar(int idx) {
        if (uriLagu.isEmpty()) return;
        if (idx < 0) idx = uriLagu.size() - 1;
        if (idx >= uriLagu.size()) idx = 0;
        indexSekarang = idx;
        final int laguIdx = idx;
        if (player != null) {
            player.release();
            player = null;
        }
        final MediaPlayer next = new MediaPlayer();
        player = next;
        miniJudul.setText(judulLagu.get(idx));
        miniArtis.setText(artisLagu.get(idx));
        besarJudul.setText(judulLagu.get(idx));
        besarArtis.setText(artisLagu.get(idx));
        gambarDaftar();
        try {
            next.setDataSource(this, uriLagu.get(idx));
            next.setOnPreparedListener(mp -> {
                if (player != next || isFinishing()) return;
                mp.start();
                tombolPutarMini.setText("⏸");
                tombolPutarBesar.setText("⏸");
                garisLagu.setMax(mp.getDuration());
            });
            next.setOnCompletionListener(mp -> {
                if (player == next) putar(indexSekarang + 1);
            });
            next.setOnErrorListener((mp, what, extra) -> {
                if (player == next) {
                    miniJudul.setText("Lagu gagal diputar");
                    tombolPutarMini.setText("▶");
                    tombolPutarBesar.setText("▶");
                    mp.release();
                    player = null;
                }
                return true;
            });
            next.prepareAsync();
        } catch (Exception e) {
            next.release();
            if (player == next) player = null;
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
                tombolPutarMini.setText("▶");
                tombolPutarBesar.setText("▶");
            } else {
                player.start();
                tombolPutarMini.setText("⏸");
                tombolPutarBesar.setText("⏸");
            }
        } catch (IllegalStateException ignored) { }
    }

    private String formatWaktu(int ms) {
        int detik = ms / 1000;
        return String.format(Locale.US, "%d:%02d", detik / 60, detik % 60);
    }

    private void segarkanGaris() {
        if (player == null || garisLagu == null) return;
        try {
            int posisi = player.getCurrentPosition();
            int total = player.getDuration();
            if (total > 0) {
                garisLagu.setMax(total);
                garisLagu.setProgress(posisi);
                waktuJalan.setText(formatWaktu(posisi));
                waktuSisa.setText("-" + formatWaktu(total - posisi));
            }
        } catch (Exception ignored) { }
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(detak);
        if (player != null) {
            player.release();
            player = null;
        }
        super.onDestroy();
    }
}
