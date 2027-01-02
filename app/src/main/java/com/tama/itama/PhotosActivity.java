package com.tama.itama;

import android.Manifest;
import android.app.Activity;
import android.content.ContentUris;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class PhotosActivity extends Activity {

    private boolean gelap;
    private int BG, TEKS, ABU, KARTU;
    private final int BIRU = Color.parseColor("#0A84FF");
    private GridLayout grid;
    private TextView status;
    private int tab = 0;
    private final ArrayList<Uri> daftarFoto = new ArrayList<>();
    private final ArrayList<Long> tanggalFoto = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        gelap = (getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        BG = gelap ? Color.BLACK : Color.WHITE;
        TEKS = gelap ? Color.WHITE : Color.BLACK;
        ABU = Color.parseColor("#8E8E93");
        KARTU = gelap ? Color.parseColor("#1C1C1E")
                : Color.parseColor("#F2F2F7");
        bangun();
        periksaIzinFoto();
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
        return getSharedPreferences("foto", MODE_PRIVATE);
    }

    private void bangun() {
        FrameLayout bingkai = new FrameLayout(this);
        bingkai.setBackgroundColor(BG);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(0, dp(48), 0, dp(104));

        String[] judulTab = {"Perpustakaan", "Koleksi", "Cari"};
        LinearLayout atas = new LinearLayout(this);
        atas.setGravity(Gravity.CENTER_VERTICAL);
        atas.setPadding(dp(20), 0, dp(20), dp(6));
        atas.addView(teks(judulTab[tab], 34, TEKS, true),
                new LinearLayout.LayoutParams(0, -2, 1));
        TextView profil = teks("T", 16, Color.WHITE, true);
        profil.setGravity(Gravity.CENTER);
        GradientDrawable bulat = new GradientDrawable();
        bulat.setShape(GradientDrawable.OVAL);
        bulat.setColor(Color.parseColor("#5E5CE6"));
        profil.setBackground(bulat);
        atas.addView(profil, new LinearLayout.LayoutParams(dp(38), dp(38)));
        root.addView(atas);

        status = teks("", 14, ABU, false);
        status.setPadding(dp(20), 0, dp(20), dp(10));
        root.addView(status);

        if (tab == 0) {
            ScrollView scroll = new ScrollView(this);
            scroll.setVerticalScrollBarEnabled(false);
            grid = new GridLayout(this);
            grid.setColumnCount(3);
            scroll.addView(grid);
            root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        } else {
            LinearLayout isi = new LinearLayout(this);
            isi.setOrientation(LinearLayout.VERTICAL);
            isi.setPadding(dp(20), 0, dp(20), 0);
            root.addView(isi, new LinearLayout.LayoutParams(-1, 0, 1));
            if (tab == 1) isiKoleksi(isi);
            else isiCari(isi);
        }

        bingkai.addView(root);
        bingkai.addView(tabBar(judulTab));
        setContentView(bingkai);
        gambarGrid();
    }

    private LinearLayout tabBar(String[] judulTab) {
        LinearLayout bawah = new LinearLayout(this);
        bawah.setBackground(latar(KARTU, 100));
        bawah.setPadding(dp(8), dp(6), dp(8), dp(6));
        FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT);
        p.gravity = Gravity.BOTTOM;
        p.setMargins(dp(16), 0, dp(16), dp(26));
        bawah.setLayoutParams(p);

        String[] ikon = {"▦", "❏", "⌕"};
        for (int i = 0; i < 3; i++) {
            final int idx = i;
            LinearLayout sel = new LinearLayout(this);
            sel.setOrientation(LinearLayout.VERTICAL);
            sel.setGravity(Gravity.CENTER);
            sel.setPadding(0, dp(6), 0, dp(6));
            if (tab == i) sel.setBackground(latar(gelap
                    ? Color.parseColor("#3A3A3C")
                    : Color.parseColor("#E5E5EA"), 100));
            int warna = tab == i ? BIRU : ABU;
            TextView ik = teks(ikon[i], 18, warna, false);
            ik.setGravity(Gravity.CENTER);
            TextView nama = teks(judulTab[i], 10, warna, false);
            nama.setGravity(Gravity.CENTER);
            sel.addView(ik);
            sel.addView(nama);
            sel.setOnClickListener(v -> {
                tab = idx;
                bangun();
            });
            bawah.addView(sel, new LinearLayout.LayoutParams(0, -2, 1));
        }
        return bawah;
    }

    private void isiKoleksi(LinearLayout isi) {
        String[][] koleksi = {
                {"♥", "Favorit"}, {"◷", "Terbaru"},
                {"🎬", "Video"}, {"🤳", "Swafoto"},
                {"📷", "Tangkapan Layar"}, {"🗑", "Baru Dihapus"}};
        LinearLayout kartu = new LinearLayout(this);
        kartu.setOrientation(LinearLayout.VERTICAL);
        kartu.setBackground(latar(KARTU, 16));
        isi.addView(kartu);
        for (int i = 0; i < koleksi.length; i++) {
            LinearLayout baris = new LinearLayout(this);
            baris.setGravity(Gravity.CENTER_VERTICAL);
            baris.setPadding(dp(16), dp(14), dp(16), dp(14));
            baris.addView(teks(koleksi[i][0], 18, BIRU, false));
            baris.addView(teks("   " + koleksi[i][1], 17, TEKS, false),
                    new LinearLayout.LayoutParams(0, -2, 1));
            baris.addView(teks("›", 22, ABU, false));
            baris.setOnClickListener(v -> {
                tab = 0;
                bangun();
            });
            kartu.addView(baris);
        }
    }

    private void isiCari(LinearLayout isi) {
        TextView kosong = teks("Cari Foto", 20, ABU, true);
        kosong.setGravity(Gravity.CENTER);
        kosong.setPadding(0, dp(80), 0, dp(8));
        isi.addView(kosong);
        TextView info = teks("Cari berdasarkan tempat, orang, atau benda",
                15, ABU, false);
        info.setGravity(Gravity.CENTER);
        isi.addView(info);
    }

    private void periksaIzinFoto() {
        if (Build.VERSION.SDK_INT >= 34) {
            boolean penuh = checkSelfPermission(
                    Manifest.permission.READ_MEDIA_IMAGES)
                    == PackageManager.PERMISSION_GRANTED;
            boolean terpilih = checkSelfPermission(
                    Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED)
                    == PackageManager.PERMISSION_GRANTED;
            if (penuh || terpilih) muatFoto();
            else requestPermissions(new String[]{
                    Manifest.permission.READ_MEDIA_IMAGES,
                    Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED}, 1);
        } else {
            String izin = Build.VERSION.SDK_INT >= 33
                    ? Manifest.permission.READ_MEDIA_IMAGES
                    : Manifest.permission.READ_EXTERNAL_STORAGE;
            if (checkSelfPermission(izin) == PackageManager.PERMISSION_GRANTED) {
                muatFoto();
            } else {
                requestPermissions(new String[]{izin}, 1);
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
            String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 1) periksaIzinFoto();
    }

    private void muatFoto() {
        daftarFoto.clear();
        tanggalFoto.clear();
        Uri koleksi = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
        String[] kolom = {MediaStore.Images.Media._ID,
                MediaStore.Images.Media.DATE_ADDED};
        try (Cursor c = getContentResolver().query(koleksi, kolom, null, null,
                MediaStore.Images.Media.DATE_ADDED + " DESC")) {
            if (c != null) {
                while (c.moveToNext() && daftarFoto.size() < 300) {
                    daftarFoto.add(ContentUris.withAppendedId(
                            koleksi, c.getLong(0)));
                    tanggalFoto.add(c.getLong(1) * 1000L);
                }
            }
        } catch (Exception e) {
            if (status != null) status.setText("Foto gagal dimuat");
            return;
        }
        if (status != null) {
            status.setText(daftarFoto.size() + " Foto");
        }
        gambarGrid();
    }

    private void gambarGrid() {
        if (grid == null) return;
        grid.removeAllViews();
        int ukuran = getResources().getDisplayMetrics().widthPixels / 3;
        for (int i = 0; i < daftarFoto.size(); i++) {
            final int idx = i;
            ImageView img = new ImageView(this);
            img.setScaleType(ImageView.ScaleType.CENTER_CROP);
            img.setBackgroundColor(Color.parseColor("#E5E5EA"));
            img.setImageURI(daftarFoto.get(i));
            GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
            lp.width = ukuran;
            lp.height = ukuran;
            lp.setMargins(dp(1), dp(1), dp(1), dp(1));
            img.setLayoutParams(lp);
            img.setOnClickListener(v -> tampilBesar(idx));
            grid.addView(img);
        }
    }

    private void tampilBesar(int idx) {
        Uri uri = daftarFoto.get(idx);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.BLACK);
        root.setPadding(dp(16), dp(48), dp(16), dp(28));

        LinearLayout atas = new LinearLayout(this);
        atas.setGravity(Gravity.CENTER_VERTICAL);
        TextView kembali = teks("‹", 30, Color.WHITE, false);
        kembali.setBackground(latar(Color.parseColor("#1C1C1E"), 100));
        kembali.setPadding(dp(16), dp(2), dp(16), dp(8));
        kembali.setOnClickListener(v -> bangun());
        atas.addView(kembali);
        LinearLayout tanggal = new LinearLayout(this);
        tanggal.setOrientation(LinearLayout.VERTICAL);
        tanggal.setGravity(Gravity.CENTER);
        String tgl = new SimpleDateFormat("d MMMM yyyy",
                new Locale("id", "ID")).format(new Date(tanggalFoto.get(idx)));
        String jam = new SimpleDateFormat("HH.mm", Locale.getDefault())
                .format(new Date(tanggalFoto.get(idx)));
        TextView t1 = teks(tgl, 16, Color.WHITE, true);
        t1.setGravity(Gravity.CENTER);
        TextView t2 = teks(jam, 13, ABU, false);
        t2.setGravity(Gravity.CENTER);
        tanggal.addView(t1);
        tanggal.addView(t2);
        atas.addView(tanggal, new LinearLayout.LayoutParams(0, -2, 1));
        TextView edit = teks("Edit", 16, Color.WHITE, false);
        edit.setBackground(latar(Color.parseColor("#1C1C1E"), 100));
        edit.setPadding(dp(16), dp(8), dp(16), dp(8));
        edit.setOnClickListener(v -> Toast.makeText(this,
                "Edit belum bisa bung", Toast.LENGTH_SHORT).show());
        atas.addView(edit);
        root.addView(atas);

        ImageView img = new ImageView(this);
        img.setScaleType(ImageView.ScaleType.FIT_CENTER);
        img.setImageURI(uri);
        root.addView(img, new LinearLayout.LayoutParams(-1, 0, 1));

        // Strip foto kecil di bawah
        HorizontalScrollView gulir = new HorizontalScrollView(this);
        gulir.setHorizontalScrollBarEnabled(false);
        LinearLayout strip = new LinearLayout(this);
        strip.setGravity(Gravity.CENTER_VERTICAL);
        strip.setPadding(0, dp(12), 0, dp(12));
        for (int i = 0; i < daftarFoto.size(); i++) {
            final int fotoIdx = i;
            ImageView kecil = new ImageView(this);
            kecil.setScaleType(ImageView.ScaleType.CENTER_CROP);
            kecil.setImageURI(daftarFoto.get(i));
            kecil.setAlpha(i == idx ? 1f : 0.45f);
            LinearLayout.LayoutParams kp =
                    new LinearLayout.LayoutParams(dp(34), dp(46));
            kp.setMargins(dp(2), 0, dp(2), 0);
            kecil.setLayoutParams(kp);
            kecil.setOnClickListener(v -> tampilBesar(fotoIdx));
            strip.addView(kecil);
        }
        gulir.addView(strip);
        root.addView(gulir);

        // Bar alat: bagikan, hati, info, hapus
        LinearLayout alat = new LinearLayout(this);
        alat.setGravity(Gravity.CENTER);
        alat.setBackground(latar(Color.parseColor("#1C1C1E"), 100));
        alat.setPadding(dp(10), dp(10), dp(10), dp(10));
        boolean favorit = prefs().getBoolean("fav_" + uri, false);

        TextView bagikan = teks("⇪", 22, Color.WHITE, false);
        bagikan.setGravity(Gravity.CENTER);
        bagikan.setOnClickListener(v -> {
            Intent kirim = new Intent(Intent.ACTION_SEND);
            kirim.setType("image/*");
            kirim.putExtra(Intent.EXTRA_STREAM, uri);
            kirim.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(kirim, "Bagikan Foto"));
        });
        alat.addView(bagikan, new LinearLayout.LayoutParams(0, -2, 1));

        TextView hati = teks(favorit ? "♥" : "♡", 24,
                favorit ? Color.parseColor("#FF2D55") : Color.WHITE, false);
        hati.setGravity(Gravity.CENTER);
        hati.setOnClickListener(v -> {
            prefs().edit().putBoolean("fav_" + uri, !favorit).apply();
            tampilBesar(idx);
        });
        alat.addView(hati, new LinearLayout.LayoutParams(0, -2, 1));

        TextView info = teks("ⓘ", 22, Color.WHITE, false);
        info.setGravity(Gravity.CENTER);
        info.setOnClickListener(v -> Toast.makeText(this, tgl + " " + jam,
                Toast.LENGTH_SHORT).show());
        alat.addView(info, new LinearLayout.LayoutParams(0, -2, 1));

        TextView hapus = teks("🗑", 20, Color.WHITE, false);
        hapus.setGravity(Gravity.CENTER);
        hapus.setOnClickListener(v -> Toast.makeText(this,
                "Hapus dari aplikasi galeri HP ya bung",
                Toast.LENGTH_SHORT).show());
        alat.addView(hapus, new LinearLayout.LayoutParams(0, -2, 1));
        root.addView(alat);

        setContentView(root);
    }
}
