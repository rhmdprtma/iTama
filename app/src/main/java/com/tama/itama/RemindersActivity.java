package com.tama.itama;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Paint;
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

public class RemindersActivity extends Activity {

    private final ArrayList<String> judulList = new ArrayList<>();
    private final ArrayList<Boolean> selesaiList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        muat();
        tampil();
    }

    private void muat() {
        judulList.clear();
        selesaiList.clear();
        try {
            String s = getSharedPreferences("pengingat", MODE_PRIVATE)
                    .getString("data", "[]");
            JSONArray arr = new JSONArray(s);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                judulList.add(o.getString("judul"));
                selesaiList.add(o.getBoolean("selesai"));
            }
        } catch (Exception ignored) {
        }
    }

    private void simpan() {
        try {
            JSONArray arr = new JSONArray();
            for (int i = 0; i < judulList.size(); i++) {
                JSONObject o = new JSONObject();
                o.put("judul", judulList.get(i));
                o.put("selesai", selesaiList.get(i));
                arr.put(o);
            }
            getSharedPreferences("pengingat", MODE_PRIVATE).edit()
                    .putString("data", arr.toString()).apply();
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

    private void tampil() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.WHITE);
        root.setPadding(dp(20), dp(48), dp(20), dp(20));

        root.addView(teks("Pengingat", 34, Color.BLACK, true));

        int sisa = 0;
        for (boolean b : selesaiList) if (!b) sisa++;
        TextView jumlah = teks(sisa + " belum selesai", 14,
                Color.parseColor("#8E8E93"), false);
        jumlah.setPadding(0, dp(4), 0, dp(16));
        root.addView(jumlah);

        ScrollView scroll = new ScrollView(this);
        LinearLayout daftar = new LinearLayout(this);
        daftar.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(daftar);
        root.addView(scroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));

        if (judulList.isEmpty()) {
            TextView kosong = teks("Belum ada pengingat.\nTap Pengingat Baru di bawah.",
                    16, Color.parseColor("#8E8E93"), false);
            kosong.setGravity(Gravity.CENTER);
            kosong.setPadding(0, dp(80), 0, 0);
            daftar.addView(kosong);
        }

        for (int i = 0; i < judulList.size(); i++) {
            final int idx = i;
            boolean selesai = selesaiList.get(i);

            LinearLayout item = new LinearLayout(this);
            item.setOrientation(LinearLayout.HORIZONTAL);
            item.setGravity(Gravity.CENTER_VERTICAL);
            item.setPadding(dp(4), dp(12), dp(4), dp(12));

            TextView lingkaran = teks(selesai ? "●" : "○", 26,
                    Color.parseColor("#FF9500"), false);
            lingkaran.setPadding(0, 0, dp(14), 0);
            lingkaran.setOnClickListener(v -> {
                selesaiList.set(idx, !selesaiList.get(idx));
                simpan();
                tampil();
            });
            item.addView(lingkaran);

            TextView judul = teks(judulList.get(i), 17,
                    selesai ? Color.parseColor("#8E8E93") : Color.BLACK, false);
            if (selesai) {
                judul.setPaintFlags(judul.getPaintFlags()
                        | Paint.STRIKE_THRU_TEXT_FLAG);
            }
            item.addView(judul);

            item.setOnLongClickListener(v -> {
                judulList.remove(idx);
                selesaiList.remove(idx);
                simpan();
                Toast.makeText(this, "Pengingat dihapus",
                        Toast.LENGTH_SHORT).show();
                tampil();
                return true;
            });
            daftar.addView(item);

            View garis = new View(this);
            garis.setBackgroundColor(Color.parseColor("#E5E5EA"));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, dp(1));
            lp.leftMargin = dp(40);
            daftar.addView(garis, lp);
        }

        TextView baru = teks("⊕  Pengingat Baru", 17,
                Color.parseColor("#FF9500"), true);
        baru.setPadding(dp(4), dp(14), dp(4), dp(10));
        baru.setOnClickListener(v -> tampilTambah());
        root.addView(baru);

        setContentView(root);
    }

    private void tampilTambah() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.WHITE);
        root.setPadding(dp(20), dp(48), dp(20), dp(20));

        LinearLayout atas = new LinearLayout(this);
        TextView batal = teks("Batal", 17, Color.parseColor("#FF9500"), false);
        batal.setOnClickListener(v -> tampil());
        atas.addView(batal, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        root.addView(atas);

        TextView judul = teks("Pengingat Baru", 28, Color.BLACK, true);
        judul.setPadding(0, dp(20), 0, dp(20));
        root.addView(judul);

        EditText input = new EditText(this);
        input.setHint("Judul pengingat");
        input.setTextSize(17);
        input.setTextColor(Color.BLACK);
        root.addView(input);

        TextView tambah = teks("Tambah", 17,
                Color.parseColor("#FF9500"), true);
        tambah.setGravity(Gravity.END);
        tambah.setPadding(dp(16), dp(20), dp(4), dp(12));
        tambah.setOnClickListener(v -> {
            String s = input.getText().toString().trim();
            if (!s.isEmpty()) {
                judulList.add(s);
                selesaiList.add(false);
                simpan();
            }
            tampil();
        });
        root.addView(tambah);

        setContentView(root);
        input.requestFocus();
    }
}
