package com.tama.itama;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.net.Uri;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class UpdateChecker {

    private static final String ALAMAT =
            "https://api.github.com/repos/rhmdprtma/iTama/releases/latest";

    // Versi dibaca dari aplikasi sendiri, bukan ditulis tangan.
    // Jadi cukup naikin versionName di build.yml aja.
    private static String versiSekarang(Activity activity) {
        try {
            PackageInfo info = activity.getPackageManager()
                    .getPackageInfo(activity.getPackageName(), 0);
            return "v" + info.versionName;
        } catch (Exception e) {
            return "v0";
        }
    }

    // true hanya kalau rilis di GitHub benar-benar lebih tinggi.
    static boolean lebihBaru(String rilis, String sekarang) {
        String[] a = rilis.replaceAll("[^0-9.]", "").split("\\.");
        String[] b = sekarang.replaceAll("[^0-9.]", "").split("\\.");
        for (int i = 0; i < Math.max(a.length, b.length); i++) {
            int x = i < a.length && !a[i].isEmpty()
                    ? Integer.parseInt(a[i]) : 0;
            int y = i < b.length && !b[i].isEmpty()
                    ? Integer.parseInt(b[i]) : 0;
            if (x != y) return x > y;
        }
        return false;
    }

    public static void cek(Activity activity) {
        cek(activity, false);
    }

    // paksa = true kalau user pencet sendiri dari Pengaturan,
    // jadi tetap dikasih tau walau udah paling baru.
    public static void cek(Activity activity, boolean paksa) {
        new Thread(() -> {
            try {
                HttpURLConnection sambungan =
                        (HttpURLConnection) new URL(ALAMAT).openConnection();
                sambungan.setRequestProperty("Accept",
                        "application/vnd.github+json");
                sambungan.setConnectTimeout(8000);
                sambungan.setReadTimeout(8000);

                if (sambungan.getResponseCode() != 200) {
                    if (paksa) kabari(activity,
                            "Nggak bisa ngecek pembaruan bung");
                    return;
                }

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
                String sekarang = versiSekarang(activity);

                if (versiBaru.isEmpty()
                        || !lebihBaru(versiBaru, sekarang)) {
                    if (paksa) {
                        activity.runOnUiThread(() -> {
                            if (activity.isFinishing()) return;
                            new AlertDialog.Builder(activity)
                                    .setTitle("iTama " + sekarang)
                                    .setMessage("iTama lu udah paling baru bung.")
                                    .setPositiveButton("OK", null)
                                    .show();
                        });
                    }
                    return;
                }

                // Jangan ganggu berulang-ulang buat versi yang sama.
                // Kalau user pencet Nanti, tunggu versi berikutnya.
                SharedPreferences prefs = activity.getSharedPreferences(
                        "itama", Activity.MODE_PRIVATE);
                if (!paksa && versiBaru.equals(
                        prefs.getString("update_ditunda", ""))) {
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

                String catatan = rilis.optString("body", "").trim();
                if (catatan.length() > 400) {
                    catatan = catatan.substring(0, 400) + "...";
                }

                final String tautanAkhir = tautan;
                final String pesan = "iTama " + versiBaru
                        + " udah keluar bung. Lu masih pake "
                        + sekarang + "."
                        + (catatan.isEmpty() ? "" : "\n\n" + catatan);

                activity.runOnUiThread(() -> {
                    if (activity.isFinishing()) return;
                    new AlertDialog.Builder(activity)
                            .setTitle("Pembaruan Perangkat Lunak")
                            .setMessage(pesan)
                            .setPositiveButton("Unduh dan Pasang", (d, w) -> {
                                activity.startActivity(new Intent(
                                        Intent.ACTION_VIEW,
                                        Uri.parse(tautanAkhir)));
                            })
                            .setNegativeButton("Nanti", (d, w) ->
                                    prefs.edit().putString(
                                            "update_ditunda", versiBaru)
                                            .apply())
                            .show();
                });
            } catch (Exception e) {
                if (paksa) kabari(activity,
                        "Nggak ada internet bung");
            }
        }).start();
    }

    private static void kabari(Activity activity, String pesan) {
        activity.runOnUiThread(() -> {
            if (!activity.isFinishing()) {
                Toast.makeText(activity, pesan, Toast.LENGTH_SHORT).show();
            }
        });
    }
}
