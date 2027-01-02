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
        p.setStrokeCap(Paint.Cap.ROUND); p.setStrokeJoin(Paint.Join.ROUND);
        p.setColor(warna);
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

    private void latar(Canvas c, int atas, int bawah) {
        p.setShader(new LinearGradient(0, 0, 0, 100, atas, bawah,
                Shader.TileMode.CLAMP));
        isi(Color.WHITE);
        c.drawRect(0, 0, 100, 100, p);
        p.setShader(null);
    }

    private void gambar(Canvas c) {
        int w = Color.WHITE;
        Path h = new Path();
        switch (nama) {
            case "Telepon":
                latar(c, 0xFF6BF27A, 0xFF0DBD2E);
                isi(w);
                h.moveTo(30, 18); h.lineTo(43, 18); h.lineTo(51, 37);
                h.lineTo(42, 46); h.cubicTo(48, 57, 58, 64, 68, 68);
                h.lineTo(76, 59); h.lineTo(84, 67); h.lineTo(82, 82);
                h.cubicTo(50, 82, 20, 50, 30, 18); h.close();
                c.drawPath(h, p);
                break;
            case "Pesan":
                latar(c, 0xFF6BF27A, 0xFF0DBD2E);
                isi(w); c.drawOval(18, 20, 82, 72, p);
                h.moveTo(30, 62); h.lineTo(24, 82); h.lineTo(48, 70);
                h.close(); c.drawPath(h, p);
                break;
            case "Safari":
                latar(c, 0xFFFFFFFF, 0xFFEDEDF2);
                garis(0xFF0A84FF, 3.5f); c.drawCircle(50, 50, 36, p);
                isi(0xFFFF3B30);
                h.moveTo(50, 50); h.lineTo(72, 28); h.lineTo(58, 58);
                h.close(); c.drawPath(h, p);
                isi(0xFFD1D1D6);
                h.reset(); h.moveTo(50, 50); h.lineTo(28, 72);
                h.lineTo(42, 42); h.close(); c.drawPath(h, p);
                break;
            case "Mail":
                latar(c, 0xFF35C8FF, 0xFF0A66F0);
                isi(w); c.drawRoundRect(16, 30, 84, 72, 8, 8, p);
                garis(0xFF0A66F0, 4);
                h.moveTo(20, 36); h.lineTo(50, 56); h.lineTo(80, 36);
                c.drawPath(h, p);
                break;
            case "Musik":
                latar(c, 0xFFFF6A7A, 0xFFF5213F);
                isi(w); c.drawOval(24, 62, 46, 80, p);
                c.drawOval(56, 54, 78, 72, p);
                c.drawRect(42, 26, 48, 71, p);
                c.drawRect(74, 18, 80, 63, p);
                h.moveTo(42, 26); h.lineTo(80, 18); h.lineTo(80, 32);
                h.lineTo(42, 40); h.close(); c.drawPath(h, p);
                break;
            case "Foto":
                latar(c, 0xFFFFFFFF, 0xFFEDEDF2);
                int[] bunga = {0xFFFF9500, 0xFFFFCC00, 0xFF34C759,
                        0xFF00C7BE, 0xFF007AFF, 0xFFAF52DE,
                        0xFFFF2D55, 0xFFFF6482};
                for (int i = 0; i < 8; i++) {
                    c.save(); c.rotate(i * 45, 50, 50);
                    isi(bunga[i]); p.setAlpha(210);
                    c.drawOval(40, 12, 60, 48, p);
                    c.restore();
                }
                p.setAlpha(255);
                break;
            case "Kamera":
                latar(c, 0xFFE4E6EA, 0xFF9EA2AA);
                isi(0xFF2C2C2E);
                c.drawRoundRect(14, 32, 86, 76, 10, 10, p);
                c.drawRoundRect(36, 22, 64, 36, 5, 5, p);
                isi(0xFF48484A); c.drawCircle(50, 54, 15, p);
                isi(0xFF1C1C1E); c.drawCircle(50, 54, 9, p);
                isi(w); c.drawCircle(75, 42, 3.5f, p);
                break;
            case "Pengaturan":
                latar(c, 0xFFD1D1D6, 0xFF8E8E93);
                isi(0xFF48484A);
                for (int i = 0; i < 8; i++) {
                    c.save(); c.rotate(i * 45, 50, 50);
                    c.drawRoundRect(42, 10, 58, 30, 5, 5, p);
                    c.restore();
                }
                c.drawCircle(50, 50, 28, p);
                isi(0xFF8E8E93); c.drawCircle(50, 50, 13, p);
                break;
            case "Jam":
                latar(c, 0xFF1C1C1E, 0xFF000000);
                isi(w); c.drawCircle(50, 50, 40, p);
                garis(Color.BLACK, 5);
                c.drawLine(50, 50, 50, 22, p);
                garis(0xFFFF9F0A, 5);
                c.drawLine(50, 50, 70, 60, p);
                isi(0xFFFF9F0A); c.drawCircle(50, 50, 4, p);
                break;
            case "Kalender":
                latar(c, 0xFFFFFFFF, 0xFFEDEDF2);
                java.util.Date kini = new java.util.Date();
                java.util.Locale id = new java.util.Locale("id", "ID");
                isi(0xFFFF3B30);
                p.setTextAlign(Paint.Align.CENTER);
                p.setTypeface(Typeface.DEFAULT_BOLD);
                p.setTextSize(20);
                c.drawText(new java.text.SimpleDateFormat("EEE", id)
                        .format(kini).toUpperCase(), 50, 32, p);
                isi(Color.BLACK); p.setTextSize(54);
                p.setTypeface(Typeface.create("sans-serif-light",
                        Typeface.NORMAL));
                c.drawText(new java.text.SimpleDateFormat("d", id)
                        .format(kini), 50, 84, p);
                break;
            case "Cuaca":
                latar(c, 0xFF35C8FF, 0xFF0A66F0);
                isi(0xFFFFD60A); c.drawCircle(38, 38, 17, p);
                isi(w); c.drawCircle(44, 64, 16, p);
                c.drawCircle(64, 64, 18, p);
                c.drawRoundRect(28, 60, 82, 82, 11, 11, p);
                break;
            case "Catatan":
                latar(c, 0xFFFFFFFF, 0xFFEDEDF2);
                isi(0xFFFFD60A); c.drawRect(0, 0, 100, 34, p);
                garis(0xFFD1D1D6, 4);
                c.drawLine(22, 52, 78, 52, p);
                c.drawLine(22, 68, 78, 68, p);
                c.drawLine(22, 84, 58, 84, p);
                break;
            case "Pengingat":
                latar(c, 0xFFFFFFFF, 0xFFEDEDF2);
                int[] titik = {0xFFFF9500, 0xFF0A84FF, 0xFF34C759};
                for (int i = 0; i < 3; i++) {
                    isi(titik[i]);
                    c.drawCircle(26, 30 + i * 20, 8, p);
                    isi(0xFFD1D1D6);
                    c.drawRoundRect(42, 26 + i * 20, 82, 34 + i * 20, 4, 4, p);
                }
                break;
            case "Peta":
                latar(c, 0xFFB7E4A8, 0xFF7ED491);
                isi(0xFFFFE9A8);
                h.moveTo(34, 0); h.lineTo(58, 0); h.lineTo(76, 100);
                h.lineTo(48, 100); h.close(); c.drawPath(h, p);
                garis(w, 6); c.drawLine(0, 66, 100, 44, p);
                isi(0xFF0A84FF); c.drawCircle(68, 32, 13, p);
                isi(w); c.drawCircle(68, 32, 6, p);
                break;
            case "Kesehatan":
                latar(c, 0xFFFFFFFF, 0xFFEDEDF2);
                isi(0xFFFF2D55);
                h.moveTo(50, 82);
                h.cubicTo(12, 56, 20, 20, 38, 20);
                h.cubicTo(46, 20, 50, 27, 50, 32);
                h.cubicTo(50, 27, 54, 20, 62, 20);
                h.cubicTo(80, 20, 88, 56, 50, 82);
                h.close(); c.drawPath(h, p);
                break;
            case "Kebugaran":
                latar(c, 0xFF1C1C1E, 0xFF000000);
                garis(0xFFFF2D55, 11);
                c.drawArc(16, 16, 84, 84, -90, 280, false, p);
                garis(0xFFA6FF00, 11);
                c.drawArc(29, 29, 71, 71, -90, 230, false, p);
                garis(0xFF64D2FF, 11);
                c.drawArc(41, 41, 59, 59, -90, 190, false, p);
                break;
            case "File":
                latar(c, 0xFFFFFFFF, 0xFFEDEDF2);
                isi(0xFF0A84FF);
                c.drawRoundRect(16, 26, 50, 44, 7, 7, p);
                c.drawRoundRect(16, 36, 84, 76, 8, 8, p);
                break;
            case "Kalkulator":
                latar(c, 0xFF1C1C1E, 0xFF000000);
                for (int i = 0; i < 9; i++) {
                    isi(i % 3 == 2 ? 0xFFFF9F0A : 0xFF48484A);
                    c.drawCircle(28 + i % 3 * 22, 26 + i / 3 * 22, 9, p);
                }
                isi(0xFF48484A);
                c.drawRoundRect(19, 82, 61, 94, 6, 6, p);
                isi(0xFFFF9F0A); c.drawCircle(72, 88, 7, p);
                break;
            case "Toko":
                latar(c, 0xFF35C8FF, 0xFF0A3DF0);
                garis(w, 8);
                c.drawLine(28, 76, 50, 26, p);
                c.drawLine(72, 76, 50, 26, p);
                c.drawLine(34, 58, 66, 58, p);
                break;
            case "Kontak":
                latar(c, 0xFFD1D1D6, 0xFF8E8E93);
                isi(w); c.drawCircle(50, 36, 17, p);
                h.moveTo(16, 88); h.cubicTo(20, 62, 80, 62, 84, 88);
                h.close(); c.drawPath(h, p);
                break;
            case "Dompet":
                latar(c, 0xFF1C1C1E, 0xFF000000);
                int[] kartu = {0xFF64D2FF, 0xFFFFD60A, 0xFFFF6482, 0xFF30D158};
                for (int i = 0; i < 4; i++) {
                    isi(kartu[i]);
                    c.drawRoundRect(20, 22 + i * 9, 80, 40 + i * 9, 7, 7, p);
                }
                isi(0xFF2C2C2E);
                c.drawRoundRect(14, 52, 86, 84, 10, 10, p);
                break;
            case "Pintasan":
                latar(c, 0xFF1C1C1E, 0xFF000000);
                isi(0xFFFF6482);
                c.drawRoundRect(18, 18, 60, 60, 16, 16, p);
                isi(0xFF64D2FF);
                c.drawRoundRect(40, 40, 82, 82, 16, 16, p);
                break;
            case "Terjemahkan":
                latar(c, 0xFF1C1C1E, 0xFF000000);
                isi(w);
                c.drawRoundRect(14, 18, 60, 64, 14, 14, p);
                isi(0xFF0A84FF);
                c.drawRoundRect(40, 36, 86, 82, 14, 14, p);
                break;
            case "Cuaca2": case "Kompas":
                latar(c, 0xFF1C1C1E, 0xFF000000);
                garis(w, 3); c.drawCircle(50, 50, 36, p);
                isi(0xFFFF3B30);
                h.moveTo(50, 50); h.lineTo(66, 34); h.lineTo(56, 56);
                h.close(); c.drawPath(h, p);
                isi(w);
                h.reset(); h.moveTo(50, 50); h.lineTo(34, 66);
                h.lineTo(44, 44); h.close(); c.drawPath(h, p);
                break;
            case "Folder":
                latar(c, 0xFFB8C0D0, 0xFF9AA3B5);
                for (int i = 0; i < 9; i++) {
                    isi(new int[]{0xFF34C759, 0xFF0A84FF, 0xFFFF9F0A}
                            [(i + i / 3) % 3]);
                    float x = 14 + i % 3 * 26, y = 14 + i / 3 * 26;
                    c.drawRoundRect(x, y, x + 20, y + 20, 6, 6, p);
                }
                break;
            default:
                latar(c, 0xFFFFFFFF, 0xFFEDEDF2);
                isi(0xFF8E8E93);
                p.setTextAlign(Paint.Align.CENTER);
                p.setTypeface(Typeface.DEFAULT_BOLD);
                p.setTextSize(44);
                c.drawText(nama.isEmpty() ? "?" : nama.substring(0, 1),
                        50, 66, p);
        }
    }

    @Override public void setAlpha(int a) { p.setAlpha(a); }
    @Override public void setColorFilter(ColorFilter f) { p.setColorFilter(f); }
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}
