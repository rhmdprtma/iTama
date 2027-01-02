package com.tama.itama;

import android.app.Activity;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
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

import java.util.ArrayList;

public class MailActivity extends Activity {

    private boolean gelap;
    private int BG, TEKS, ABU, GARIS, KARTU;
    private final int BIRU = Color.parseColor("#0A84FF");
    private final ArrayList<String[]> terkirim = new ArrayList<>();
    private String kategori = "Utama";

    // dari, subjek, isi, waktu, kategori
    private final String[][] contoh = {
            {"Apple", "Selamat datang di iTama",
                    "Halo bung, ini Mail punya kita sendiri. "
                            + "Nanti kalo udah nyambung akun beneran, "
                            + "surat masuknya muncul di sini.",
                    "09.41", "Utama"},
            {"iTama", "Aplikasi yang udah jadi",
                    "Kalkulator, Kalender, Kamera, Jam, File, Kesehatan, "
                            + "sekarang Mail. Pelan-pelan jadi iPhone beneran bung.",
                    "Kemarin", "Utama"},
            {"GitHub", "Build iTama berhasil",
                    "Workflow Android CI selesai tanpa error. "
                            + "APK terbaru siap diunduh dari Releases.",
                    "Kemarin", "Pembaruan"},
            {"QRIS", "Terima kasih sudah mendukung",
                    "Dukungan lu bikin iTama terus diupdate bung. Makasih banyak.",
                    "Senin", "Transaksi"},
            {"App Store", "Aplikasi pilihan minggu ini",
                    "Lihat aplikasi dan game yang lagi ramai minggu ini.",
                    "Minggu", "Promosi"}
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        gelap = (getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        BG = gelap ? Color.BLACK : Color.WHITE;
        TEKS = gelap ? Color.WHITE : Color.BLACK;
        ABU = Color.parseColor("#8E8E93");
        GARIS = gelap ? Color.parseColor("#2C2C2E")
                : Color.parseColor("#E5E5EA");
        KARTU = gelap ? Color.parseColor("#1C1C1E")
                : Color.parseColor("#F2F2F7");
        muat();
        tampilDaftar();
    }

    private void muat() {
        terkirim.clear();
        try {
            JSONArray arr = new JSONArray(getSharedPreferences("mail",
                    MODE_PRIVATE).getString("terkirim", "[]"));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                terkirim.add(new String[]{o.getString("ke"),
                        o.getString("subjek"), o.getString("isi")});
            }
        } catch (Exception ignored) { }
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

    private void tambahItem(LinearLayout daftar, String dari, String subjek,
                            String isi, String waktu, boolean belumDibaca) {
        LinearLayout item = new LinearLayout(this);
        item.setPadding(dp(2), dp(12), dp(2), dp(12));

        // Titik biru belum dibaca
        TextView titik = teks(belumDibaca ? "●" : " ", 10, BIRU, false);
        titik.setPadding(0, dp(6), dp(8), 0);
        item.addView(titik);

        // Avatar inisial
        TextView avatar = teks(dari.substring(0, 1), 16, Color.WHITE, true);
        avatar.setGravity(Gravity.CENTER);
        GradientDrawable bulat = new GradientDrawable();
        bulat.setShape(GradientDrawable.OVAL);
        bulat.setColor(Color.parseColor("#5E5CE6"));
        avatar.setBackground(bulat);
        LinearLayout.LayoutParams avatarP =
                new LinearLayout.LayoutParams(dp(40), dp(40));
        avatarP.rightMargin = dp(12);
        item.addView(avatar, avatarP);

        LinearLayout kanan = new LinearLayout(this);
        kanan.setOrientation(LinearLayout.VERTICAL);
        LinearLayout baris = new LinearLayout(this);
        baris.addView(teks(dari, 17, TEKS, true),
                new LinearLayout.LayoutParams(0, -2, 1));
        baris.addView(teks(waktu + "  ›", 14, ABU, false));
        kanan.addView(baris);
        kanan.addView(teks(subjek, 15, TEKS, false));
        TextView ringkas = teks(isi.replace("\n", " "), 14, ABU, false);
        ringkas.setMaxLines(2);
        kanan.addView(ringkas);
        item.addView(kanan, new LinearLayout.LayoutParams(0, -2, 1));

        item.setOnClickListener(v -> tampilBaca(dari, subjek, isi));
        daftar.addView(item);
        View garis = new View(this);
        garis.setBackgroundColor(GARIS);
        LinearLayout.LayoutParams gp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(1));
        gp.leftMargin = dp(66);
        daftar.addView(garis, gp);
    }

    private void tampilDaftar() {
        FrameLayout bingkai = new FrameLayout(this);
        bingkai.setBackgroundColor(BG);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(48), dp(20), dp(96));

        LinearLayout atas = new LinearLayout(this);
        atas.setGravity(Gravity.CENTER_VERTICAL);
        atas.addView(teks("‹ Kotak Surat", 17, BIRU, false),
                new LinearLayout.LayoutParams(0, -2, 1));
        TextView edit = teks("Edit", 17, BIRU, false);
        edit.setBackground(latar(KARTU, 100));
        edit.setPadding(dp(16), dp(7), dp(16), dp(7));
        atas.addView(edit);
        root.addView(atas);

        TextView judul = teks("Kotak Masuk", 34, TEKS, true);
        judul.setPadding(0, dp(8), 0, dp(10));
        root.addView(judul);

        // Kategori surat
        String[] daftarKategori = {"Utama", "Transaksi", "Pembaruan", "Promosi"};
        LinearLayout barKategori = new LinearLayout(this);
        barKategori.setBackground(latar(KARTU, 100));
        barKategori.setPadding(dp(4), dp(4), dp(4), dp(4));
        for (String k : daftarKategori) {
            TextView t = teks(k, 13, kategori.equals(k) ? TEKS : ABU,
                    kategori.equals(k));
            t.setGravity(Gravity.CENTER);
            t.setPadding(dp(6), dp(8), dp(6), dp(8));
            if (kategori.equals(k)) {
                t.setBackground(latar(gelap
                        ? Color.parseColor("#3A3A3C") : Color.WHITE, 100));
            }
            t.setOnClickListener(v -> {
                kategori = k;
                tampilDaftar();
            });
            barKategori.addView(t, new LinearLayout.LayoutParams(0, -2, 1));
        }
        root.addView(barKategori);

        ScrollView scroll = new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);
        LinearLayout daftar = new LinearLayout(this);
        daftar.setOrientation(LinearLayout.VERTICAL);
        daftar.setPadding(0, dp(8), 0, 0);
        scroll.addView(daftar);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        int jumlah = 0;
        for (String[] m : contoh) {
            if (m[4].equals(kategori)) {
                tambahItem(daftar, m[0], m[1], m[2], m[3], jumlah == 0);
                jumlah++;
            }
        }
        if (kategori.equals("Utama")) {
            for (String[] m : terkirim) {
                tambahItem(daftar, "Ke: " + m[0], m[1], m[2],
                        "Terkirim", false);
                jumlah++;
            }
        }
        if (jumlah == 0) {
            TextView kosong = teks("Tidak Ada Surat", 20, ABU, true);
            kosong.setGravity(Gravity.CENTER);
            kosong.setPadding(0, dp(70), 0, 0);
            daftar.addView(kosong);
        }

        bingkai.addView(root);

        // Bar bawah: jumlah surat dan tombol tulis
        LinearLayout bawah = new LinearLayout(this);
        bawah.setGravity(Gravity.CENTER_VERTICAL);
        bawah.setPadding(dp(20), 0, dp(20), dp(30));
        FrameLayout.LayoutParams bawahP = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT);
        bawahP.gravity = Gravity.BOTTOM;
        bawah.setLayoutParams(bawahP);
        TextView info = teks("Baru Diperbarui\n" + jumlah + " Belum Dibaca",
                12, ABU, false);
        info.setGravity(Gravity.CENTER);
        bawah.addView(info, new LinearLayout.LayoutParams(0, -2, 1));
        TextView tulis = teks("🖊", 22, TEKS, false);
        tulis.setGravity(Gravity.CENTER);
        GradientDrawable bulat = new GradientDrawable();
        bulat.setShape(GradientDrawable.OVAL);
        bulat.setColor(KARTU);
        tulis.setBackground(bulat);
        tulis.setOnClickListener(v -> tampilTulis());
        bawah.addView(tulis, new LinearLayout.LayoutParams(dp(54), dp(54)));
        bingkai.addView(bawah);

        setContentView(bingkai);
    }

    private void tampilBaca(String dari, String subjek, String isi) {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        root.setPadding(dp(20), dp(48), dp(20), dp(24));

        LinearLayout atas = new LinearLayout(this);
        TextView kembali = teks("‹ Kotak Masuk", 17, BIRU, false);
        kembali.setOnClickListener(v -> tampilDaftar());
        atas.addView(kembali, new LinearLayout.LayoutParams(0, -2, 1));
        atas.addView(teks("⌄  ⌃", 17, BIRU, false));
        root.addView(atas);

        TextView s = teks(subjek, 24, TEKS, true);
        s.setPadding(0, dp(20), 0, dp(14));
        root.addView(s);

        LinearLayout pengirim = new LinearLayout(this);
        pengirim.setGravity(Gravity.CENTER_VERTICAL);
        TextView avatar = teks(dari.substring(0, 1), 16, Color.WHITE, true);
        avatar.setGravity(Gravity.CENTER);
        GradientDrawable bulat = new GradientDrawable();
        bulat.setShape(GradientDrawable.OVAL);
        bulat.setColor(Color.parseColor("#5E5CE6"));
        avatar.setBackground(bulat);
        LinearLayout.LayoutParams avatarP =
                new LinearLayout.LayoutParams(dp(40), dp(40));
        avatarP.rightMargin = dp(12);
        pengirim.addView(avatar, avatarP);
        LinearLayout nama = new LinearLayout(this);
        nama.setOrientation(LinearLayout.VERTICAL);
        nama.addView(teks(dari, 16, TEKS, true));
        nama.addView(teks("Ke: saya  ›", 14, ABU, false));
        pengirim.addView(nama);
        root.addView(pengirim);

        TextView badan = teks(isi, 16, TEKS, false);
        badan.setPadding(0, dp(24), 0, 0);
        badan.setLineSpacing(dp(4), 1f);
        root.addView(badan, new LinearLayout.LayoutParams(-1, 0, 1));

        // Bar alat bawah
        LinearLayout alat = new LinearLayout(this);
        alat.setGravity(Gravity.CENTER);
        alat.setBackground(latar(KARTU, 100));
        alat.setPadding(dp(10), dp(10), dp(10), dp(10));
        String[] ikon = {"🗑", "📁", "↩", "🖊"};
        for (String ik : ikon) {
            TextView t = teks(ik, 20, BIRU, false);
            t.setGravity(Gravity.CENTER);
            t.setOnClickListener(v -> {
                if (ik.equals("🖊")) tampilTulis();
                else Toast.makeText(this, "Belum bisa bung",
                        Toast.LENGTH_SHORT).show();
            });
            alat.addView(t, new LinearLayout.LayoutParams(0, -2, 1));
        }
        root.addView(alat);
        setContentView(root);
    }

    private EditText kolom(String petunjuk) {
        EditText e = new EditText(this);
        e.setHint(petunjuk);
        e.setHintTextColor(ABU);
        e.setTextSize(16);
        e.setTextColor(TEKS);
        e.setBackgroundColor(Color.TRANSPARENT);
        e.setPadding(0, dp(12), 0, dp(12));
        return e;
    }

    private void tampilTulis() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        root.setPadding(dp(20), dp(48), dp(20), dp(20));

        LinearLayout atas = new LinearLayout(this);
        atas.setGravity(Gravity.CENTER_VERTICAL);
        TextView batal = teks("✕", 20, TEKS, false);
        batal.setBackground(latar(KARTU, 100));
        batal.setPadding(dp(14), dp(8), dp(14), dp(8));
        batal.setOnClickListener(v -> tampilDaftar());
        atas.addView(batal);
        atas.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 1f));

        EditText ke = kolom("Ke:");
        EditText cc = kolom("Cc/Bcc, Dari: saya");
        EditText subjek = kolom("Subjek:");
        EditText isi = kolom("Tulis suratnya di sini");
        isi.setGravity(Gravity.TOP);
        isi.setHintTextColor(ABU);

        // Tombol kirim panah biru bulat
        TextView kirim = teks("↑", 22, Color.WHITE, true);
        kirim.setGravity(Gravity.CENTER);
        GradientDrawable bulat = new GradientDrawable();
        bulat.setShape(GradientDrawable.OVAL);
        bulat.setColor(BIRU);
        kirim.setBackground(bulat);
        kirim.setOnClickListener(v -> {
            String tujuan = ke.getText().toString().trim();
            if (tujuan.isEmpty()) {
                Toast.makeText(this, "Isi dulu mau kirim ke siapa bung",
                        Toast.LENGTH_SHORT).show();
                return;
            }
            terkirim.add(0, new String[]{tujuan,
                    subjek.getText().toString().trim(),
                    isi.getText().toString().trim()});
            simpan();
            Intent email = new Intent(Intent.ACTION_SENDTO,
                    Uri.fromParts("mailto", tujuan, null));
            email.putExtra(Intent.EXTRA_SUBJECT,
                    subjek.getText().toString().trim());
            email.putExtra(Intent.EXTRA_TEXT,
                    isi.getText().toString().trim());
            try {
                startActivity(Intent.createChooser(email, "Kirim dengan"));
            } catch (Exception e) {
                Toast.makeText(this, "Belum ada aplikasi email",
                        Toast.LENGTH_LONG).show();
            }
            tampilDaftar();
        });
        atas.addView(kirim, new LinearLayout.LayoutParams(dp(44), dp(44)));
        root.addView(atas);

        TextView judul = teks("Pesan Baru", 20, TEKS, true);
        judul.setGravity(Gravity.CENTER);
        judul.setPadding(0, dp(10), 0, dp(6));
        root.addView(judul);

        root.addView(ke);
        root.addView(garisTipis());
        root.addView(cc);
        root.addView(garisTipis());
        root.addView(subjek);
        root.addView(garisTipis());
        root.addView(isi, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(root);
        ke.requestFocus();
    }

    private View garisTipis() {
        View g = new View(this);
        g.setBackgroundColor(GARIS);
        g.setLayoutParams(new LinearLayout.LayoutParams(-1, dp(1)));
        return g;
    }
}
