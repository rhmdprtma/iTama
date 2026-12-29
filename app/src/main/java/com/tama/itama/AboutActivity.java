package com.tama.itama;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class AboutActivity extends Activity {

    private TextView teks(String isi, float ukuran, String warna,
                          boolean tebal, int atas) {
        TextView t = new TextView(this);
        t.setText(isi);
        t.setTextSize(ukuran);
        t.setTextColor(Color.parseColor(warna));
        t.setGravity(Gravity.CENTER);
        if (tebal) t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setPadding(0, atas, 0, 0);
        t.setLineSpacing(0f, 1.25f);
        return t;
    }

    private String versiSaya() {
        try {
            return getPackageManager()
                    .getPackageInfo(getPackageName(), 0).versionName;
        } catch (Exception e) {
            return "";
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        GradientDrawable latar = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{
                        Color.parseColor("#1B2A6B"),
                        Color.parseColor("#5B2A86"),
                        Color.parseColor("#0E5F6B")
                });

        LinearLayout kolom = new LinearLayout(this);
        kolom.setOrientation(LinearLayout.VERTICAL);
        kolom.setGravity(Gravity.CENTER_HORIZONTAL);
        kolom.setPadding(72, 160, 72, 120);
        kolom.setBackground(latar);

        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.ic_launcher);
        logo.setLayoutParams(new LinearLayout.LayoutParams(330, 330));
        logo.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(),
                        view.getHeight(), 78f);
            }
        });
        logo.setClipToOutline(true);
        logo.setElevation(24f);
        kolom.addView(logo);

        kolom.addView(teks("iTama", 40f, "#FFFFFF", true, 56));
        kolom.addView(teks("Versi " + versiSaya(), 16f, "#C9D4FF", false, 10));

        kolom.addView(teks(
                "Launcher Android dengan tampilan iPhone dan efek liquid glass. "
                        + "Ikon kaca bening, dock melayang, dan gerakan yang halus, "
                        + "semuanya jalan di HP Android lu.",
                16f, "#E8ECFF", false, 56));

        kolom.addView(teks(
                "Tampilannya iPhone, fungsinya tetap Android.",
                16f, "#FFFFFF", true, 36));

        kolom.addView(teks("Pengembang", 13f, "#9FB0E8", false, 90));
        kolom.addView(teks("Rahmad Pratama", 22f, "#FFFFFF", true, 8));
        kolom.addView(teks("by Tama-ID", 14f, "#C9D4FF", false, 8));
        kolom.addView(teks("github.com/rhmdprtma/iTama", 13f, "#9FB0E8", false, 14));
        kolom.addView(teks("Android 10 ke atas · Java 17", 13f, "#9FB0E8", false, 8));
        kolom.addView(teks("Bukan produk Apple dan tidak berafiliasi dengan Apple Inc.", 12f, "#7E90CC", false, 28));

        TextView kembali = new TextView(this);
        kembali.setText("Kembali");
        kembali.setTextSize(17f);
        kembali.setTextColor(Color.WHITE);
        kembali.setTypeface(Typeface.DEFAULT_BOLD);
        kembali.setGravity(Gravity.CENTER);
        kembali.setPadding(90, 34, 90, 34);
        GradientDrawable tombol = new GradientDrawable();
        tombol.setCornerRadius(60f);
        tombol.setColor(Color.parseColor("#33FFFFFF"));
        tombol.setStroke(2, Color.parseColor("#66FFFFFF"));
        kembali.setBackground(tombol);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = 100;
        kembali.setLayoutParams(lp);
        kembali.setOnClickListener(v -> finish());
        kolom.addView(kembali);

        ScrollView gulir = new ScrollView(this);
        gulir.setBackground(latar);
        gulir.addView(kolom);
        setContentView(gulir);
    }
}
