package com.tama.itama;

import android.graphics.*;
import android.graphics.drawable.Drawable;

/** Ikon kecil baris Pengaturan, digambar pada kanvas 100x100. */
class IkonBaris extends Drawable {
    private final String nama;
    private final int warna;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

    IkonBaris(String nama, int warna) { this.nama = nama; this.warna = warna; }

    private void isi() { p.setStyle(Paint.Style.FILL); p.setColor(Color.WHITE); }
    private void garis() {
        p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(7);
        p.setStrokeCap(Paint.Cap.ROUND); p.setStrokeJoin(Paint.Join.ROUND); p.setColor(Color.WHITE);
    }

    @Override public void draw(Canvas c) {
        c.save();
        c.translate(getBounds().left, getBounds().top);
        c.scale(getBounds().width() / 100f, getBounds().height() / 100f);
        p.setStyle(Paint.Style.FILL); p.setColor(warna);
        c.drawRoundRect(0, 0, 100, 100, 24, 24, p);
        Path h = new Path();
        switch (nama) {
            case "Mode Pesawat":
                isi(); h.moveTo(50, 16); h.lineTo(56, 42); h.lineTo(84, 58); h.lineTo(56, 56);
                h.lineTo(54, 72); h.lineTo(64, 82); h.lineTo(36, 82); h.lineTo(46, 72);
                h.lineTo(44, 56); h.lineTo(16, 58); h.lineTo(44, 42); h.close(); c.drawPath(h, p);
                break;
            case "Wi-Fi":
                garis(); c.drawArc(16, 28, 84, 96, 225, 90, false, p);
                c.drawArc(31, 45, 69, 83, 225, 90, false, p);
                isi(); c.drawCircle(50, 72, 6, p);
                break;
            case "Bluetooth":
                garis(); h.moveTo(34, 34); h.lineTo(66, 66); h.lineTo(50, 82); h.lineTo(50, 18);
                h.lineTo(66, 34); h.lineTo(34, 66); c.drawPath(h, p);
                break;
            case "Seluler":
                isi();
                for (int i = 0; i < 4; i++) c.drawRoundRect(20 + i * 17, 64 - i * 13, 30 + i * 17, 78, 3, 3, p);
                break;
            case "Pemberitahuan":
                isi(); h.moveTo(22, 70); h.quadTo(34, 62, 32, 42); h.cubicTo(34, 14, 66, 14, 68, 42);
                h.quadTo(66, 62, 78, 70); h.close(); c.drawPath(h, p); c.drawCircle(50, 78, 7, p);
                break;
            case "Bunyi & Haptik":
                isi(); h.moveTo(18, 40); h.lineTo(32, 40); h.lineTo(52, 22); h.lineTo(52, 78);
                h.lineTo(32, 60); h.lineTo(18, 60); h.close(); c.drawPath(h, p);
                garis(); c.drawArc(38, 30, 78, 70, -45, 90, false, p);
                break;
            case "Fokus":
                isi(); c.drawCircle(50, 50, 30, p); p.setColor(warna); c.drawCircle(64, 38, 25, p);
                break;
            case "Tampilan & Kecerahan":
                isi(); c.drawCircle(50, 50, 15, p); garis();
                for (int i = 0; i < 8; i++) { c.drawLine(50, 16, 50, 24, p); c.rotate(45, 50, 50); }
                break;
            case "Wallpaper": case "Nama Aplikasi": case "Tampilkan Lagi Aplikasi":
                garis();
                for (int i = 0; i < 4; i++) {
                    float x = 22 + i % 2 * 32, y = 22 + i / 2 * 32;
                    c.drawRoundRect(x, y, x + 24, y + 24, 7, 7, p);
                }
                break;
            case "Mode iPhone":
                garis(); c.drawRoundRect(30, 14, 70, 86, 12, 12, p); c.drawLine(44, 24, 56, 24, p);
                break;
            case "Baterai":
                garis(); c.drawRoundRect(16, 34, 76, 66, 9, 9, p); c.drawLine(85, 44, 85, 56, p);
                isi(); c.drawRoundRect(25, 43, 60, 57, 4, 4, p);
                break;
            case "Privasi & Keamanan":
                garis(); c.drawArc(34, 18, 66, 62, 180, 180, false, p);
                isi(); c.drawRoundRect(26, 40, 74, 80, 8, 8, p);
                break;
            default:
                garis(); c.drawCircle(50, 50, 30, p); c.drawCircle(50, 50, 9, p);
        }
        c.restore();
    }

    @Override public void setAlpha(int a) { p.setAlpha(a); }
    @Override public void setColorFilter(ColorFilter f) { p.setColorFilter(f); }
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}
