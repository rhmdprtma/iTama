package com.tama.itama;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

public class SettingsActivity extends Activity {

    private SharedPreferences prefs;

    private LinearLayout kartu() {
        LinearLayout k = new LinearLayout(this);
        k.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(36f);
        bg.setColor(Color.WHITE);
        k.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = 44;
        k.setLayoutParams(lp);
        return k;
    }

    private void baris(LinearLayout induk, String judul,
                       String keterangan, View.OnClickListener aksi) {
        LinearLayout baris = new LinearLayout(this);
        baris.setOrientation(LinearLayout.HORIZONTAL);
        baris.setGravity(Gravity.CENTER_VERTICAL);
        baris.setPadding(44, 38, 44, 38);
        baris.setClickable(true);
        baris.setOnClickListener(aksi);

        LinearLayout teks = new LinearLayout(this);
        teks.setOrientation(LinearLayout.VERTICAL);
        teks.setLayoutParams(new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        TextView tJudul = new TextView(this);
        tJudul.setText(judul);
        tJudul.setTextSize(17f);
        tJudul.setTextColor(Color.BLACK);
        teks.addView(tJudul);

        TextView tKet = new TextView(this);
        tKet.setText(keterangan);
        tKet.setTextSize(13f);
        tKet.setTextColor(Color.parseColor("#8E8E93"));
        tKet.setPadding(0, 6, 0, 0);
        teks.addView(tKet);

        baris.addView(teks);

        TextView panah = new TextView(this);
        panah.setText("›");
        panah.setTextSize(26f);
        panah.setTextColor(Color.parseColor("#C7C7CC"));
        baris.addView(panah);

        induk.addView(baris);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("itama", MODE_PRIVATE);

        LinearLayout kolom = new LinearLayout(this);
        kolom.setOrientation(LinearLayout.VERTICAL);
        kolom.setPadding(56, 120, 56, 100);
        kolom.setBackgroundColor(Color.parseColor("#F2F2F7"));

        TextView judul = new TextView(this);
        judul.setText("Pengaturan");
        judul.setTextSize(34f);
        judul.setTypeface(Typeface.DEFAULT_BOLD);
        judul.setTextColor(Color.BLACK);
        judul.setPadding(8, 0, 0, 48);
        kolom.addView(judul);

        LinearLayout kartuTampilan = kartu();

        baris(kartuTampilan, "Ganti Wallpaper",
                "Pilih gambar dari galeri", v -> {
                    Intent pilih = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                    pilih.setType("image/*");
                    pilih.addCategory(Intent.CATEGORY_OPENABLE);
                    pilih.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    pilih.addFlags(
                            Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
                    startActivityForResult(pilih, 77);
                });

        LinearLayout barisNama = new LinearLayout(this);
        barisNama.setOrientation(LinearLayout.HORIZONTAL);
        barisNama.setGravity(Gravity.CENTER_VERTICAL);
        barisNama.setPadding(44, 38, 44, 38);

        TextView tNama = new TextView(this);
        tNama.setText("Tampilkan Nama Aplikasi");
        tNama.setTextSize(17f);
        tNama.setTextColor(Color.BLACK);
        tNama.setLayoutParams(new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        barisNama.addView(tNama);

        Switch saklar = new Switch(this);
        saklar.setChecked(prefs.getBoolean("tampil_nama", true));
        saklar.setOnCheckedChangeListener((button, nyala) -> {
            prefs.edit().putBoolean("tampil_nama", nyala).apply();
            Toast.makeText(this,
                    "Balik ke layar utama buat lihat hasilnya",
                    Toast.LENGTH_SHORT).show();
        });
        barisNama.addView(saklar);
        kartuTampilan.addView(barisNama);
        kolom.addView(kartuTampilan);

        LinearLayout kartuTentang = kartu();
        baris(kartuTentang, "Tentang iTama", "Versi 1.0", v ->
                startActivity(new Intent(this, AboutActivity.class)));
        kolom.addView(kartuTentang);

        TextView kaki = new TextView(this);
        kaki.setText("iTama by Tama-ID");
        kaki.setTextSize(13f);
        kaki.setGravity(Gravity.CENTER);
        kaki.setTextColor(Color.parseColor("#8E8E93"));
        kolom.addView(kaki);

        ScrollView gulir = new ScrollView(this);
        gulir.setBackgroundColor(Color.parseColor("#F2F2F7"));
        gulir.addView(kolom);
        setContentView(gulir);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode,
                                    Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 77 && resultCode == RESULT_OK && data != null) {
            Uri uri = data.getData();
            if (uri == null) return;
            try {
                getContentResolver().takePersistableUriPermission(uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION);
            } catch (Exception e) {
            }
            prefs.edit().putString("wallpaper_uri", uri.toString()).apply();
            Toast.makeText(this, "Wallpaper diganti",
                    Toast.LENGTH_SHORT).show();
        }
    }
}
