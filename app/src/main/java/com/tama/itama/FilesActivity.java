package com.tama.itama;

import android.Manifest;
import android.app.Activity;
import android.content.ContentUris;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class FilesActivity extends Activity {

    private LinearLayout daftarView;
    private TextView status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.WHITE);
        root.setPadding(dp(20), dp(48), dp(20), dp(20));

        TextView judul = new TextView(this);
        judul.setText("File");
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
        root.addView(scroll);
        setContentView(root);

        if (Build.VERSION.SDK_INT >= 33) {
            muatFile();
        } else if (checkSelfPermission(
                Manifest.permission.READ_EXTERNAL_STORAGE)
                == PackageManager.PERMISSION_GRANTED) {
            muatFile();
        } else {
            status.setText("Izinkan akses file ya bung");
            requestPermissions(new String[]{
                    Manifest.permission.READ_EXTERNAL_STORAGE}, 1);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
            String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            muatFile();
        } else {
            status.setText("Akses file ditolak bung");
        }
    }

    private String ikonUntuk(String nama, String mime) {
        String n = nama == null ? "" : nama.toLowerCase();
        if (n.endsWith(".pdf")) return "📕";
        if (n.endsWith(".apk")) return "📦";
        if (n.endsWith(".zip") || n.endsWith(".rar")) return "🗜";
        if (n.endsWith(".doc") || n.endsWith(".docx")) return "📘";
        if (n.endsWith(".xls") || n.endsWith(".xlsx")) return "📗";
        if (n.endsWith(".ppt") || n.endsWith(".pptx")) return "📙";
        if (mime != null && mime.startsWith("image")) return "🖼";
        if (mime != null && mime.startsWith("video")) return "🎬";
        if (mime != null && mime.startsWith("audio")) return "🎵";
        return "📄";
    }

    private String ukuranCantik(long byteUkuran) {
        if (byteUkuran < 1024) return byteUkuran + " B";
        if (byteUkuran < 1024 * 1024) return (byteUkuran / 1024) + " KB";
        return String.format(java.util.Locale.getDefault(),
                "%.1f MB", byteUkuran / 1048576.0);
    }

    private void muatFile() {
        daftarView.removeAllViews();
        int jumlah = 0;
        Uri koleksi = MediaStore.Files.getContentUri("external");
        String[] kolom = {MediaStore.Files.FileColumns._ID,
                MediaStore.Files.FileColumns.DISPLAY_NAME,
                MediaStore.Files.FileColumns.SIZE,
                MediaStore.Files.FileColumns.MIME_TYPE};
        Cursor c = null;
        try {
            c = getContentResolver().query(koleksi, kolom,
                    MediaStore.Files.FileColumns.MIME_TYPE + " IS NOT NULL",
                    null, MediaStore.Files.FileColumns.DATE_MODIFIED + " DESC");
            if (c != null) {
                while (c.moveToNext() && jumlah < 100) {
                    long id = c.getLong(0);
                    String nama = c.getString(1);
                    long ukuran = c.getLong(2);
                    String mime = c.getString(3);
                    if (nama == null || nama.isEmpty()) continue;
                    Uri uri = ContentUris.withAppendedId(koleksi, id);
                    tambahBaris(nama, ukuran, mime, uri);
                    jumlah++;
                }
            }
        } catch (Exception e) {
            status.setText("File gagal dimuat bung");
        } finally {
            if (c != null) c.close();
        }
        if (jumlah > 0) status.setText(jumlah + " file terbaru");
        if (jumlah == 0) status.setText("Nggak ada file kebaca bung");
    }

    private void tambahBaris(String nama, long ukuran, String mime, Uri uri) {
        LinearLayout baris = new LinearLayout(this);
        baris.setPadding(dp(4), dp(10), dp(4), dp(10));
        baris.setGravity(android.view.Gravity.CENTER_VERTICAL);

        TextView ikon = new TextView(this);
        ikon.setText(ikonUntuk(nama, mime));
        ikon.setTextSize(30);
        ikon.setPadding(0, 0, dp(14), 0);
        baris.addView(ikon);

        LinearLayout teks = new LinearLayout(this);
        teks.setOrientation(LinearLayout.VERTICAL);
        TextView namaView = new TextView(this);
        namaView.setText(nama);
        namaView.setTextSize(15);
        namaView.setTextColor(Color.BLACK);
        namaView.setMaxLines(1);
        teks.addView(namaView);
        TextView ukuranView = new TextView(this);
        ukuranView.setText(ukuranCantik(ukuran));
        ukuranView.setTextSize(13);
        ukuranView.setTextColor(Color.parseColor("#8E8E93"));
        teks.addView(ukuranView);
        baris.addView(teks, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1));

        baris.setOnClickListener(v -> {
            try {
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setDataAndType(uri,
                        mime == null ? "*/*" : mime);
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                startActivity(intent);
            } catch (Exception e) {
                Toast.makeText(this, "Nggak ada aplikasi buat buka ini bung",
                        Toast.LENGTH_SHORT).show();
            }
        });
        daftarView.addView(baris);
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }
}
