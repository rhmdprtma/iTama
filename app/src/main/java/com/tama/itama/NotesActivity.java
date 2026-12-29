package com.tama.itama;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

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
    private EditText editor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        muat();
        tampilDaftar();
    }

    // Catatan tersimpan otomatis walaupun pindah aplikasi
    @Override
    protected void onPause() {
        super.onPause();
        simpanEditor();
    }

    @Override
    public void onBackPressed() {
        if (editor != null) tutupEditor();
        else super.onBackPressed();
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

    private void simpanEditor() {
        if (editor == null) return;
        String isi = editor.getText().toString().trim();
        if (editIndex >= 0) {
            if (isi.equals(isiList.get(editIndex).trim())) return;
            isiList.remove(editIndex);
            waktuList.remove(editIndex);
            editIndex = -1;
        }
        if (!isi.isEmpty()) {
            isiList.add(0, isi);
            waktuList.add(0, System.currentTimeMillis());
            editIndex = 0;
        }
        simpan();
    }

    private void tutupEditor() {
        simpanEditor();
        tampilDaftar();
    }

    private boolean gelap() {
        return (getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
    }

    private int warnaLatar() {
        return gelap() ? Color.BLACK : Color.parseColor("#F2F2F7");
    }

    private int warnaTeks() {
        return gelap() ? Color.WHITE : Color.BLACK;
    }

    private GradientDrawable kartu() {
        GradientDrawable d = new GradientDrawable();
        d.setCornerRadius(dp(12));
        d.setColor(gelap() ? Color.parseColor("#1C1C1E") : Color.WHITE);
        return d;
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private TextView teks(String s, int ukuran, int warna, boolean tebal) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(ukuran);
        t.setTextColor(warna);
        if (tebal) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    private LinearLayout halaman() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(warnaLatar());
        root.setPadding(dp(20), dp(40), dp(20), dp(16));
        return root;
    }

    private void tampilDaftar() {
        editor = null;
        editIndex = -1;
        LinearLayout root = halaman();
        root.addView(teks("Catatan", 34, warnaTeks(), true));

        EditText cari = new EditText(this);
        cari.setHint("Cari");
        cari.setSingleLine(true);
        cari.setTextSize(16);
        cari.setTextColor(warnaTeks());
        cari.setHintTextColor(Color.GRAY);
        cari.setPadding(dp(14), dp(10), dp(14), dp(10));
        cari.setBackground(kartu());
        LinearLayout.LayoutParams lpCari = new LinearLayout.LayoutParams(-1, -2);
        lpCari.setMargins(0, dp(10), 0, dp(14));
        root.addView(cari, lpCari);

        ScrollView gulir = new ScrollView(this);
        LinearLayout daftar = new LinearLayout(this);
        daftar.setOrientation(LinearLayout.VERTICAL);
        gulir.addView(daftar);
        root.addView(gulir, new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout bawah = new LinearLayout(this);
        bawah.setGravity(Gravity.CENTER_VERTICAL);
        TextView jumlah = teks(isiList.size() + " Catatan", 13, Color.GRAY, false);
        bawah.addView(jumlah, new LinearLayout.LayoutParams(0, -2, 1));
        TextView baru = teks("＋ Baru", 17, Color.parseColor("#E8A600"), true);
        baru.setPadding(dp(16), dp(12), dp(4), dp(8));
        baru.setOnClickListener(v -> tampilEditor(-1));
        bawah.addView(baru);
        root.addView(bawah);

        isiDaftar(daftar, "");
        cari.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            public void onTextChanged(CharSequence s, int a, int b, int c) {
                isiDaftar(daftar, s.toString());
            }
            public void afterTextChanged(Editable s) { }
        });

        setContentView(root);
    }

    private void isiDaftar(LinearLayout daftar, String kata) {
        daftar.removeAllViews();
        String dicari = kata.toLowerCase(Locale.getDefault());
        SimpleDateFormat fmt = new SimpleDateFormat("dd/MM/yy", Locale.getDefault());

        for (int i = 0; i < isiList.size(); i++) {
            final int idx = i;
            String isi = isiList.get(i).trim();
            if (!isi.toLowerCase(Locale.getDefault()).contains(dicari)) continue;
            String[] pecah = isi.split("\n", 2);

            LinearLayout item = new LinearLayout(this);
            item.setOrientation(LinearLayout.VERTICAL);
            item.setPadding(dp(16), dp(12), dp(16), dp(12));
            item.setBackground(kartu());

            TextView judul = teks(pecah[0], 17, warnaTeks(), true);
            judul.setSingleLine(true);
            judul.setEllipsize(TextUtils.TruncateAt.END);
            item.addView(judul);

            String sisa = pecah.length > 1 ? pecah[1].replace("\n", " ") : "";
            TextView ket = teks(fmt.format(new Date(waktuList.get(i))) + "  " + sisa,
                    14, Color.GRAY, false);
            ket.setSingleLine(true);
            ket.setEllipsize(TextUtils.TruncateAt.END);
            item.addView(ket);

            item.setOnClickListener(v -> tampilEditor(idx));
            item.setOnLongClickListener(v -> {
                new AlertDialog.Builder(this)
                        .setMessage("Hapus catatan ini?")
                        .setPositiveButton("Hapus", (d, w) -> {
                            isiList.remove(idx);
                            waktuList.remove(idx);
                            simpan();
                            tampilDaftar();
                        })
                        .setNegativeButton("Batal", null)
                        .show();
                return true;
            });

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            lp.setMargins(0, 0, 0, dp(8));
            daftar.addView(item, lp);
        }

        if (daftar.getChildCount() == 0) {
            TextView kosong = teks("Tidak ada catatan", 16, Color.GRAY, false);
            kosong.setGravity(Gravity.CENTER);
            kosong.setPadding(0, dp(60), 0, 0);
            daftar.addView(kosong);
        }
    }

    private void tampilEditor(int idx) {
        editIndex = idx;
        LinearLayout root = halaman();

        TextView kembali = teks("‹ Catatan", 17, Color.parseColor("#E8A600"), false);
        kembali.setPadding(0, dp(8), dp(16), dp(12));
        kembali.setOnClickListener(v -> tutupEditor());
        root.addView(kembali);

        editor = new EditText(this);
        editor.setHint("Mulai nulis...");
        editor.setTextSize(17);
        editor.setTextColor(warnaTeks());
        editor.setHintTextColor(Color.GRAY);
        editor.setBackgroundColor(Color.TRANSPARENT);
        editor.setGravity(Gravity.TOP);
        if (idx >= 0) {
            editor.setText(isiList.get(idx));
            editor.setSelection(editor.getText().length());
        }
        root.addView(editor, new LinearLayout.LayoutParams(-1, 0, 1));

        setContentView(root);
        editor.requestFocus();
    }
}
