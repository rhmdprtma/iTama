package com.tama.itama;

import android.app.Activity;
import android.content.ContentValues;
import android.content.Intent;
import android.content.ClipData;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class CameraActivity extends Activity {

    private ImageView pratinjau;
    private TextView keterangan;
    private Uri uriFoto;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.BLACK);
        root.setPadding(dp(20), dp(48), dp(20), dp(32));

        TextView mode = new TextView(this);
        mode.setText("FOTO  •  KAMERA PERANGKAT");
        mode.setTextSize(13);
        mode.setTextColor(Color.parseColor("#FFD60A"));
        mode.setGravity(Gravity.CENTER);
        root.addView(mode);

        pratinjau = new ImageView(this);
        pratinjau.setScaleType(ImageView.ScaleType.CENTER_CROP);
        pratinjau.setBackgroundColor(Color.parseColor("#1C1C1E"));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1);
        lp.setMargins(0, dp(16), 0, dp(16));
        root.addView(pratinjau, lp);

        keterangan = new TextView(this);
        keterangan.setText("Ketuk tombol putih buat motret bung");
        keterangan.setTextSize(15);
        keterangan.setTextColor(Color.parseColor("#AEAEB2"));
        keterangan.setGravity(Gravity.CENTER);
        root.addView(keterangan);

        LinearLayout bawah = new LinearLayout(this);
        bawah.setGravity(Gravity.CENTER);
        bawah.setPadding(0, dp(20), 0, 0);

        TextView galeri = new TextView(this);
        galeri.setText("🖼");
        galeri.setTextSize(28);
        galeri.setGravity(Gravity.CENTER);
        galeri.setOnClickListener(v -> startActivity(
                new Intent(this, PhotosActivity.class)));
        bawah.addView(galeri, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1));

        TextView jepret = new TextView(this);
        jepret.setText("○");
        jepret.setTextSize(64);
        jepret.setTextColor(Color.WHITE);
        jepret.setGravity(Gravity.CENTER);
        GradientDrawable lingkaran = new GradientDrawable();
        lingkaran.setShape(GradientDrawable.OVAL);
        lingkaran.setColor(Color.WHITE);
        lingkaran.setStroke(dp(5), Color.parseColor("#48484A"));
        jepret.setBackground(lingkaran);
        jepret.setOnClickListener(v -> motret());
        bawah.addView(jepret, new LinearLayout.LayoutParams(dp(76), dp(76)));

        TextView putar = new TextView(this);
        putar.setText("🔄");
        putar.setTextSize(26);
        putar.setGravity(Gravity.CENTER);
        putar.setOnClickListener(v -> Toast.makeText(this,
                "Ganti kamera di dalam kamera HP-nya ya bung",
                Toast.LENGTH_SHORT).show());
        bawah.addView(putar, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1));

        root.addView(bawah);
        setContentView(root);
    }

    private void motret() {
        ContentValues nilai = new ContentValues();
        nilai.put(MediaStore.Images.Media.DISPLAY_NAME,
                "iTama_" + System.currentTimeMillis() + ".jpg");
        nilai.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
        if (android.os.Build.VERSION.SDK_INT >= 29) {
            nilai.put(MediaStore.Images.Media.IS_PENDING, 1);
        }
        uriFoto = getContentResolver().insert(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI, nilai);
        if (uriFoto == null) {
            Toast.makeText(this, "Penyimpanan foto tidak tersedia",
                    Toast.LENGTH_LONG).show();
            return;
        }

        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        intent.putExtra(MediaStore.EXTRA_OUTPUT, uriFoto);
        intent.setClipData(ClipData.newRawUri("Foto iTama", uriFoto));
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION
                | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
        try {
            if (intent.resolveActivity(getPackageManager()) == null) {
                getContentResolver().delete(uriFoto, null, null);
                uriFoto = null;
                Toast.makeText(this, "Aplikasi kamera tidak ditemukan",
                        Toast.LENGTH_LONG).show();
                return;
            }
            startActivityForResult(intent, 1);
        } catch (Exception e) {
            getContentResolver().delete(uriFoto, null, null);
            uriFoto = null;
            Toast.makeText(this, "Kamera nggak kebuka bung",
                    Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode,
            Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1 && resultCode == RESULT_OK && uriFoto != null) {
            if (android.os.Build.VERSION.SDK_INT >= 29) {
                ContentValues selesai = new ContentValues();
                selesai.put(MediaStore.Images.Media.IS_PENDING, 0);
                getContentResolver().update(uriFoto, selesai, null, null);
            }
            pratinjau.setImageURI(null);
            pratinjau.setImageURI(uriFoto);
            keterangan.setText("Kesimpen bung, cek di Foto ya");
        } else if (requestCode == 1) {
            keterangan.setText("Batal motret");
            if (uriFoto != null) {
                getContentResolver().delete(uriFoto, null, null);
                uriFoto = null;
            }
        }
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }
}
