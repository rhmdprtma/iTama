package com.tama.itama;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Calendar;

public class RemindersActivity extends Activity {

    private boolean gelap;
    private int BG, TEKS, ABU, GARIS, KARTU;
    private final int ORANYE = Color.parseColor("#FF9500");
    private final ArrayList<String> judulList = new ArrayList<>();
    private final ArrayList<Boolean> selesaiList = new ArrayList<>();
    private final ArrayList<String> tanggalList = new ArrayList<>();
    private final ArrayList<Boolean> benderaList = new ArrayList<>();
    private String saringan = "Semua";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        gelap = (getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        BG = gelap ? Color.BLACK : Color.parseColor("#F2F2F7");
        TEKS = gelap ? Color.WHITE : Color.BLACK;
        ABU = Color.parseColor("#8E8E93");
        GARIS = gelap ? Color.parseColor("#2C2C2E")
                : Color.parseColor("#E5E5EA");
        KARTU = gelap ? Color.parseColor("#1C1C1E") : Color.WHITE;
        muat();
        tampil();
    }

    private void muat() {
        judulList.clear();
        selesaiList.clear();
        tanggalList.clear();
        benderaList.clear();
        try {
            JSONArray arr = new JSONArray(getSharedPreferences("pengingat",
                    MODE_PRIVATE).getString("data", "[]"));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                judulList.add(o.getString("judul"));
                selesaiList.add(o.getBoolean("selesai"));
                tanggalList.add(o.optString("tanggal", ""));
                benderaList.add(o.optBoolean("bendera", false));
            }
        } catch (Exception ignored) { }
    }

    private void simpan() {
        try {
            JSONArray arr = new JSONArray();
            for (int i = 0; i < judulList.size(); i++) {
                JSONObject o = new JSONObject();
                o.put("judul", judulList.get(i));
                o.put("selesai", selesaiList.get(i));
                o.put("tanggal", tanggalList.get(i));
                o.put("bendera", benderaList.get(i));
                arr.put(o);
            }
            getSharedPreferences("pengingat", MODE_PRIVATE).edit()
                    .putString("data", arr.toString()).apply();
        } catch (Exception ignored) { }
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

    private GradientDrawable latar(int warna, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(warna);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private boolean cocok(int i) {
        if (saringan.equals("Semua")) return !selesaiList.get(i);
        if (saringan.equals("Ditandai"))
            return benderaList.get(i) && !selesaiList.get(i);
        if (saringan.equals("Terjadwal"))
            return !tanggalList.get(i).isEmpty() && !selesaiList.get(i);
        if (saringan.equals("Selesai")) return selesaiList.get(i);
        return !selesaiList.get(i); // Hari Ini
    }

    private int hitung(String nama) {
        String lama = saringan;
        saringan = nama;
        int jumlah = 0;
        for (int i = 0; i < judulList.size(); i++) if (cocok(i)) jumlah++;
        saringan = lama;
        return jumlah;
    }

    private void tampil() {
        FrameLayout bingkai = new FrameLayout(this);
        bingkai.setBackgroundColor(BG);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(48), dp(20), dp(96));

        LinearLayout atas = new LinearLayout(this);
        atas.setGravity(Gravity.CENTER_VERTICAL);
        atas.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 1f));
        TextView edit = teks("Edit", 17, ORANYE, false);
        edit.setBackground(latar(KARTU, 100));
        edit.setPadding(dp(16), dp(7), dp(16), dp(7));
        edit.setOnClickListener(v -> Toast.makeText(this,
                "Tahan pengingat buat menghapus", Toast.LENGTH_SHORT).show());
        atas.addView(edit);
        root.addView(atas);

        EditText cari = new EditText(this);
        cari.setHint("⌕  Cari");
        cari.setHintTextColor(ABU);
        cari.setTextColor(TEKS);
        cari.setTextSize(16);
        cari.setSingleLine(true);
        cari.setBackground(latar(gelap
                ? Color.parseColor("#1C1C1E")
                : Color.parseColor("#E3E3E8"), 100));
        cari.setPadding(dp(18), dp(11), dp(18), dp(11));
        LinearLayout.LayoutParams cariP = new LinearLayout.LayoutParams(-1, -2);
        cariP.setMargins(0, dp(12), 0, dp(16));
        root.addView(cari, cariP);

        // Kotak pintar 2 kolom
        String[][] kotak = {
                {"◷", "Hari Ini", "#0A84FF"},
                {"▦", "Terjadwal", "#FF453A"},
                {"▤", "Semua", "#48484A"},
                {"⚑", "Ditandai", "#FF9500"},
                {"✓", "Selesai", "#8E8E93"}};
        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(2);
        for (String[] k : kotak) {
            LinearLayout sel = new LinearLayout(this);
            sel.setOrientation(LinearLayout.VERTICAL);
            sel.setBackground(latar(KARTU, 16));
            sel.setPadding(dp(16), dp(14), dp(16), dp(14));
            LinearLayout barisAtas = new LinearLayout(this);
            TextView ikon = teks(k[0], 17, Color.WHITE, true);
            ikon.setGravity(Gravity.CENTER);
            GradientDrawable bulat = new GradientDrawable();
            bulat.setShape(GradientDrawable.OVAL);
            bulat.setColor(Color.parseColor(k[2]));
            ikon.setBackground(bulat);
            barisAtas.addView(ikon,
                    new LinearLayout.LayoutParams(dp(34), dp(34)));
            TextView jumlah = teks(String.valueOf(hitung(k[1])),
                    26, TEKS, true);
            jumlah.setGravity(Gravity.END);
            barisAtas.addView(jumlah, new LinearLayout.LayoutParams(0, -2, 1));
            sel.addView(barisAtas);
            TextView nama = teks(k[1], 16, ABU, true);
            nama.setPadding(0, dp(8), 0, 0);
            sel.addView(nama);
            sel.setOnClickListener(v -> {
                saringan = k[1];
                tampil();
            });
            GridLayout.LayoutParams gp = new GridLayout.LayoutParams(
                    GridLayout.spec(GridLayout.UNDEFINED, 1f),
                    GridLayout.spec(GridLayout.UNDEFINED, 1f));
            gp.width = 0;
            gp.setMargins(dp(4), dp(4), dp(4), dp(4));
            grid.addView(sel, gp);
        }
        root.addView(grid);

        TextView label = teks("Daftar Saya", 20, TEKS, true);
        label.setPadding(0, dp(20), 0, dp(10));
        root.addView(label);

        ScrollView scroll = new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);
        LinearLayout daftar = new LinearLayout(this);
        daftar.setOrientation(LinearLayout.VERTICAL);
        daftar.setBackground(latar(KARTU, 16));
        daftar.setPadding(dp(16), dp(4), dp(16), dp(4));
        scroll.addView(daftar);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        boolean ada = false;
        for (int i = 0; i < judulList.size(); i++) {
            if (!cocok(i)) continue;
            ada = true;
            final int idx = i;
            boolean selesai = selesaiList.get(i);

            LinearLayout item = new LinearLayout(this);
            item.setGravity(Gravity.CENTER_VERTICAL);
            item.setPadding(0, dp(12), 0, dp(12));

            TextView lingkaran = teks(selesai ? "●" : "○", 26, ORANYE, false);
            lingkaran.setPadding(0, 0, dp(14), 0);
            lingkaran.setOnClickListener(v -> {
                selesaiList.set(idx, !selesaiList.get(idx));
                simpan();
                tampil();
            });
            item.addView(lingkaran);

            LinearLayout nama = new LinearLayout(this);
            nama.setOrientation(LinearLayout.VERTICAL);
            TextView judul = teks(judulList.get(i), 17,
                    selesai ? ABU : TEKS, false);
            if (selesai) {
                judul.setPaintFlags(judul.getPaintFlags()
                        | Paint.STRIKE_THRU_TEXT_FLAG);
            }
            nama.addView(judul);
            if (!tanggalList.get(i).isEmpty()) {
                nama.addView(teks(tanggalList.get(i), 13, ABU, false));
            }
            item.addView(nama, new LinearLayout.LayoutParams(0, -2, 1));

            if (benderaList.get(i)) {
                item.addView(teks("⚑", 16, ORANYE, false));
            }
            item.setOnLongClickListener(v -> {
                judulList.remove(idx);
                selesaiList.remove(idx);
                tanggalList.remove(idx);
                benderaList.remove(idx);
                simpan();
                Toast.makeText(this, "Pengingat dihapus",
                        Toast.LENGTH_SHORT).show();
                tampil();
                return true;
            });
            daftar.addView(item);
            View garis = new View(this);
            garis.setBackgroundColor(GARIS);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, dp(1));
            lp.leftMargin = dp(40);
            daftar.addView(garis, lp);
        }
        if (!ada) {
            TextView kosong = teks("Tidak Ada Pengingat", 17, ABU, true);
            kosong.setGravity(Gravity.CENTER);
            kosong.setPadding(0, dp(30), 0, dp(30));
            daftar.addView(kosong);
        }

        bingkai.addView(root);

        // Bar bawah
        LinearLayout bawah = new LinearLayout(this);
        bawah.setGravity(Gravity.CENTER_VERTICAL);
        bawah.setPadding(dp(20), 0, dp(20), dp(30));
        FrameLayout.LayoutParams bawahP = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT);
        bawahP.gravity = Gravity.BOTTOM;
        bawah.setLayoutParams(bawahP);
        TextView baru = teks("⊕  Pengingat Baru", 17, ORANYE, true);
        baru.setOnClickListener(v -> tampilTambah());
        bawah.addView(baru, new LinearLayout.LayoutParams(0, -2, 1));
        TextView tambahDaftar = teks("Tambah Daftar", 17, ORANYE, false);
        tambahDaftar.setOnClickListener(v -> Toast.makeText(this,
                "Daftar baru belum bisa bung", Toast.LENGTH_SHORT).show());
        bawah.addView(tambahDaftar);
        bingkai.addView(bawah);

        setContentView(bingkai);
    }

    private void tampilTambah() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        root.setPadding(dp(20), dp(48), dp(20), dp(24));

        final String[] tanggalDipilih = {""};
        final boolean[] benderaDipilih = {false};

        LinearLayout atas = new LinearLayout(this);
        atas.setGravity(Gravity.CENTER_VERTICAL);
        TextView batal = teks("✕", 18, TEKS, false);
        batal.setBackground(latar(KARTU, 100));
        batal.setPadding(dp(14), dp(8), dp(14), dp(8));
        batal.setOnClickListener(v -> tampil());
        atas.addView(batal);
        atas.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 1f));

        EditText input = new EditText(this);
        input.setHint("Judul");
        input.setHintTextColor(ABU);
        input.setTextSize(17);
        input.setTextColor(TEKS);
        input.setBackground(latar(KARTU, 14));
        input.setPadding(dp(16), dp(14), dp(16), dp(14));

        TextView tambah = teks("✓", 20, Color.WHITE, true);
        tambah.setGravity(Gravity.CENTER);
        GradientDrawable bulat = new GradientDrawable();
        bulat.setShape(GradientDrawable.OVAL);
        bulat.setColor(ORANYE);
        tambah.setBackground(bulat);
        tambah.setOnClickListener(v -> {
            String s = input.getText().toString().trim();
            if (!s.isEmpty()) {
                judulList.add(s);
                selesaiList.add(false);
                tanggalList.add(tanggalDipilih[0]);
                benderaList.add(benderaDipilih[0]);
                simpan();
            }
            tampil();
        });
        atas.addView(tambah, new LinearLayout.LayoutParams(dp(44), dp(44)));
        root.addView(atas);

        TextView judul = teks("Pengingat Baru", 24, TEKS, true);
        judul.setGravity(Gravity.CENTER);
        judul.setPadding(0, dp(16), 0, dp(20));
        root.addView(judul);
        root.addView(input);

        // Detail: tanggal dan bendera
        LinearLayout kartu = new LinearLayout(this);
        kartu.setOrientation(LinearLayout.VERTICAL);
        kartu.setBackground(latar(KARTU, 16));
        LinearLayout.LayoutParams kartuP = new LinearLayout.LayoutParams(-1, -2);
        kartuP.topMargin = dp(16);
        root.addView(kartu, kartuP);

        TextView barisTanggal = teks("▦   Tanggal", 17, TEKS, false);
        barisTanggal.setPadding(dp(16), dp(15), dp(16), dp(15));
        barisTanggal.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            new DatePickerDialog(this, (view, tahun, bulan, hari) -> {
                tanggalDipilih[0] = hari + "/" + (bulan + 1) + "/" + tahun;
                barisTanggal.setText("▦   " + tanggalDipilih[0]);
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH),
                    c.get(Calendar.DAY_OF_MONTH)).show();
        });
        kartu.addView(barisTanggal);

        TextView barisBendera = teks("⚑   Tandai", 17, TEKS, false);
        barisBendera.setPadding(dp(16), dp(15), dp(16), dp(15));
        barisBendera.setOnClickListener(v -> {
            benderaDipilih[0] = !benderaDipilih[0];
            barisBendera.setText(benderaDipilih[0]
                    ? "⚑   Ditandai" : "⚑   Tandai");
            barisBendera.setTextColor(benderaDipilih[0] ? ORANYE : TEKS);
        });
        kartu.addView(barisBendera);

        setContentView(root);
        input.requestFocus();
    }
}
