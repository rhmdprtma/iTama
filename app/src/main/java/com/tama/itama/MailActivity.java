package com.tama.itama;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

public class MailActivity extends Activity {

    private final ArrayList<String[]> terkirim = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        muat();
        tampilDaftar();
    }

    private void muat() {
        terkirim.clear();
        try {
            String s = getSharedPreferences("mail", MODE_PRIVATE)
                    .getString("terkirim", "[]");
            JSONArray arr = new JSONArray(s);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                terkirim.add(new String[]{
                        o.getString("ke"), o.getString("subjek"),
                        o.getString("isi")});
            }
        } catch (Exception ignored) {
        }
    }

    private void simpan() {
        try {
            JSONArray arr = new JSONArray();
            for (String[] m : terkirim) {
                JSONObject o = new JSONObject();
                o.put("ke", m[0]);
                o.put("subjek", m[1]);
                o.put("isi", m[2]);
                arr.put(o);
            }
            getSharedPreferences("mail", MODE_PRIVATE).edit()
                    .putString("terkirim", arr.toString()).apply();
        } catch (Exception ignored) {
        }
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }

    private TextView teks(String s, int ukuran, int warna, boolean tebal) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(ukuran);
        t.setTextColor(warna);
        if (tebal) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    private void tambahItem(LinearLayout daftar, String dari, String subjek,
                            String isi, String waktu) {
        LinearLayout item = new LinearLayout(this);
        item.setOrientation(LinearLayout.VERTICAL);
        item.setPadding(dp(4), dp(12), dp(4), dp(12));

        LinearLayout baris = new LinearLayout(this);
        baris.addView(teks(dari, 17, Color.BLACK, true),
                new LinearLayout.LayoutParams(0,
                        LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        baris.addView(teks(waktu + "  ›", 14,
                Color.parseColor("#8E8E93"), false));
        item.addView(baris);

        item.addView(teks(subjek, 15, Color.BLACK, false));
        TextView ringkas = teks(isi.replace("\n", " "), 14,
                Color.parseColor("#8E8E93"), false);
        ringkas.setMaxLines(2);
        item.addView(ringkas);

        item.setOnClickListener(v -> tampilBaca(dari, subjek, isi));
        daftar.addView(item);

        View garis = new View(this);
        garis.setBackgroundColor(Color.parseColor("#E5E5EA"));
        daftar.addView(garis, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(1)));
    }

    private void tampilDaftar() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.WHITE);
        root.setPadding(dp(20), dp(48), dp(20), dp(20));

        root.addView(teks("Kotak Masuk", 34, Color.BLACK, true));
        TextView sub = teks("iCloud", 14, Color.parseColor("#8E8E93"), false);
        sub.setPadding(0, dp(4), 0, dp(12));
        root.addView(sub);

        ScrollView scroll = new ScrollView(this);
        LinearLayout daftar = new LinearLayout(this);
        daftar.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(daftar);
        root.addView(scroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));

        tambahItem(daftar, "Apple", "Selamat datang di iTama",
                "Halo bung, ini Mail punya kita sendiri. "
                        + "Nanti kalo udah nyambung akun beneran, "
                        + "surat masuknya muncul di sini.", "09.41");
        tambahItem(daftar, "iTama", "Aplikasi yang udah jadi",
                "Kalkulator, Catatan, Pengingat, Kalender, Peta, "
                        + "sekarang Mail. Pelan-pelan jadi iPhone beneran bung.",
                "Kemarin");

        for (String[] m : terkirim) {
            tambahItem(daftar, "Ke: " + m[0], m[1], m[2], "Terkirim");
        }

        LinearLayout bawah = new LinearLayout(this);
        bawah.setGravity(Gravity.END);
        TextView tulis = teks("🖊", 26, Color.parseColor("#007AFF"), false);
        tulis.setPadding(dp(16), dp(10), dp(4), dp(10));
        tulis.setOnClickListener(v -> tampilTulis());
        bawah.addView(tulis);
        root.addView(bawah);

        setContentView(root);
    }

    private void tampilBaca(String dari, String subjek, String isi) {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.WHITE);
        root.setPadding(dp(20), dp(48), dp(20), dp(20));

        TextView kembali = teks("‹ Kotak Masuk", 17,
                Color.parseColor("#007AFF"), false);
        kembali.setOnClickListener(v -> tampilDaftar());
        root.addView(kembali);

        TextView s = teks(subjek, 24, Color.BLACK, true);
        s.setPadding(0, dp(20), 0, dp(8));
        root.addView(s);
        root.addView(teks(dari, 15, Color.parseColor("#8E8E93"), false));

        TextView badan = teks(isi, 16, Color.BLACK, false);
        badan.setPadding(0, dp(24), 0, 0);
        badan.setLineSpacing(dp(4), 1f);
        root.addView(badan);

        setContentView(root);
    }

    private void tampilTulis() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.WHITE);
        root.setPadding(dp(20), dp(48), dp(20), dp(20));

        LinearLayout atas = new LinearLayout(this);
        TextView batal = teks("Batal", 17, Color.parseColor("#007AFF"), false);
        batal.setOnClickListener(v -> tampilDaftar());
        atas.addView(batal, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1));

        EditText ke = new EditText(this);
        ke.setHint("Ke:");
        ke.setTextSize(16);
        ke.setTextColor(Color.BLACK);

        EditText subjek = new EditText(this);
        subjek.setHint("Subjek:");
        subjek.setTextSize(16);
        subjek.setTextColor(Color.BLACK);

        EditText isi = new EditText(this);
        isi.setHint("Tulis suratnya di sini");
        isi.setTextSize(16);
        isi.setTextColor(Color.BLACK);
        isi.setGravity(Gravity.TOP);
        isi.setBackgroundColor(Color.TRANSPARENT);

        TextView kirim = teks("Kirim", 17, Color.parseColor("#007AFF"), true);
        kirim.setOnClickListener(v -> {
            String tujuan = ke.getText().toString().trim();
            if (tujuan.isEmpty()) {
                Toast.makeText(this, "Isi dulu mau kirim ke siapa bung",
                        Toast.LENGTH_SHORT).show();
                return;
            }
            Intent email = new Intent(Intent.ACTION_SENDTO,
                    Uri.fromParts("mailto", tujuan, null));
            email.putExtra(Intent.EXTRA_SUBJECT,
                    subjek.getText().toString().trim());
            email.putExtra(Intent.EXTRA_TEXT,
                    isi.getText().toString().trim());
            try {
                startActivity(Intent.createChooser(email, "Kirim dengan aplikasi Email"));
            } catch (Exception e) {
                Toast.makeText(this,
                        "Belum ada aplikasi email yang bisa digunakan",
                        Toast.LENGTH_LONG).show();
            }
        });
        atas.addView(kirim);
        root.addView(atas);

        root.addView(ke);
        root.addView(subjek);
        root.addView(isi, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));

        setContentView(root);
        ke.requestFocus();
    }
}
