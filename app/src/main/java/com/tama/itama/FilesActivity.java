package com.tama.itama;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Locale;

public class FilesActivity extends Activity {

    private static final int REQUEST_FILE = 41;
    private boolean gelap;
    private int BG, TEKS, ABU, GARIS, KARTU;
    private final int BIRU = Color.parseColor("#0A84FF");
    private int tab = 2; // 0 Terbaru, 1 Dibagikan, 2 Telusuri
    private String cari = "";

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
        bangun();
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

    private SharedPreferences prefs() {
        return getSharedPreferences("file", MODE_PRIVATE);
    }

    private ArrayList<String> fileTerbaru() {
        ArrayList<String> hasil = new ArrayList<>();
        String simpan = prefs().getString("terbaru", "");
        if (!simpan.isEmpty()) {
            for (String s : simpan.split("\n")) hasil.add(s);
        }
        return hasil;
    }

    private void bangun() {
        FrameLayout bingkai = new FrameLayout(this);
        bingkai.setBackgroundColor(BG);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(48), dp(20), dp(110));

        String[] judulTab = {"Terbaru", "Dibagikan", "Telusuri"};
        LinearLayout atas = new LinearLayout(this);
        atas.setGravity(Gravity.CENTER_VERTICAL);
        TextView judul = teks(judulTab[tab], 34, TEKS, true);
        atas.addView(judul, new LinearLayout.LayoutParams(0, -2, 1));
        TextView titik = teks("•••", 20, BIRU, true);
        titik.setBackground(latar(KARTU, 100));
        titik.setPadding(dp(14), dp(6), dp(14), dp(10));
        titik.setOnClickListener(v -> bukaPemilihFile());
        atas.addView(titik);
        root.addView(atas);

        // Kolom cari kapsul
        EditText kolomCari = new EditText(this);
        kolomCari.setHint("⌕  Cari");
        kolomCari.setHintTextColor(ABU);
        kolomCari.setTextColor(TEKS);
        kolomCari.setTextSize(16);
        kolomCari.setBackground(latar(gelap
                ? Color.parseColor("#1C1C1E")
                : Color.parseColor("#E3E3E8"), 100));
        kolomCari.setPadding(dp(18), dp(10), dp(18), dp(10));
        kolomCari.setSingleLine(true);
        LinearLayout.LayoutParams cariP = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        cariP.topMargin = dp(12);
        cariP.bottomMargin = dp(16);
        root.addView(kolomCari, cariP);
        kolomCari.setOnEditorActionListener((v, aksi, e) -> {
            cari = kolomCari.getText().toString().trim().toLowerCase();
            bangun();
            return true;
        });

        ScrollView gulir = new ScrollView(this);
        gulir.setVerticalScrollBarEnabled(false);
        LinearLayout isi = new LinearLayout(this);
        isi.setOrientation(LinearLayout.VERTICAL);
        gulir.addView(isi);
        root.addView(gulir, new LinearLayout.LayoutParams(-1, 0, 1));

        if (tab == 2) isiTelusuri(isi);
        else if (tab == 0) isiTerbaru(isi);
        else isiDibagikan(isi);

        bingkai.addView(root);
        bingkai.addView(tabBar(judulTab));
        setContentView(bingkai);
    }

    private LinearLayout tabBar(String[] judulTab) {
        LinearLayout bawah = new LinearLayout(this);
        bawah.setBackground(latar(KARTU, 100));
        bawah.setPadding(dp(8), dp(6), dp(8), dp(6));
        FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT);
        p.gravity = Gravity.BOTTOM;
        p.setMargins(dp(16), 0, dp(16), dp(26));
        bawah.setLayoutParams(p);

        String[] ikon = {"◷", "👥", "▦"};
        for (int i = 0; i < 3; i++) {
            final int idx = i;
            LinearLayout sel = new LinearLayout(this);
            sel.setOrientation(LinearLayout.VERTICAL);
            sel.setGravity(Gravity.CENTER);
            sel.setPadding(0, dp(6), 0, dp(6));
            if (tab == i) sel.setBackground(latar(gelap
                    ? Color.parseColor("#3A3A3C")
                    : Color.parseColor("#E5E5EA"), 100));
            int warna = tab == i ? BIRU : ABU;
            TextView ik = teks(ikon[i], 18, warna, false);
            ik.setGravity(Gravity.CENTER);
            TextView nama = teks(judulTab[i], 10, warna, false);
            nama.setGravity(Gravity.CENTER);
            sel.addView(ik);
            sel.addView(nama);
            sel.setOnClickListener(v -> {
                tab = idx;
                cari = "";
                bangun();
            });
            bawah.addView(sel, new LinearLayout.LayoutParams(0, -2, 1));
        }
        return bawah;
    }

    private void isiTelusuri(LinearLayout isi) {
        isi.addView(teks("Lokasi", 20, TEKS, true));
        LinearLayout kartu = new LinearLayout(this);
        kartu.setOrientation(LinearLayout.VERTICAL);
        kartu.setBackground(latar(KARTU, 16));
        LinearLayout.LayoutParams kartuP = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        kartuP.topMargin = dp(10);
        isi.addView(kartu, kartuP);

        String[][] lokasi = {
                {"☁", "iCloud Drive"},
                {"▭", "Di HP Saya"},
                {"⬇", "Unduhan"},
                {"🗑", "Baru Dihapus"}
        };
        for (int i = 0; i < lokasi.length; i++) {
            LinearLayout baris = new LinearLayout(this);
            baris.setGravity(Gravity.CENTER_VERTICAL);
            baris.setPadding(dp(16), dp(14), dp(16), dp(14));
            baris.addView(teks(lokasi[i][0], 20, BIRU, false));
            TextView nama = teks("   " + lokasi[i][1], 17, TEKS, false);
            baris.addView(nama, new LinearLayout.LayoutParams(0, -2, 1));
            baris.addView(teks("›", 22, ABU, false));
            baris.setOnClickListener(v -> bukaPemilihFile());
            kartu.addView(baris);
            if (i < lokasi.length - 1) {
                View garis = new View(this);
                garis.setBackgroundColor(GARIS);
                LinearLayout.LayoutParams gp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, dp(1));
                gp.leftMargin = dp(52);
                kartu.addView(garis, gp);
            }
        }

        TextView label = teks("Favorit", 20, TEKS, true);
        label.setPadding(0, dp(26), 0, dp(10));
        isi.addView(label);
        LinearLayout barisFolder = new LinearLayout(this);
        String[] folder = {"Unduhan", "Dokumen", "Foto"};
        for (String f : folder) {
            LinearLayout sel = new LinearLayout(this);
            sel.setOrientation(LinearLayout.VERTICAL);
            sel.setGravity(Gravity.CENTER_HORIZONTAL);
            sel.addView(teks("📁", 52, BIRU, false));
            sel.addView(teks(f, 14, TEKS, false));
            sel.setOnClickListener(v -> bukaPemilihFile());
            barisFolder.addView(sel, new LinearLayout.LayoutParams(0, -2, 1));
        }
        isi.addView(barisFolder);
    }

    private void isiTerbaru(LinearLayout isi) {
        ArrayList<String> daftar = fileTerbaru();
        boolean ada = false;
        for (String s : daftar) {
            Uri uri = Uri.parse(s);
            String nama = namaFile(uri);
            if (!cari.isEmpty() && !nama.toLowerCase().contains(cari)) continue;
            ada = true;
            LinearLayout baris = new LinearLayout(this);
            baris.setGravity(Gravity.CENTER_VERTICAL);
            baris.setPadding(dp(4), dp(12), dp(4), dp(12));
            baris.addView(teks(ikonFile(nama), 34, BIRU, false));
            LinearLayout kiri = new LinearLayout(this);
            kiri.setOrientation(LinearLayout.VERTICAL);
            kiri.setPadding(dp(14), 0, 0, 0);
            kiri.addView(teks(nama, 16, TEKS, false));
            kiri.addView(teks(ukuranFile(uri), 13, ABU, false));
            baris.addView(kiri, new LinearLayout.LayoutParams(0, -2, 1));
            baris.setOnClickListener(v -> bukaDokumen(uri));
            baris.setOnLongClickListener(v -> {
                ArrayList<String> d = fileTerbaru();
                d.remove(s);
                prefs().edit().putString("terbaru",
                        String.join("\n", d)).apply();
                bangun();
                return true;
            });
            isi.addView(baris);
            View garis = new View(this);
            garis.setBackgroundColor(GARIS);
            isi.addView(garis, new LinearLayout.LayoutParams(-1, dp(1)));
        }
        if (!ada) {
            TextView kosong = teks("Tidak Ada File Terbaru", 20, ABU, true);
            kosong.setGravity(Gravity.CENTER);
            kosong.setPadding(0, dp(80), 0, dp(8));
            isi.addView(kosong);
            TextView info = teks("File yang lu buka dari Telusuri "
                    + "bakal muncul di sini.", 15, ABU, false);
            info.setGravity(Gravity.CENTER);
            isi.addView(info);
        }
    }

    private void isiDibagikan(LinearLayout isi) {
        TextView kosong = teks("Tidak Ada File yang Dibagikan", 20, ABU, true);
        kosong.setGravity(Gravity.CENTER);
        kosong.setPadding(0, dp(80), 0, dp(8));
        isi.addView(kosong);
        TextView info = teks("File yang dibagikan orang lain ke lu "
                + "bakal muncul di sini.", 15, ABU, false);
        info.setGravity(Gravity.CENTER);
        isi.addView(info);
    }

    private String ikonFile(String nama) {
        String n = nama.toLowerCase();
        if (n.endsWith(".jpg") || n.endsWith(".png") || n.endsWith(".jpeg"))
            return "🖼";
        if (n.endsWith(".mp4") || n.endsWith(".mov")) return "🎬";
        if (n.endsWith(".mp3") || n.endsWith(".m4a")) return "🎵";
        if (n.endsWith(".pdf")) return "📕";
        if (n.endsWith(".zip")) return "🗜";
        return "📄";
    }

    private void bukaPemilihFile() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION
                | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        try {
            startActivityForResult(intent, REQUEST_FILE);
        } catch (Exception e) {
            Toast.makeText(this, "Pemilih file tidak tersedia",
                    Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode,
                                    Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQUEST_FILE || resultCode != RESULT_OK
                || data == null || data.getData() == null) return;
        Uri uri = data.getData();
        try {
            getContentResolver().takePersistableUriPermission(uri,
                    data.getFlags() & Intent.FLAG_GRANT_READ_URI_PERMISSION);
        } catch (Exception ignored) { }
        ArrayList<String> daftar = fileTerbaru();
        daftar.remove(uri.toString());
        daftar.add(0, uri.toString());
        prefs().edit().putString("terbaru",
                String.join("\n", daftar)).apply();
        tab = 0;
        bangun();
        bukaDokumen(uri);
    }

    private String namaFile(Uri uri) {
        try (Cursor c = getContentResolver().query(uri,
                new String[]{OpenableColumns.DISPLAY_NAME},
                null, null, null)) {
            if (c != null && c.moveToFirst() && c.getString(0) != null) {
                return c.getString(0);
            }
        } catch (Exception ignored) { }
        return "Dokumen";
    }

    private String ukuranFile(Uri uri) {
        try (Cursor c = getContentResolver().query(uri,
                new String[]{OpenableColumns.SIZE}, null, null, null)) {
            if (c != null && c.moveToFirst() && !c.isNull(0)) {
                long b = c.getLong(0);
                if (b < 1024) return b + " B";
                if (b < 1024L * 1024L) return (b / 1024) + " KB";
                return String.format(Locale.getDefault(),
                        "%.1f MB", b / 1048576.0);
            }
        } catch (Exception ignored) { }
        return "";
    }

    private void bukaDokumen(Uri uri) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            String mime = getContentResolver().getType(uri);
            intent.setDataAndType(uri, mime == null ? "*/*" : mime);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this,
                    "Tidak ada aplikasi yang dapat membuka file ini",
                    Toast.LENGTH_LONG).show();
        }
    }
}
