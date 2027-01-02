package com.tama.itama;

import android.Manifest;
import android.app.Activity;
import android.content.ContentValues;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.ImageFormat;
import android.graphics.SurfaceTexture;
import android.graphics.drawable.GradientDrawable;
import android.hardware.camera2.CameraAccessException;
import android.hardware.camera2.CameraCaptureSession;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraDevice;
import android.hardware.camera2.CameraManager;
import android.hardware.camera2.CaptureRequest;
import android.hardware.camera2.TotalCaptureResult;
import android.hardware.camera2.params.StreamConfigurationMap;
import android.media.Image;
import android.media.ImageReader;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.provider.MediaStore;
import android.util.Size;
import android.view.Gravity;
import android.view.Surface;
import android.view.TextureView;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class CameraActivity extends Activity {

    private TextureView pratinjau;
    private ImageView miniFoto;
    private View dalamJepret;
    private LinearLayout panelKontrol;
    private TextView labelAtas, ikonKilat;
    private final List<TextView> tombolMode = new ArrayList<>();
    private String modeSekarang = "FOTO";

    private CameraDevice kamera;
    private CameraCaptureSession sesi;
    private ImageReader pembaca;
    private HandlerThread utas;
    private Handler penangan;
    private String idKamera;
    private boolean depan = false;
    private boolean flashNyala = false;
    private float zoom = 1f;
    private int timerDetik = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        FrameLayout bingkai = new FrameLayout(this);
        bingkai.setBackgroundColor(Color.BLACK);

        // Pratinjau di tengah, atas-bawah hitam seperti iPhone
        pratinjau = new TextureView(this);
        FrameLayout.LayoutParams pratinjauP = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                (int) (getResources().getDisplayMetrics().heightPixels * 0.58f));
        pratinjauP.gravity = Gravity.CENTER;
        pratinjauP.bottomMargin = dp(70);
        bingkai.addView(pratinjau, pratinjauP);

        // Ikon atas tengah: kilat, live, EV, mode malam
        LinearLayout atas = new LinearLayout(this);
        atas.setGravity(Gravity.CENTER);
        atas.setPadding(0, dp(54), 0, 0);
        FrameLayout.LayoutParams atasP = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT);
        atasP.gravity = Gravity.TOP;
        atas.setLayoutParams(atasP);

        ikonKilat = ikonAtas("⚡̸");
        ikonKilat.setOnClickListener(v -> gantiFlash());
        atas.addView(ikonKilat);
        atas.addView(ikonAtas("◎̸"));
        labelAtas = new TextView(this);
        labelAtas.setText("0,0\nEV");
        labelAtas.setTextSize(12);
        labelAtas.setTextColor(Color.WHITE);
        labelAtas.setGravity(Gravity.CENTER);
        labelAtas.setPadding(dp(18), 0, dp(18), 0);
        atas.addView(labelAtas);
        atas.addView(ikonAtas("☾"));
        bingkai.addView(atas);

        // Bagian bawah
        LinearLayout bawah = new LinearLayout(this);
        bawah.setOrientation(LinearLayout.VERTICAL);
        bawah.setPadding(dp(16), 0, dp(16), dp(30));
        FrameLayout.LayoutParams bawahP = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT);
        bawahP.gravity = Gravity.BOTTOM;
        bawah.setLayoutParams(bawahP);

        // Zoom 0,5 dan 1x
        LinearLayout barZoom = new LinearLayout(this);
        barZoom.setGravity(Gravity.CENTER);
        barZoom.addView(tombolZoom("0,5", 0.5f));
        barZoom.addView(tombolZoom("1×", 1f));
        bawah.addView(barZoom);

        // Jepret di tengah, titik enam di kanan
        FrameLayout barJepret = new FrameLayout(this);
        barJepret.setPadding(0, dp(14), 0, dp(16));

        FrameLayout jepret = new FrameLayout(this);
        GradientDrawable cincin = new GradientDrawable();
        cincin.setShape(GradientDrawable.OVAL);
        cincin.setColor(Color.TRANSPARENT);
        cincin.setStroke(dp(3), Color.parseColor("#48484A"));
        jepret.setBackground(cincin);
        dalamJepret = new View(this);
        dalamJepret.setBackground(bulat(Color.WHITE));
        FrameLayout.LayoutParams dalamP =
                new FrameLayout.LayoutParams(dp(64), dp(64));
        dalamP.gravity = Gravity.CENTER;
        jepret.addView(dalamJepret, dalamP);
        jepret.setOnClickListener(v -> pencetJepret());
        FrameLayout.LayoutParams jepretP =
                new FrameLayout.LayoutParams(dp(76), dp(76));
        jepretP.gravity = Gravity.CENTER;
        barJepret.addView(jepret, jepretP);

        TextView titikEnam = kapsulTeks("⠿");
        titikEnam.setOnClickListener(v -> panelKontrol.setVisibility(
                panelKontrol.getVisibility() == View.VISIBLE
                        ? View.GONE : View.VISIBLE));
        FrameLayout.LayoutParams titikP =
                new FrameLayout.LayoutParams(dp(52), dp(52));
        titikP.gravity = Gravity.END | Gravity.CENTER_VERTICAL;
        titikP.rightMargin = dp(10);
        barJepret.addView(titikEnam, titikP);
        bawah.addView(barJepret);

        // Kapsul mode + mini foto + putar kamera
        LinearLayout barMode = new LinearLayout(this);
        barMode.setGravity(Gravity.CENTER_VERTICAL);

        miniFoto = new ImageView(this);
        miniFoto.setScaleType(ImageView.ScaleType.CENTER_CROP);
        miniFoto.setBackground(bulat(Color.parseColor("#2C2C2E")));
        miniFoto.setOnClickListener(v -> startActivity(
                new Intent(this, PhotosActivity.class)));
        barMode.addView(miniFoto,
                new LinearLayout.LayoutParams(dp(48), dp(48)));

        HorizontalScrollView gulirMode = new HorizontalScrollView(this);
        gulirMode.setHorizontalScrollBarEnabled(false);
        LinearLayout kapsulMode = new LinearLayout(this);
        kapsulMode.setGravity(Gravity.CENTER_VERTICAL);
        kapsulMode.setBackground(kapsul(Color.parseColor("#1C1C1E")));
        kapsulMode.setPadding(dp(6), dp(6), dp(6), dp(6));
        String[] mode = {"SELANG WAKTU", "SLO-MO", "VIDEO",
                "FOTO", "POTRET", "PANO"};
        for (String m : mode) {
            TextView t = new TextView(this);
            t.setText(m);
            t.setTextSize(13);
            t.setPadding(dp(16), dp(10), dp(16), dp(10));
            t.setOnClickListener(v -> pilihMode(m));
            tombolMode.add(t);
            kapsulMode.addView(t);
        }
        gulirMode.addView(kapsulMode);
        LinearLayout.LayoutParams gulirP = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        gulirP.setMargins(dp(12), 0, dp(12), 0);
        barMode.addView(gulirMode, gulirP);

        TextView putar = kapsulTeks("⟳");
        putar.setTextSize(24);
        putar.setOnClickListener(v -> {
            depan = !depan;
            tutupKamera();
            bukaKamera();
        });
        barMode.addView(putar,
                new LinearLayout.LayoutParams(dp(52), dp(52)));
        bawah.addView(barMode);
        bingkai.addView(bawah);

        bingkai.addView(buatPanelKontrol());
        pilihMode("FOTO");
        setContentView(bingkai);
    }

    private LinearLayout buatPanelKontrol() {
        panelKontrol = new LinearLayout(this);
        panelKontrol.setOrientation(LinearLayout.VERTICAL);
        panelKontrol.setVisibility(View.GONE);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#E62C2C2E"));
        bg.setCornerRadius(dp(28));
        panelKontrol.setBackground(bg);
        panelKontrol.setPadding(dp(24), dp(18), dp(24), dp(28));
        FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT);
        p.gravity = Gravity.BOTTOM;
        p.setMargins(dp(10), 0, dp(10), dp(10));
        panelKontrol.setLayoutParams(p);

        String[][] isi = {
                {"⚡", "KILAT"}, {"◎", "LIVE"}, {"4:3", "ASPEK"},
                {"◷", "TIMER"}, {"±", "EKSPOSUR"}, {"◍", "FILTER"},
                {"☾", "MODE MALAM"}};
        LinearLayout baris = null;
        for (int i = 0; i < isi.length; i++) {
            if (i % 3 == 0) {
                baris = new LinearLayout(this);
                baris.setGravity(Gravity.CENTER);
                panelKontrol.addView(baris);
            }
            LinearLayout sel = new LinearLayout(this);
            sel.setOrientation(LinearLayout.VERTICAL);
            sel.setGravity(Gravity.CENTER_HORIZONTAL);
            sel.setPadding(dp(18), dp(12), dp(18), dp(12));
            TextView ikon = kapsulTeks(isi[i][0]);
            ikon.setLayoutParams(new LinearLayout.LayoutParams(dp(64), dp(64)));
            sel.addView(ikon);
            TextView nama = new TextView(this);
            nama.setText(isi[i][1]);
            nama.setTextSize(12);
            nama.setTextColor(Color.WHITE);
            nama.setPadding(0, dp(8), 0, 0);
            sel.addView(nama);
            final String pilihan = isi[i][1];
            sel.setOnClickListener(v -> pencetPanel(pilihan));
            baris.addView(sel);
        }
        return panelKontrol;
    }

    private void pencetPanel(String pilihan) {
        switch (pilihan) {
            case "KILAT":
                gantiFlash();
                break;
            case "TIMER":
                timerDetik = timerDetik == 0 ? 3 : timerDetik == 3 ? 10 : 0;
                Toast.makeText(this, timerDetik == 0
                        ? "Timer mati" : "Timer " + timerDetik + " detik",
                        Toast.LENGTH_SHORT).show();
                break;
            default:
                Toast.makeText(this, pilihan + " belum bisa bung",
                        Toast.LENGTH_SHORT).show();
        }
        panelKontrol.setVisibility(View.GONE);
    }

    private void gantiFlash() {
        flashNyala = !flashNyala;
        ikonKilat.setText(flashNyala ? "⚡" : "⚡̸");
        ikonKilat.setTextColor(flashNyala
                ? Color.parseColor("#FFD60A") : Color.WHITE);
        mulaiPratinjau();
    }

    private void pilihMode(String mode) {
        modeSekarang = mode;
        for (TextView t : tombolMode) {
            boolean terpilih = t.getText().equals(mode);
            t.setTextColor(terpilih
                    ? Color.parseColor("#FFD60A") : Color.WHITE);
            t.setBackground(terpilih
                    ? kapsul(Color.parseColor("#3A3A3C")) : null);
        }
        boolean video = mode.equals("VIDEO") || mode.equals("SLO-MO")
                || mode.equals("SELANG WAKTU");
        dalamJepret.setBackground(bulat(video
                ? Color.parseColor("#FF3B30") : Color.WHITE));
        labelAtas.setText(mode.equals("VIDEO") ? "HD\n60"
                : mode.equals("SLO-MO") ? "HD\n240" : "0,0\nEV");
    }

    private void pencetJepret() {
        if (!modeSekarang.equals("FOTO") && !modeSekarang.equals("POTRET")) {
            Toast.makeText(this, modeSekarang + " belum bisa bung",
                    Toast.LENGTH_SHORT).show();
            return;
        }
        if (timerDetik > 0) {
            Toast.makeText(this, "Motret dalam " + timerDetik + " detik",
                    Toast.LENGTH_SHORT).show();
            new Handler().postDelayed(this::motret, timerDetik * 1000L);
        } else {
            motret();
        }
    }

    private TextView ikonAtas(String isi) {
        TextView t = new TextView(this);
        t.setText(isi);
        t.setTextSize(19);
        t.setTextColor(Color.WHITE);
        t.setGravity(Gravity.CENTER);
        t.setPadding(dp(18), 0, dp(18), 0);
        return t;
    }

    private TextView kapsulTeks(String isi) {
        TextView t = new TextView(this);
        t.setText(isi);
        t.setTextSize(20);
        t.setTextColor(Color.WHITE);
        t.setGravity(Gravity.CENTER);
        t.setBackground(bulat(Color.parseColor("#2C2C2E")));
        return t;
    }

    private TextView tombolZoom(String isi, float nilai) {
        TextView t = new TextView(this);
        t.setText(isi);
        t.setTextSize(13);
        t.setGravity(Gravity.CENTER);
        t.setTextColor(nilai == 1f
                ? Color.parseColor("#FFD60A") : Color.WHITE);
        if (nilai == 1f) t.setBackground(bulat(Color.parseColor("#2C2C2E")));
        LinearLayout.LayoutParams p =
                new LinearLayout.LayoutParams(dp(40), dp(40));
        p.setMargins(dp(4), 0, dp(4), 0);
        t.setLayoutParams(p);
        t.setOnClickListener(v -> {
            zoom = Math.max(1f, nilai);
            if (nilai < 1f) Toast.makeText(this,
                    "Lensa 0,5 nggak ada di HP ini bung",
                    Toast.LENGTH_SHORT).show();
            mulaiPratinjau();
        });
        return t;
    }

    private GradientDrawable bulat(int warna) {
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(warna);
        return bg;
    }

    private GradientDrawable kapsul(int warna) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(warna);
        bg.setCornerRadius(dp(100));
        return bg;
    }

    @Override
    protected void onResume() {
        super.onResume();
        utas = new HandlerThread("kamera");
        utas.start();
        penangan = new Handler(utas.getLooper());
        if (checkSelfPermission(Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.CAMERA}, 7);
        } else if (pratinjau.isAvailable()) {
            bukaKamera();
        } else {
            pratinjau.setSurfaceTextureListener(
                    new TextureView.SurfaceTextureListener() {
                        public void onSurfaceTextureAvailable(
                                SurfaceTexture s, int w, int h) { bukaKamera(); }
                        public void onSurfaceTextureSizeChanged(
                                SurfaceTexture s, int w, int h) {}
                        public boolean onSurfaceTextureDestroyed(
                                SurfaceTexture s) { return true; }
                        public void onSurfaceTextureUpdated(SurfaceTexture s) {}
                    });
        }
    }

    @Override
    public void onRequestPermissionsResult(int kode, String[] izin,
                                           int[] hasil) {
        if (kode == 7 && hasil.length > 0
                && hasil[0] == PackageManager.PERMISSION_GRANTED) bukaKamera();
    }

    @Override
    protected void onPause() {
        tutupKamera();
        if (utas != null) utas.quitSafely();
        super.onPause();
    }

    private void bukaKamera() {
        try {
            CameraManager manajer =
                    (CameraManager) getSystemService(CAMERA_SERVICE);
            for (String id : manajer.getCameraIdList()) {
                CameraCharacteristics sifat =
                        manajer.getCameraCharacteristics(id);
                boolean iniDepan = sifat.get(CameraCharacteristics.LENS_FACING)
                        == CameraCharacteristics.LENS_FACING_FRONT;
                if (iniDepan == depan) {
                    idKamera = id;
                    StreamConfigurationMap peta = sifat.get(
                            CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP);
                    Size terbesar = Collections.max(
                            Arrays.asList(peta.getOutputSizes(ImageFormat.JPEG)),
                            (a, b) -> Long.compare(
                                    (long) a.getWidth() * a.getHeight(),
                                    (long) b.getWidth() * b.getHeight()));
                    pembaca = ImageReader.newInstance(terbesar.getWidth(),
                            terbesar.getHeight(), ImageFormat.JPEG, 2);
                    pembaca.setOnImageAvailableListener(
                            r -> simpanFoto(r.acquireLatestImage()), penangan);
                    break;
                }
            }
            if (checkSelfPermission(Manifest.permission.CAMERA)
                    != PackageManager.PERMISSION_GRANTED) return;
            manajer.openCamera(idKamera, new CameraDevice.StateCallback() {
                public void onOpened(CameraDevice k) {
                    kamera = k;
                    mulaiPratinjau();
                }
                public void onDisconnected(CameraDevice k) { k.close(); }
                public void onError(CameraDevice k, int e) { k.close(); }
            }, penangan);
        } catch (Exception e) {
            Toast.makeText(this, "Kamera nggak kebuka bung",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void mulaiPratinjau() {
        if (kamera == null || !pratinjau.isAvailable()) return;
        try {
            SurfaceTexture tekstur = pratinjau.getSurfaceTexture();
            tekstur.setDefaultBufferSize(1080, 1440);
            Surface permukaan = new Surface(tekstur);
            kamera.createCaptureSession(
                    Arrays.asList(permukaan, pembaca.getSurface()),
                    new CameraCaptureSession.StateCallback() {
                        public void onConfigured(CameraCaptureSession s) {
                            sesi = s;
                            try {
                                CaptureRequest.Builder b = kamera
                                        .createCaptureRequest(
                                                CameraDevice.TEMPLATE_PREVIEW);
                                b.addTarget(permukaan);
                                aturZoomFlash(b);
                                sesi.setRepeatingRequest(b.build(), null, penangan);
                            } catch (CameraAccessException e) { /* abaikan */ }
                        }
                        public void onConfigureFailed(CameraCaptureSession s) {}
                    }, penangan);
        } catch (Exception e) { /* abaikan */ }
    }

    private void aturZoomFlash(CaptureRequest.Builder b) {
        try {
            CameraManager manajer =
                    (CameraManager) getSystemService(CAMERA_SERVICE);
            android.graphics.Rect sensor = manajer
                    .getCameraCharacteristics(idKamera)
                    .get(CameraCharacteristics.SENSOR_INFO_ACTIVE_ARRAY_SIZE);
            if (sensor != null && zoom > 1f) {
                int lebar = (int) (sensor.width() / zoom);
                int tinggi = (int) (sensor.height() / zoom);
                b.set(CaptureRequest.SCALER_CROP_REGION,
                        new android.graphics.Rect(
                                (sensor.width() - lebar) / 2,
                                (sensor.height() - tinggi) / 2,
                                (sensor.width() + lebar) / 2,
                                (sensor.height() + tinggi) / 2));
            }
            b.set(CaptureRequest.FLASH_MODE, flashNyala
                    ? CaptureRequest.FLASH_MODE_TORCH
                    : CaptureRequest.FLASH_MODE_OFF);
            b.set(CaptureRequest.CONTROL_AF_MODE,
                    CaptureRequest.CONTROL_AF_MODE_CONTINUOUS_PICTURE);
        } catch (Exception e) { /* abaikan */ }
    }

    private void motret() {
        if (kamera == null || sesi == null) return;
        try {
            CaptureRequest.Builder b = kamera.createCaptureRequest(
                    CameraDevice.TEMPLATE_STILL_CAPTURE);
            b.addTarget(pembaca.getSurface());
            aturZoomFlash(b);
            b.set(CaptureRequest.JPEG_ORIENTATION, depan ? 270 : 90);
            sesi.capture(b.build(),
                    new CameraCaptureSession.CaptureCallback() {
                        public void onCaptureCompleted(CameraCaptureSession s,
                                CaptureRequest r, TotalCaptureResult hasil) {
                            mulaiPratinjau();
                        }
                    }, penangan);
        } catch (Exception e) { /* abaikan */ }
    }

    private void simpanFoto(Image gambar) {
        if (gambar == null) return;
        try {
            ByteBuffer penyangga = gambar.getPlanes()[0].getBuffer();
            byte[] data = new byte[penyangga.remaining()];
            penyangga.get(data);
            ContentValues nilai = new ContentValues();
            nilai.put(MediaStore.Images.Media.DISPLAY_NAME,
                    "iTama_" + System.currentTimeMillis() + ".jpg");
            nilai.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
            Uri uri = getContentResolver().insert(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI, nilai);
            if (uri != null) {
                OutputStream keluar = getContentResolver().openOutputStream(uri);
                keluar.write(data);
                keluar.close();
                runOnUiThread(() -> {
                    miniFoto.setImageURI(null);
                    miniFoto.setImageURI(uri);
                });
            }
        } catch (Exception e) { /* abaikan */ }
        gambar.close();
    }

    private void tutupKamera() {
        if (sesi != null) { sesi.close(); sesi = null; }
        if (kamera != null) { kamera.close(); kamera = null; }
        if (pembaca != null) { pembaca.close(); pembaca = null; }
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
