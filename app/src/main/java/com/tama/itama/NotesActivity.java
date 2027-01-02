package com.tama.itama;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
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
    private final ArrayList<Boolean> sematList = new ArrayList<>();
    private int editIndex = -1;
    private EditText editor;
    private final int KUNING = Color.parseColor("#E8A600");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        muat();
        tampilDaftar();
    }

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
        sematList.clear();
        try {
            JSONArray arr = new JSONArray(getSharedPreferences("catatan",
                    MODE_PRIVATE).getString("data", "[]"));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                isiList.add(o.getString("isi"));
                waktuList.add(o.getLong("waktu"));
                sematList.add(o.optBoolean("semat", false));
            }
        } catch (Exception ignored) { }
    }

    private void simpan() {
        try {
            JSONArray arr = new JSONArray();
            for (int i = 0; i < isiList.size(); i++) {
                JSONObject o = new JSONObject();
                o.put("isi", isiList.get(i));
                o.put("waktu", waktuList.get(i));
                o.put("semat", sematList.get(i));
                arr.put(o);
            }
            getSharedPreferences("catatan", MODE_PRIVATE).edit()
                    .putString("data", arr.toString()).apply();
        } catch (Exception ignored) { }
    }

    private void simpanEditor() {
        if (editor == null) return;
        String isi = editor.getText().toString().trim();
        boolean semat = false;
        if (editIndex >= 0) {
            if (isi.equals(isiList.get(editIndex).trim())) return;
            semat = sematList.get(editIndex);
            isiList.remove(editIndex);
            waktuList.remove(editIndex);
            sematList.remove(editIndex);
            editIndex = -1;
        }
        if (!isi.isEmpty()) {
            isiList.add(0, isi);
            waktuList.add(0, System.currentTimeMillis());
            sematList.add(0, semat);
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
                & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
    }

    private int warnaLatar() {
        return gelap() ? Color.BLACK : Color.parseColor("#F2F2F7");
    }

    private int warnaTeks() {
        return gelap() ? Color.WHITE : Color.BLACK;
    }

    private int warnaKartu() {
        return gelap() ? Color.parseColor("#1C1C1E") : Color.WHITE;
    }

    private GradientDrawable latar(int warna, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setCornerRadius(dp(radius));
        d.setColor(warna);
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

    private void tampilDaftar() {
        editor = null;
        editIndex = -1;
        FrameLayout bingkai = new FrameLayout(this);
        bingkai.setBackgroundColor(warnaLatar());

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(48), dp(20), dp(96));

        LinearLayout atas = new LinearLayout(this);
        atas.setGravity(Gravity.CENTER_VERTICAL);
        atas.addView(teks("‹ Folder", 17, KUNING, false),
                new LinearLayout.LayoutParams(0, -2, 1));
        TextView titik = teks("•••", 18, warnaTeks(), true);
        titik.setBackground(latar(warnaKartu(), 100));
        titik.setPadding(dp(14), dp(6), dp(14), dp(10));
        titik.setOnClickListener(v -> Toast.makeText(this,
                "Tahan catatan buat menyematkan", Toast.LENGTH_SHORT).show());
        atas.addView(titik);
        root.addView(atas);

        TextView judul = teks("Semua iCloud", 34, warnaTeks(), true);
        judul.setPadding(0, dp(8), 0, 0);
        root.addView(judul);

        EditText cari = new EditText(this);
        cari.setHint("⌕  Cari");
        cari.setSingleLine(true);
        cari.setTextSize(16);
        cari.setTextColor(warnaTeks());
        cari.setHintTextColor(Color.GRAY);
        cari.setPadding(dp(18), dp(11), dp(18), dp(11));
        cari.setBackground(latar(gelap()
                ? Color.parseColor("#1C1C1E")
                : Color.parseColor("#E3E3E8"), 100));
        LinearLayout.LayoutParams lpCari = new LinearLayout.LayoutParams(-1, -2);
        lpCari.setMargins(0, dp(12), 0, dp(14));
        root.addView(cari, lpCari);

        ScrollView gulir = new ScrollView(this);
        gulir.setVerticalScrollBarEnabled(false);
        LinearLayout daftar = new LinearLayout(this);
        daftar.setOrientation(LinearLayout.VERTICAL);
        gulir.addView(daftar);
        root.addView(gulir, new LinearLayout.LayoutParams(-1, 0, 1));
        bingkai.addView(root);

        // Bar bawah: jumlah catatan dan tombol tulis
        LinearLayout bawah = new LinearLayout(this);
        bawah.setGravity(Gravity.CENTER_VERTICAL);
        bawah.setPadding(dp(20), 0, dp(20), dp(30));
        FrameLayout.LayoutParams bawahP = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT);
        bawahP.gravity = Gravity.BOTTOM;
        bawah.setLayoutParams(bawahP);
        TextView jumlah = teks(isiList.size() + " Catatan", 13,
                Color.GRAY, false);
        jumlah.setGravity(Gravity.CENTER);
        bawah.addView(jumlah, new LinearLayout.LayoutParams(0, -2, 1));
        TextView baru = teks("🖊", 22, warnaTeks(), false);
        baru.setGravity(Gravity.CENTER);
        GradientDrawable bulat = new GradientDrawable();
        bulat.setShape(GradientDrawable.OVAL);
        bulat.setColor(warnaKartu());
        baru.setBackground(bulat);
        baru.setOnClickListener(v -> tampilEditor(-1));
        bawah.addView(baru, new LinearLayout.LayoutParams(dp(54), dp(54)));
        bingkai.addView(bawah);

        isiDaftar(daftar, "");
        cari.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            public void onTextChanged(CharSequence s, int a, int b, int c) {
                isiDaftar(daftar, s.toString());
            }
            public void afterTextChanged(Editable s) { }
        });
        setContentView(bingkai);
    }

    private void isiDaftar(LinearLayout daftar, String kata) {
        daftar.removeAllViews();
        String dicari = kata.toLowerCase(Locale.getDefault());

        boolean adaSemat = false;
        for (int i = 0; i < isiList.size(); i++) {
            if (sematList.get(i) && cocok(i, dicari)) adaSemat = true;
        }
        if (adaSemat) {
            daftar.addView(labelGrup("Disematkan"));
            for (int i = 0; i < isiList.size(); i++) {
                if (sematList.get(i) && cocok(i, dicari)) {
                    daftar.addView(itemCatatan(i));
                }
            }
        }

        boolean adaBiasa = false;
        for (int i = 0; i < isiList.size(); i++) {
            if (!sematList.get(i) && cocok(i, dicari)) adaBiasa = true;
        }
        if (adaBiasa && adaSemat) daftar.addView(labelGrup("Hari Ini"));
        for (int i = 0; i < isiList.size(); i++) {
            if (!sematList.get(i) && cocok(i, dicari)) {
                daftar.addView(itemCatatan(i));
            }
        }

        if (daftar.getChildCount() == 0) {
            TextView kosong = teks("Tidak Ada Catatan", 20, Color.GRAY, true);
            kosong.setGravity(Gravity.CENTER);
            kosong.setPadding(0, dp(70), 0, 0);
            daftar.addView(kosong);
        }
    }

    private boolean cocok(int i, String dicari) {
        return isiList.get(i).toLowerCase(Locale.getDefault())
                .contains(dicari);
    }

    private TextView labelGrup(String s) {
        TextView t = teks(s, 20, warnaTeks(), true);
        t.setPadding(0, dp(14), 0, dp(10));
        return t;
    }

    private LinearLayout itemCatatan(int idx) {
        String isi = isiList.get(idx).trim();
        String[] pecah = isi.split("\n", 2);
        SimpleDateFormat fmt = new SimpleDateFormat("dd/MM/yy",
                Locale.getDefault());

        LinearLayout item = new LinearLayout(this);
        item.setOrientation(LinearLayout.VERTICAL);
        item.setPadding(dp(16), dp(12), dp(16), dp(12));
        item.setBackground(latar(warnaKartu(), 16));

        TextView judul = teks(pecah[0], 17, warnaTeks(), true);
        judul.setSingleLine(true);
        judul.setEllipsize(TextUtils.TruncateAt.END);
        item.addView(judul);

        String sisa = pecah.length > 1
                ? pecah[1].replace("\n", " ") : "Tidak ada teks tambahan";
        TextView ket = teks(fmt.format(new Date(waktuList.get(idx)))
                + "  " + sisa, 14, Color.GRAY, false);
        ket.setSingleLine(true);
        ket.setEllipsize(TextUtils.TruncateAt.END);
        item.addView(ket);

        item.setOnClickListener(v -> tampilEditor(idx));
        item.setOnLongClickListener(v -> {
            String[] pilihan = {sematList.get(idx)
                    ? "Lepas Sematan" : "Sematkan Catatan",
                    "Bagikan Catatan", "Hapus"};
            new AlertDialog.Builder(this)
                    .setItems(pilihan, (d, pilihanIdx) -> {
                        if (pilihanIdx == 0) {
                            sematList.set(idx, !sematList.get(idx));
                            simpan();
                            tampilDaftar();
                        } else if (pilihanIdx == 1) {
                            Intent kirim = new Intent(Intent.ACTION_SEND);
                            kirim.setType("text/plain");
                            kirim.putExtra(Intent.EXTRA_TEXT, isiList.get(idx));
                            startActivity(Intent.createChooser(kirim,
                                    "Bagikan Catatan"));
                        } else {
                            isiList.remove(idx);
                            waktuList.remove(idx);
                            sematList.remove(idx);
                            simpan();
                            tampilDaftar();
                        }
                    }).show();
            return true;
        });

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.setMargins(0, 0, 0, dp(8));
        item.setLayoutParams(lp);
        return item;
    }

    private void tampilEditor(int idx) {
        editIndex = idx;
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(gelap() ? Color.BLACK : Color.WHITE);
        root.setPadding(dp(20), dp(48), dp(20), dp(24));

        LinearLayout atas = new LinearLayout(this);
        atas.setGravity(Gravity.CENTER_VERTICAL);
        TextView kembali = teks("‹", 30, KUNING, false);
        kembali.setBackground(latar(warnaKartu(), 100));
        kembali.setPadding(dp(16), dp(2), dp(16), dp(8));
        kembali.setOnClickListener(v -> tutupEditor());
        atas.addView(kembali);
        atas.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 1f));
        TextView bagikan = teks("⇪", 20, KUNING, false);
        bagikan.setBackground(latar(warnaKartu(), 100));
        bagikan.setPadding(dp(14), dp(8), dp(14), dp(8));
        bagikan.setOnClickListener(v -> {
            Intent kirim = new Intent(Intent.ACTION_SEND);
            kirim.setType("text/plain");
            kirim.putExtra(Intent.EXTRA_TEXT, editor.getText().toString());
            startActivity(Intent.createChooser(kirim, "Bagikan Catatan"));
        });
        atas.addView(bagikan);
        TextView titik = teks("•••", 18, KUNING, true);
        titik.setBackground(latar(warnaKartu(), 100));
        titik.setPadding(dp(14), dp(6), dp(14), dp(10));
        LinearLayout.LayoutParams titikP = new LinearLayout.LayoutParams(-2, -2);
        titikP.leftMargin = dp(10);
        atas.addView(titik, titikP);
        root.addView(atas);

        long waktu = idx >= 0 ? waktuList.get(idx) : System.currentTimeMillis();
        TextView tanggal = teks(new SimpleDateFormat(
                "d MMMM yyyy 'pukul' HH.mm", new Locale("id", "ID"))
                .format(new Date(waktu)), 13, Color.GRAY, false);
        tanggal.setGravity(Gravity.CENTER);
        tanggal.setPadding(0, dp(14), 0, dp(10));
        root.addView(tanggal);

        editor = new EditText(this);
        editor.setHint("");
        editor.setTextSize(17);
        editor.setTextColor(warnaTeks());
        editor.setBackgroundColor(Color.TRANSPARENT);
        editor.setGravity(Gravity.TOP);
        if (idx >= 0) {
            editor.setText(isiList.get(idx));
            editor.setSelection(editor.getText().length());
        }
        root.addView(editor, new LinearLayout.LayoutParams(-1, 0, 1));

        // Bar alat bawah
        LinearLayout alat = new LinearLayout(this);
        alat.setGravity(Gravity.CENTER);
        alat.setBackground(latar(warnaKartu(), 100));
        alat.setPadding(dp(10), dp(10), dp(10), dp(10));
        String[] ikon = {"☑", "📷", "✎", "🖊"};
        for (String ik : ikon) {
            TextView t = teks(ik, 20, KUNING, false);
            t.setGravity(Gravity.CENTER);
            t.setOnClickListener(v -> {
                if (ik.equals("☑")) {
                    int posisi = editor.getSelectionStart();
                    editor.getText().insert(Math.max(0, posisi), "○ ");
                } else if (ik.equals("🖊")) {
                    tampilEditor(-1);
                } else {
                    Toast.makeText(this, "Belum bisa bung",
                            Toast.LENGTH_SHORT).show();
                }
            });
            alat.addView(t, new LinearLayout.LayoutParams(0, -2, 1));
        }
        root.addView(alat);

        setContentView(root);
        editor.requestFocus();
    }
}
