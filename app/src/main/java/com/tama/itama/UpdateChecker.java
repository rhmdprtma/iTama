package com.tama.itama;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class UpdateChecker {

    // Nomor versi yang lagi dipake aplikasi ini.
    // Nanti tiap ngeluarin pembaruan, angka ini dinaikin,
    // barengan sama tag_name di build.yml.
    private static final String VERSI_SEKARANG = "v1.5.0";

    private static final String ALAMAT =
            "https://api.github.com/repos/rhmdprtma/iTama/releases/latest";

    // true hanya kalau rilis di GitHub benar-benar lebih tinggi.
    static boolean lebihBaru(String rilis, String sekarang) {
        String[] a = rilis.replaceAll("[^0-9.]", "").split("\\.");
        String[] b = sekarang.replaceAll("[^0-9.]", "").split("\\.");
        for (int i = 0; i < Math.max(a.length, b.length); i++) {
            int x = i < a.length && !a[i].isEmpty() ? Integer.parseInt(a[i]) : 0;
            int y = i < b.length && !b[i].isEmpty() ? Integer.parseInt(b[i]) : 0;
            if (x != y) return x > y;
        }
        return false;
    }

    public static void cek(Activity activity) {
        new Thread(() -> {
            try {
                HttpURLConnection sambungan =
                        (HttpURLConnection) new URL(ALAMAT).openConnection();
                sambungan.setRequestProperty("Accept",
                        "application/vnd.github+json");
                sambungan.setConnectTimeout(8000);
                sambungan.setReadTimeout(8000);

                if (sambungan.getResponseCode() != 200) return;

                BufferedReader baca = new BufferedReader(
                        new InputStreamReader(sambungan.getInputStream()));
                StringBuilder isi = new StringBuilder();
                String baris;
                while ((baris = baca.readLine()) != null) {
                    isi.append(baris);
                }
                baca.close();

                JSONObject rilis = new JSONObject(isi.toString());
                String versiBaru = rilis.optString("tag_name", "");

                if (versiBaru.isEmpty()
                        || !lebihBaru(versiBaru, VERSI_SEKARANG)) {
                    return;
                }

                String tautan = rilis.optString("html_url", "");
                JSONArray berkas = rilis.optJSONArray("assets");
                if (berkas != null) {
                    for (int i = 0; i < berkas.length(); i++) {
                        JSONObject b = berkas.getJSONObject(i);
                        if (b.optString("name", "").endsWith(".apk")) {
                            tautan = b.optString(
                                    "browser_download_url", tautan);
                            break;
                        }
                    }
                }

                final String tautanAkhir = tautan;
                activity.runOnUiThread(() -> {
                    if (activity.isFinishing()) return;
                    new AlertDialog.Builder(activity)
                            .setTitle("Pembaruan Tersedia")
                            .setMessage("iTama " + versiBaru
                                    + " udah keluar bung. "
                                    + "Lu masih pake " + VERSI_SEKARANG + ".")
                            .setPositiveButton("Unduh", (d, w) -> {
                                activity.startActivity(new Intent(
                                        Intent.ACTION_VIEW,
                                        Uri.parse(tautanAkhir)));
                            })
                            .setNegativeButton("Nanti", null)
                            .show();
                });
            } catch (Exception e) {
                // Nggak ada internet atau GitHub lagi sibuk,
                // diam aja, jangan ganggu orang.
            }
        }).start();
    }
}
