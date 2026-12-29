package com.tama.itama;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Telephony;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class MessagesActivity extends Activity {

    private LinearLayout daftarView;
    private TextView status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.WHITE);
        root.setPadding(dp(20), dp(48), dp(20), dp(20));

        LinearLayout atas = new LinearLayout(this);
        atas.setGravity(Gravity.CENTER_VERTICAL);
        TextView judul = new TextView(this);
        judul.setText("Pesan");
        judul.setTextSize(34);
        judul.setTextColor(Color.BLACK);
        judul.setTypeface(Typeface.DEFAULT_BOLD);
        atas.addView(judul, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        TextView tulis = new TextView(this);
        tulis.setText("✎");
        tulis.setTextSize(26);
        tulis.setTextColor(Color.parseColor("#007AFF"));
        tulis.setOnClickListener(v -> startActivity(
                new Intent(Intent.ACTION_VIEW, Uri.parse("sms:"))));
        atas.addView(tulis);
        root.addView(atas);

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

        if (checkSelfPermission(Manifest.permission.READ_SMS)
                == PackageManager.PERMISSION_GRANTED) {
            muatPesan();
        } else {
            status.setText("Izinkan akses SMS ya bung");
            requestPermissions(
                    new String[]{Manifest.permission.READ_SMS}, 1);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
            String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            muatPesan();
        } else {
            status.setText("Akses SMS ditolak bung");
        }
    }

    private void muatPesan() {
        daftarView.removeAllViews();
        int jumlah = 0;
        Cursor c = null;
        try {
            c = getContentResolver().query(
                    Telephony.Sms.Inbox.CONTENT_URI,
                    new String[]{Telephony.Sms.ADDRESS, Telephony.Sms.BODY},
                    null, null, Telephony.Sms.DATE + " DESC");
            if (c != null) {
                while (c.moveToNext() && jumlah < 50) {
                    String pengirim = c.getString(0);
                    String isi = c.getString(1);
                    if (pengirim == null) pengirim = "Tidak dikenal";
                    if (isi == null) isi = "";
                    tambahBaris(pengirim, isi);
                    jumlah++;
                }
            }
        } catch (Exception e) {
            status.setText("SMS gagal dimuat bung");
        } finally {
            if (c != null) c.close();
        }
        if (jumlah > 0) status.setText(jumlah + " pesan terbaru");
        if (jumlah == 0) status.setText("Nggak ada SMS bung");
    }

    private void tambahBaris(String pengirim, String isi) {
        LinearLayout baris = new LinearLayout(this);
        baris.setOrientation(LinearLayout.VERTICAL);
        baris.setPadding(dp(4), dp(10), dp(4), dp(10));

        TextView nama = new TextView(this);
        nama.setText(pengirim);
        nama.setTextSize(16);
        nama.setTextColor(Color.BLACK);
        nama.setTypeface(Typeface.DEFAULT_BOLD);
        baris.addView(nama);

        TextView cuplikan = new TextView(this);
        cuplikan.setText(isi);
        cuplikan.setTextSize(14);
        cuplikan.setTextColor(Color.parseColor("#8E8E93"));
        cuplikan.setMaxLines(2);
        baris.addView(cuplikan);

        baris.setOnClickListener(v -> tampilChat(pengirim, isi));
        daftarView.addView(baris);
    }

    private void tampilChat(String pengirim, String isi) {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.WHITE);
        root.setPadding(dp(20), dp(48), dp(20), dp(24));

        TextView kembali = new TextView(this);
        kembali.setText("‹ Pesan");
        kembali.setTextSize(17);
        kembali.setTextColor(Color.parseColor("#007AFF"));
        kembali.setOnClickListener(v -> recreate());
        root.addView(kembali);

        TextView nama = new TextView(this);
        nama.setText(pengirim);
        nama.setTextSize(20);
        nama.setTextColor(Color.BLACK);
        nama.setTypeface(Typeface.DEFAULT_BOLD);
        nama.setGravity(Gravity.CENTER);
        nama.setPadding(0, dp(8), 0, dp(24));
        root.addView(nama);

        LinearLayout area = new LinearLayout(this);
        area.setOrientation(LinearLayout.VERTICAL);
        root.addView(area, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));

        TextView gelembung = new TextView(this);
        gelembung.setText(isi);
        gelembung.setTextSize(16);
        gelembung.setTextColor(Color.BLACK);
        gelembung.setPadding(dp(14), dp(10), dp(14), dp(10));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#E9E9EB"));
        bg.setCornerRadius(dp(18));
        gelembung.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.gravity = Gravity.START;
        lp.setMargins(0, 0, dp(60), 0);
        area.addView(gelembung, lp);

        TextView balas = new TextView(this);
        balas.setText("Balas lewat SMS  ›");
        balas.setTextSize(16);
        balas.setTextColor(Color.parseColor("#007AFF"));
        balas.setGravity(Gravity.CENTER);
        balas.setPadding(dp(14), dp(12), dp(14), dp(12));
        balas.setOnClickListener(v -> startActivity(new Intent(
                Intent.ACTION_VIEW, Uri.parse("sms:" + pengirim))));
        root.addView(balas);

        setContentView(root);
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }
}
