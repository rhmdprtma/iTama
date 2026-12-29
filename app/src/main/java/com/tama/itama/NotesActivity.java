package com.tama.itama;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class NotesActivity extends Activity {

    private final ArrayList<String> isiList = new ArrayList<>();
    private final ArrayList<Long> waktuList = new ArrayList<>();
    private int editIndex = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        muat();
        tampilDaftar();
    }

    private void muat() {
        isiList.clear();
        waktuList.clear();
        try {
            String s = getSharedPreferences("catatan", MODE_PRIVATE)
                    .getString("data", "[]");
            JSONArray arr = new JSONArray(s);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                isiList.add(o.getString("isi"));
                waktuList.add(o.getLong("waktu"));
            }
        } catch (Exception ignored) {
        }
    }

    private void simpan() {
        try {
            JSONArray arr = new JSONArray();
            for (int i = 0; i < isiList.size(); i++) {
                JSONObject o = new JSONObject();
                o.put("isi", isiList.get(i));
                o.put("waktu", waktuList.get(i));
                arr.put(o);
            }
            getSharedPreferences("catatan", MODE_PRIVATE).edit()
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

    private void tampilDaftar() {
        editIndex = -1;
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.WHITE);
        root.setPadding(dp(20), dp(48), dp(20), dp(20));

        TextView judul = teks("Catatan", 34, Color.BLACK, true);
        root.addView(judul);

        TextView jumlah = teks(isiList.size() + " Catatan", 14,
                Color.parseColor("#8E8E93"), false);
        jumlah.setPadding(0, dp(4), 0, dp(16));
        root.addView(jumlah);

        ScrollView scroll = new ScrollView(this);
        LinearLayout daftar = new LinearLayout(this);
        daftar.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(daftar);
        root.addView(scroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));

        if (isiList.isEmpty()) {
            TextView kosong = teks("Belum ada catatan.\nTap ikon pensil di bawah buat bikin baru.",
                    16, Color.parseColor("#8E8E93"), false);
            kosong.setGravity(Gravity.CENTER);
            kosong.setPadding(0, dp(80), 0, 0);
            daftar.addView(kosong);
        }

        SimpleDateFormat fmt = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        for (int i = 0; i < isiList.size(); i++) {
            final int idx = i;
            String isi = isiList.get(i).trim();
            String baris1 = isi.split("\n")[0];
            if (baris1.length() > 40) baris1 = baris1.substring(0, 40) + "...";

            LinearLayout item = new LinearLayout(this);
            item.setOrientation(LinearLayout.VERTICAL);
            item.setPadding(dp(4), dp(12), dp(4), dp(12));

            item.addView(teks(baris1.isEmpty() ? "Catatan Baru" : baris1,
                    17, Color.BLACK, true));
            item.addView(teks(fmt.format(new Date(waktuList.get(i))) + "  " +
                            isi.replace("\n", " "),
                    14, Color.parseColor("#8E8E93"), false));

            item.setOnClickListener(v -> tampilEditor(idx));
            item.setOnLongClickListener(v -> {
                isiList.remove(idx);
                waktuList.remove(idx);
                simpan();
                Toast.makeText(this, "Catatan dihapus", Toast.LENGTH_SHORT).show();
                tampilDaftar();
                return true;
            });
            daftar.addView(item);

            View garis = new View(this);
            garis.setBackgroundColor(Color.parseColor("#E5E5EA"));
            daftar.addView(garis, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, dp(1)));
        }

        LinearLayout bawah = new LinearLayout(this);
        bawah.setGravity(Gravity.END);
        TextView pensil = teks("🖊", 26, Color.parseColor("#E8B400"), false);
        pensil.setPadding(dp(16), dp(10), dp(4), dp(10));
        pensil.setOnClickListener(v -> tampilEditor(-1));
        bawah.addView(pensil);
        root.addView(bawah);

        setContentView(root);
    }

    private void tampilEditor(int idx) {
        editIndex = idx;
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.WHITE);
        root.setPadding(dp(20), dp(48), dp(20), dp(20));

        LinearLayout atas = new LinearLayout(this);
        TextView kembali = teks("‹ Catatan", 17,
                Color.parseColor("#E8B400"), false);
        kembali.setOnClickListener(v -> tampilDaftar());
        atas.addView(kembali);
        root.addView(atas);

        EditText editor = new EditText(this);
        editor.setHint("Mulai nulis...");
        editor.setTextSize(17);
        editor.setTextColor(Color.BLACK);
        editor.setBackgroundColor(Color.TRANSPARENT);
        editor.setGravity(Gravity.TOP);
        if (idx >= 0) {
            editor.setText(isiList.get(idx));
            editor.setSelection(editor.getText().length());
        }
        root.addView(editor, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));

        TextView simpanBtn = teks("Selesai", 17,
                Color.parseColor("#E8B400"), true);
        simpanBtn.setGravity(Gravity.END);
        simpanBtn.setPadding(dp(16), dp(12), dp(4), dp(12));
        simpanBtn.setOnClickListener(v -> {
            String isi = editor.getText().toString().trim();
            if (!isi.isEmpty()) {
                if (editIndex >= 0) {
                    isiList.set(editIndex, isi);
                    waktuList.set(editIndex, System.currentTimeMillis());
                } else {
                    isiList.add(0, isi);
                    waktuList.add(0, System.currentTimeMillis());
                }
                simpan();
            }
            tampilDaftar();
        });
        root.addView(simpanBtn);

        setContentView(root);
        editor.requestFocus();
    }

    @Override
    public void onBackPressed() {
        if (editIndex != -2) {
            tampilDaftar();
            editIndex = -2;
        } else {
            super.onBackPressed();
        }
    }
}
