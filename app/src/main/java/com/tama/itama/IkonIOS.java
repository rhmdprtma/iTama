package com.tama.itama;

import android.graphics.*;
import android.graphics.drawable.*;

/** Ikon asli iTama bergaya iOS, digambar pada kanvas 100x100. */
class IkonIOS extends Drawable {
    private final String nama;
    private final Drawable asli;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

    IkonIOS(String nama) { this.nama = nama; this.asli = null; }
    IkonIOS(Drawable asli) { this.nama = ""; this.asli = asli; }

    private static Path squircle() {
        Path s = new Path();
        s.moveTo(50, 0);
        s.cubicTo(90, 0, 100, 10, 100, 50);
        s.cubicTo(100, 90, 90, 100, 50, 100);
        s.cubicTo(10, 100, 0, 90, 0, 50);
        s.cubicTo(0, 10, 10, 0, 50, 0);
        return s;
    }

    private void isi(int warna) { p.setStyle(Paint.Style.FILL); p.setColor(warna); }
    private void garis(int warna, float tebal) {
        p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(tebal);
        p.setStrokeCap(Paint.Cap.ROUND); p.setColor(warna);
    }

    @Override public void draw(Canvas c) {
        Rect b = getBounds();
        c.save();
        c.translate(b.left, b.top);
        c.scale(b.width() / 100f, b.height() / 100f);
        c.clipPath(squircle());
        if (asli instanceof AdaptiveIconDrawable) {
            AdaptiveIconDrawable a = (AdaptiveIconDrawable) asli;
            for (Drawable d : new Drawable[]{a.getBackground(), a.getForeground()}) {
                if (d == null) continue;
                d.setBounds(-25, -25, 125, 125);
                d.draw(c);
            }
        } else if (asli != null) {
            c.drawColor(Color.WHITE);
            asli.setBounds(10, 10, 90, 90);
            asli.draw(c);
        } else {
            gambar(c);
        }
        c.restore();
    }

    private void gambar(Canvas c) {
        int atas, bawah, w = Color.WHITE;
        switch (nama) {
            case "Telepon": case "Pesan": atas = 0xFF6BF27A; bawah = 0xFF0DBD2E; break;
            case "Musik": atas = 0xFFFF6A7A; bawah = 0xFFF5213F; break;
            case "Toko": case "Safari": case "Mail": case "Cuaca": case "File":
                atas = 0xFF35C8FF; bawah = 0xFF0A66F0; break;
            case "Catatan": atas = 0xFFFFD83D; bawah = 0xFFFFB800; break;
            case "Peta": atas = 0xFF8EE08A; bawah = 0xFF2F9E62; break;
            case "Pengaturan": atas = 0xFFB9BDC4; bawah = 0xFF6D717A; break;
            case "Kamera": atas = 0xFFE4E6EA; bawah = 0xFF9EA2AA; break;
            case "Jam": case "Kalkulator": atas = 0xFF3A3A3E; bawah = 0xFF101012; break;
            default: atas = 0xFFFFFFFF; bawah = 0xFFEDEDF2;
        }
        p.setShader(new LinearGradient(0, 0, 0, 100, atas, bawah, Shader.TileMode.CLAMP));
        isi(w);
        c.drawRect(0, 0, 100, 100, p);
        p.setShader(null);
        Path h = new Path();
        switch (nama) {
            case "Toko":
                isi(w); c.drawRoundRect(24, 38, 76, 80, 8, 8, p);
                garis(w, 6); c.drawArc(37, 20, 63, 56, 180, 180, false, p);
                break;
            case "Folder":
                isi(0xFFB8C0D0); c.drawRect(0, 0, 100, 100, p);
                for (int i = 0; i < 9; i++) {
                    isi(new int[]{0xFF34C759, 0xFF0A84FF, 0xFFFF9F0A}[(i + i / 3) % 3]);
                    float x = 14 + i % 3 * 26, y = 14 + i / 3 * 26;
                    c.drawRoundRect(x, y, x + 20, y + 20, 6, 6, p);
                }
                break;
            case "Telepon":
                garis(w, 13);
                h.moveTo(31, 28); h.cubicTo(30, 52, 50, 72, 73, 70);
                c.drawPath(h, p);
                break;
            case "Pesan":
                isi(w); c.drawOval(20, 22, 80, 72, p);
                h.moveTo(30, 60); h.lineTo(24, 80); h.lineTo(46, 70); h.close();
                c.drawPath(h, p);
                break;
            case "Musik":
                isi(w); c.drawOval(26, 62, 46, 78, p); c.drawOval(56, 54, 76, 70, p);
                garis(w, 6); c.drawLine(43, 69, 43, 31, p); c.drawLine(73, 61, 73, 23, p);
                c.drawLine(43, 31, 73, 23, p);
                break;
            case "Safari":
                garis(w, 5); c.drawCircle(50, 50, 30, p); c.drawOval(36, 20, 64, 80, p);
                c.drawLine(20, 50, 80, 50, p);
                break;
            case "Mail":
                garis(w, 5); c.drawRoundRect(18, 30, 82, 70, 6, 6, p);
                h.moveTo(21, 34); h.lineTo(50, 54); h.lineTo(79, 34); c.drawPath(h, p);
                break;
            case "Pengaturan":
                garis(w, 9); c.drawCircle(50, 50, 21, p);
                for (int i = 0; i < 8; i++) {
                    c.drawLine(50, 18, 50, 27, p); c.rotate(45, 50, 50);
                }
                break;
            case "Kamera":
                isi(0xFF2C2C2E); c.drawRoundRect(18, 32, 82, 74, 8, 8, p);
                c.drawRoundRect(36, 24, 64, 40, 5, 5, p);
                garis(w, 5); c.drawCircle(50, 53, 13, p);
                break;
            case "Foto":
                isi(0xFFFF9F0A); c.drawCircle(68, 32, 10, p);
                isi(0xFF30B0C7); h.moveTo(10, 80); h.lineTo(40, 40); h.lineTo(70, 80); h.close();
                c.drawPath(h, p);
                break;
            case "Jam":
                isi(w); c.drawCircle(50, 50, 38, p);
                garis(Color.BLACK, 5); c.drawLine(50, 50, 50, 24, p); c.drawLine(50, 50, 68, 58, p);
                break;
            case "Cuaca":
                isi(0xFFFFD60A); c.drawCircle(40, 40, 19, p);
                isi(w); c.drawRoundRect(34, 52, 82, 74, 11, 11, p); c.drawCircle(58, 53, 14, p);
                break;
            case "Kalkulator":
                for (int i = 0; i < 9; i++) {
                    isi(i % 3 == 2 ? 0xFFFF9F0A : 0xFFA5A5AA);
                    c.drawCircle(28 + i % 3 * 22, 28 + i / 3 * 22, 8, p);
                }
                break;
            case "Peta":
                garis(w, 11); c.drawLine(10, 72, 90, 40, p); c.drawLine(38, 8, 58, 92, p);
                isi(0xFFFF453A); c.drawCircle(68, 30, 11, p);
                break;
            case "Kesehatan":
                isi(0xFFFF2D55);
                h.moveTo(50, 76); h.cubicTo(10, 48, 24, 20, 50, 38);
                h.cubicTo(76, 20, 90, 48, 50, 76); c.drawPath(h, p);
                break;
            case "File":
                isi(w); c.drawRoundRect(18, 28, 50, 46, 6, 6, p);
                c.drawRoundRect(18, 36, 82, 74, 7, 7, p);
                break;
            case "Kalender":
                isi(0xFFFF453A); p.setTextAlign(Paint.Align.CENTER); p.setTextSize(19);
                java.util.Date kini = new java.util.Date();
                java.util.Locale id = new java.util.Locale("id", "ID");
                c.drawText(new java.text.SimpleDateFormat("EEE", id).format(kini), 50, 29, p);
                isi(Color.BLACK); p.setTextSize(50);
                c.drawText(new java.text.SimpleDateFormat("d", id).format(kini), 50, 78, p);
                break;
            default: // Catatan, Pengingat
                for (int y = 32; y <= 72; y += 20) {
                    isi(nama.equals("Pengingat") ? 0xFF0A84FF : w); c.drawCircle(25, y, 5, p);
                    garis(0xFF8E8E93, 4); c.drawLine(40, y, 80, y, p);
                }
        }
    }

    @Override public void setAlpha(int a) { p.setAlpha(a); }
    @Override public void setColorFilter(ColorFilter f) { p.setColorFilter(f); }
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}
