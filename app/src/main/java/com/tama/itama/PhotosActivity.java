package com.tama.itama;

import android.Manifest;
import android.app.Activity;
import android.content.ContentUris;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.Gravity;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;

public class PhotosActivity extends Activity {

    private GridLayout grid;
    private TextView status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.WHITE);
        root.setPadding(dp(16), dp(48), dp(16), dp(16));

        TextView judul = new TextView(this);
        judul.setText("Foto");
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
        grid = new GridLayout(this);
        grid.setColumnCount(3);
        scroll.addView(grid);
        root.addView(scroll);
        setContentView(root);

        periksaIzinFoto();
    }

    private void periksaIzinFoto() {
        if (Build.VERSION.SDK_INT >= 34) {
            boolean penuh = checkSelfPermission(Manifest.permission.READ_MEDIA_IMAGES)
                    == PackageManager.PERMISSION_GRANTED;
            boolean terpilih = checkSelfPermission(
                    Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED)
                    == PackageManager.PERMISSION_GRANTED;
            if (penuh || terpilih) {
                muatFoto();
            } else {
                status.setText("Pilih akses foto yang ingin diberikan");
                requestPermissions(new String[]{
                        Manifest.permission.READ_MEDIA_IMAGES,
                        Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED
                }, 1);
            }
        } else {
            String izin = Build.VERSION.SDK_INT >= 33
                    ? Manifest.permission.READ_MEDIA_IMAGES
                    : Manifest.permission.READ_EXTERNAL_STORAGE;
            if (checkSelfPermission(izin) == PackageManager.PERMISSION_GRANTED) {
                muatFoto();
            } else {
                status.setText("Izinkan akses foto ya bung");
                requestPermissions(new String[]{izin}, 1);
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
            String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 1) {
            periksaHasilIzinFoto();
        }
    }

    private void periksaHasilIzinFoto() {
        boolean diizinkan;
        if (Build.VERSION.SDK_INT >= 34) {
            diizinkan = checkSelfPermission(Manifest.permission.READ_MEDIA_IMAGES)
                    == PackageManager.PERMISSION_GRANTED
                    || checkSelfPermission(
                    Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED)
                    == PackageManager.PERMISSION_GRANTED;
        } else {
            String izin = Build.VERSION.SDK_INT >= 33
                    ? Manifest.permission.READ_MEDIA_IMAGES
                    : Manifest.permission.READ_EXTERNAL_STORAGE;
            diizinkan = checkSelfPermission(izin) == PackageManager.PERMISSION_GRANTED;
        }
        if (diizinkan) muatFoto();
        else status.setText("Akses foto ditolak bung");
    }

    private void muatFoto() {
        ArrayList<Uri> daftar = new ArrayList<>();
        Uri koleksi = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
        String[] kolom = {MediaStore.Images.Media._ID};
        Cursor c = null;
        try {
            c = getContentResolver().query(koleksi, kolom, null, null,
                    MediaStore.Images.Media.DATE_ADDED + " DESC");
            if (c != null) {
                while (c.moveToNext() && daftar.size() < 99) {
                    long id = c.getLong(0);
                    daftar.add(ContentUris.withAppendedId(koleksi, id));
                }
            }
        } catch (SecurityException e) {
            status.setText("Izin foto berubah. Buka ulang dan pilih akses foto.");
            return;
        } catch (Exception e) {
            status.setText("Foto gagal dimuat");
            return;
        } finally {
            if (c != null) c.close();
        }

        status.setText(daftar.size() + " foto terbaru");
        grid.removeAllViews();
        int ukuran = (getResources().getDisplayMetrics().widthPixels
                - dp(32) - dp(8)) / 3;

        for (Uri uri : daftar) {
            ImageView img = new ImageView(this);
            img.setScaleType(ImageView.ScaleType.CENTER_CROP);
            img.setBackgroundColor(Color.parseColor("#E5E5EA"));
            img.setImageURI(uri);
            GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
            lp.width = ukuran;
            lp.height = ukuran;
            lp.setMargins(dp(1), dp(1), dp(1), dp(1));
            img.setLayoutParams(lp);
            img.setOnClickListener(v -> tampilBesar(uri));
            grid.addView(img);
        }
    }

    private void tampilBesar(Uri uri) {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.BLACK);
        root.setPadding(dp(12), dp(48), dp(12), dp(24));

        TextView kembali = new TextView(this);
        kembali.setText("‹ Semua Foto");
        kembali.setTextSize(17);
        kembali.setTextColor(Color.WHITE);
        kembali.setPadding(0, 0, 0, dp(12));
        kembali.setOnClickListener(v -> recreate());
        root.addView(kembali);

        ImageView img = new ImageView(this);
        img.setScaleType(ImageView.ScaleType.FIT_CENTER);
        img.setImageURI(uri);
        root.addView(img, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));
        setContentView(root);
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }
}
