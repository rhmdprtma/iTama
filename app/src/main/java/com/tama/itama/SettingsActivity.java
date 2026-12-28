package com.tama.itama;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.InputStream;

public class SettingsActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout isi = new LinearLayout(this);
        isi.setOrientation(LinearLayout.VERTICAL);
        isi.setPadding(dp(20), dp(56), dp(20), dp(40));
        isi.setBackgroundColor(Color.parseColor("#F2F2F7"));

        TextView judul = new TextView(this);
        judul.setText("Pengaturan");
        judul.setTextColor(Color.BLACK);
        judul.setTextSize(34);
        judul.setPadding(0, 0, 0, dp(20));
        isi.addView(judul);

        // Kartu profil aplikasi
        LinearLayout profil = kartu();
        TextView namaApp = new TextView(this);
        namaApp.setText("iTama");
        namaApp.setTextColor(Color.BLACK);
        namaApp.setTextSize(24);
        profil.addView(namaApp);

        TextView pembuat = new TextView(this);
        pembuat.setText("Dibikin oleh Tama-ID");
        pembuat.setTextColor(Color.GRAY);
        pembuat.setTextSize(15);
        profil.addView(pembuat);

        TextView versi = new TextView(this);
        versi.setText("Versi 1.0");
        versi.setTextColor(Color.GRAY);
        versi.setTextSize(13);
        versi.setPadding(0, dp(4), 0, 0);
        profil.addView(versi);
        isi.addView(profil);

        // About
        isi.addView(judulBagian("TENTANG"));
        LinearLayout about = kartu();
        TextView isiAbout = new TextView(this);
        isiAbout.setText(
                "iTama adalah launcher Android dengan tampilan iPhone " +
                "dan efek liquid glass.\n\n" +
                "Tampilannya iPhone, fungsinya tetap Android. " +
                "Aplikasi yang dibuka tetap aplikasi Android aslinya.\n\n" +
                "Dibikin sendiri oleh Tama-ID, modal HP doang.");
        isiAbout.setTextColor(Color.DKGRAY);
        isiAbout.setTextSize(15);
        isiAbout.setLineSpacing(0, 1.35f);
        about.addView(isiAbout);
        isi.addView(about);

        // Dukung Tama-ID
        isi.addView(judulBagian("DUKUNG TAMA-ID"));
        LinearLayout dukung = kartu();
        TextView isiDukung = new TextView(this);
        isiDukung.setText(
                "iTama dibikin sendiri sama Tama-ID, gratis buat semua orang.\n\n" +
                "Kalo aplikasi ini ngebantu lu dan lu lagi ada rezeki lebih, " +
                "lu boleh dukung gua lewat QRIS di bawah ini. " +
                "Berapa pun, gua terima dengan senang hati.\n\n" +
                "Nggak dukung juga nggak apa-apa, pake aja aplikasinya, " +
                "itu udah bikin gua semangat.\n\n" +
                "Makasih bung.");
        isiDukung.setTextColor(Color.DKGRAY);
        isiDukung.setTextSize(15);
        isiDukung.setLineSpacing(0, 1.35f);
        dukung.addView(isiDukung);

        ImageView qris = new ImageView(this);
        qris.setAdjustViewBounds(true);
        qris.setPadding(0, dp(18), 0, dp(6));
        try {
            InputStream in = getAssets().open("qris.png");
            Bitmap gambar = BitmapFactory.decodeStream(in);
            in.close();
            qris.setImageBitmap(gambar);
        } catch (Exception e) {
            TextView gagal = new TextView(this);
            gagal.setText("Gambar QRIS nggak ketemu bung.");
            gagal.setTextColor(Color.RED);
            dukung.addView(gagal);
        }
        dukung.addView(qris, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView petunjuk = new TextView(this);
        petunjuk.setText("Scan pake aplikasi bank atau e-wallet lu");
        petunjuk.setTextColor(Color.GRAY);
        petunjuk.setTextSize(13);
        petunjuk.setGravity(Gravity.CENTER);
        dukung.addView(petunjuk);

        isi.addView(dukung);

        TextView kaki = new TextView(this);
        kaki.setText("© 2026 Tama-ID");
        kaki.setTextColor(Color.GRAY);
        kaki.setTextSize(12);
        kaki.setGravity(Gravity.CENTER);
        kaki.setPadding(0, dp(28), 0, 0);
        isi.addView(kaki);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(isi);
        setContentView(scroll);
    }

    private LinearLayout kartu() {
        LinearLayout k = new LinearLayout(this);
        k.setOrientation(LinearLayout.VERTICAL);
        k.setPadding(dp(18), dp(16), dp(18), dp(16));
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.RECTANGLE);
        d.setCornerRadius(dp(16));
        d.setColor(Color.WHITE);
        k.setBackground(d);
        return k;
    }

    private TextView judulBagian(String teks) {
        TextView t = new TextView(this);
        t.setText(teks);
        t.setTextColor(Color.GRAY);
        t.setTextSize(13);
        t.setPadding(dp(18), dp(26), 0, dp(8));
        return t;
    }

    private int dp(int nilai) {
        return Math.round(nilai * getResources().getDisplayMetrics().density);
    }
}
