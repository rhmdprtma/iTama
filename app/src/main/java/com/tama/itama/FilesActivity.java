package com.tama.itama;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

/**
 * File picker berbasis Storage Access Framework.
 * Tidak meminta akses penyimpanan luas; pengguna memilih file/folder yang boleh diakses.
 */
public class FilesActivity extends Activity {

    private static final int REQUEST_FILE = 41;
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
        status.setText("Pilih dokumen dari penyimpanan perangkat");
        status.setTextSize(15);
        status.setTextColor(Color.parseColor("#8E8E93"));
        status.setPadding(0, dp(4), 0, dp(12));
        root.addView(status);

        TextView pilih = new TextView(this);
        pilih.setText("＋  Telusuri File");
        pilih.setTextSize(16);
        pilih.setTextColor(Color.WHITE);
        pilih.setGravity(Gravity.CENTER);
        pilih.setPadding(dp(16), dp(14), dp(16), dp(14));
        pilih.setBackgroundColor(Color.parseColor("#007AFF"));
        pilih.setOnClickListener(v -> bukaPemilihFile());
        root.addView(pilih);

        ScrollView scroll = new ScrollView(this);
        daftarView = new LinearLayout(this);
        daftarView.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(daftarView);
        root.addView(scroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));

        setContentView(root);
    }

    private void bukaPemilihFile() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            startActivityForResult(intent, REQUEST_FILE);
        } catch (Exception e) {
            Toast.makeText(this, "Pemilih file tidak tersedia di perangkat ini",
                    Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQUEST_FILE) return;
        if (resultCode != RESULT_OK || data == null || data.getData() == null) {
            status.setText("Tidak ada file yang dipilih");
            return;
        }

        Uri uri = data.getData();
        int flags = data.getFlags() & Intent.FLAG_GRANT_READ_URI_PERMISSION;
        try {
            getContentResolver().takePersistableUriPermission(uri, flags);
        } catch (Exception ignored) {
            // Beberapa penyedia dokumen tidak memberikan izin persistable.
        }
        tampilkanFile(uri);
    }

    private void tampilkanFile(Uri uri) {
        String nama = "Dokumen terpilih";
        String ukuran = "Ukuran tidak tersedia";
        Cursor c = null;
        try {
            c = getContentResolver().query(uri,
                    new String[]{OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE},
                    null, null, null);
            if (c != null && c.moveToFirst()) {
                int namaIndex = c.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                int ukuranIndex = c.getColumnIndex(OpenableColumns.SIZE);
                if (namaIndex >= 0 && c.getString(namaIndex) != null) {
                    nama = c.getString(namaIndex);
                }
                if (ukuranIndex >= 0 && !c.isNull(ukuranIndex)) {
                    ukuran = ukuranCantik(c.getLong(ukuranIndex));
                }
            }
        } catch (Exception ignored) {
        } finally {
            if (c != null) c.close();
        }

        daftarView.removeAllViews();
        LinearLayout baris = new LinearLayout(this);
        baris.setOrientation(LinearLayout.VERTICAL);
        baris.setPadding(dp(4), dp(18), dp(4), dp(18));

        TextView namaView = new TextView(this);
        namaView.setText("📄  " + nama);
        namaView.setTextSize(16);
        namaView.setTextColor(Color.BLACK);
        namaView.setTypeface(Typeface.DEFAULT_BOLD);
        baris.addView(namaView);

        TextView ukuranView = new TextView(this);
        ukuranView.setText(ukuran + "  •  Ketuk untuk membuka");
        ukuranView.setTextSize(13);
        ukuranView.setTextColor(Color.parseColor("#8E8E93"));
        baris.addView(ukuranView);

        baris.setOnClickListener(v -> bukaDokumen(uri));
        daftarView.addView(baris);
        status.setText("1 file dipilih");
    }

    private void bukaDokumen(Uri uri) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            String mime = getContentResolver().getType(uri);
            intent.setDataAndType(uri, mime == null ? "*/*" : mime);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "Tidak ada aplikasi yang dapat membuka file ini",
                    Toast.LENGTH_LONG).show();
        }
    }

    private String ukuranCantik(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024L * 1024L) return (bytes / 1024) + " KB";
        return String.format(java.util.Locale.getDefault(), "%.1f MB",
                bytes / 1048576.0);
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }
}
