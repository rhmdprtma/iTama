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
    private void garisTipis() { garis(); p.setStrokeWidth(5.5f); }

    @Override public void draw(Canvas c) {
        c.save();
        c.translate(getBounds().left, getBounds().top);
        c.scale(getBounds().width() / 100f, getBounds().height() / 100f);
        p.setStyle(Paint.Style.FILL); p.setColor(warna);
        c.drawRoundRect(0, 0, 100, 100, 24, 24, p);
        Path h = new Path();
        switch (nama) {
            case "Mode Pesawat":
                isi(); h.moveTo(50, 14); h.lineTo(57, 42); h.lineTo(86, 60); h.lineTo(57, 57);
                h.lineTo(55, 73); h.lineTo(65, 84); h.lineTo(35, 84); h.lineTo(45, 73);
                h.lineTo(43, 57); h.lineTo(14, 60); h.lineTo(43, 42); h.close(); c.drawPath(h, p);
                break;
            case "Wi-Fi":
                garis(); c.drawArc(14, 24, 86, 96, 225, 90, false, p);
                c.drawArc(29, 42, 71, 84, 225, 90, false, p);
                isi(); c.drawCircle(50, 73, 6.5f, p);
                break;
            case "Bluetooth":
                garis(); h.moveTo(33, 33); h.lineTo(67, 67); h.lineTo(50, 84); h.lineTo(50, 16);
                h.lineTo(67, 33); h.lineTo(33, 67); c.drawPath(h, p);
                break;
            case "Seluler":
                isi();
                for (int i = 0; i < 4; i++)
                    c.drawRoundRect(19 + i * 17, 66 - i * 14, 30 + i * 17, 80, 3, 3, p);
                break;
            case "Pemberitahuan":
                isi(); h.moveTo(20, 72); h.quadTo(33, 64, 31, 42);
                h.cubicTo(33, 13, 67, 13, 69, 42); h.quadTo(67, 64, 80, 72);
                h.close(); c.drawPath(h, p); c.drawCircle(50, 80, 7, p);
                break;
            case "Bunyi & Haptik": case "Suara & Haptik":
                isi(); h.moveTo(16, 40); h.lineTo(31, 40); h.lineTo(52, 21); h.lineTo(52, 79);
                h.lineTo(31, 60); h.lineTo(16, 60); h.close(); c.drawPath(h, p);
                garisTipis(); c.drawArc(42, 34, 74, 66, -50, 100, false, p);
                c.drawArc(42, 24, 86, 76, -50, 100, false, p);
                break;
            case "Fokus":
                isi(); h.moveTo(68, 16); h.cubicTo(38, 24, 24, 44, 28, 66);
                h.cubicTo(32, 86, 52, 92, 70, 84); h.cubicTo(52, 78, 42, 64, 44, 46);
                h.cubicTo(46, 30, 56, 20, 68, 16); h.close(); c.drawPath(h, p);
                break;
            case "Waktu Layar":
                garis(); c.drawCircle(50, 50, 32, p);
                c.drawLine(50, 50, 50, 30, p); c.drawLine(50, 50, 65, 58, p);
                break;
            case "Umum":
                isi();
                for (int i = 0; i < 8; i++) {
                    c.save(); c.rotate(i * 45, 50, 50);
                    c.drawRoundRect(43, 12, 57, 30, 4, 4, p); c.restore();
                }
                c.drawCircle(50, 50, 27, p);
                p.setColor(warna); c.drawCircle(50, 50, 12, p);
                break;
            case "Aksesibilitas":
                isi(); c.drawCircle(50, 22, 9, p);
                garis(); c.drawLine(24, 38, 76, 38, p); c.drawLine(50, 38, 50, 60, p);
                c.drawLine(50, 60, 34, 84, p); c.drawLine(50, 60, 66, 84, p);
                break;
            case "Tampilan & Kecerahan": case "Layar & Kecerahan":
                isi(); c.drawCircle(50, 50, 16, p); garis();
                for (int i = 0; i < 8; i++) {
                    c.save(); c.rotate(i * 45, 50, 50);
                    c.drawLine(50, 14, 50, 24, p); c.restore();
                }
                break;
            case "Wallpaper":
                isi(); c.drawCircle(68, 32, 10, p);
                h.moveTo(14, 82); h.lineTo(40, 48); h.lineTo(56, 66); h.lineTo(68, 54);
                h.lineTo(88, 82); h.close(); c.drawPath(h, p);
                break;
            case "Nama Aplikasi": case "Tampilkan Lagi Aplikasi": case "Aplikasi":
                garis();
                for (int i = 0; i < 4; i++) {
                    float x = 21 + i % 2 * 33, y = 21 + i / 2 * 33;
                    c.drawRoundRect(x, y, x + 25, y + 25, 7, 7, p);
                }
                break;
            case "Mode iPhone": case "Layar Utama":
                garis(); c.drawRoundRect(29, 12, 71, 88, 13, 13, p);
                isi(); c.drawRoundRect(43, 76, 57, 80, 2, 2, p);
                break;
            case "Pusat Kontrol":
                garis(); c.drawLine(26, 36, 74, 36, p); c.drawLine(26, 64, 74, 64, p);
                isi(); c.drawCircle(62, 36, 10, p); c.drawCircle(38, 64, 10, p);
                p.setColor(warna); c.drawCircle(62, 36, 4, p); c.drawCircle(38, 64, 4, p);
                break;
            case "Siri":
                isi();
                float[][] titik = {{50, 24}, {70, 38}, {74, 62}, {56, 78}, {34, 72}, {26, 46}, {36, 28}};
                for (float[] t : titik) c.drawCircle(t[0], t[1], 7, p);
                c.drawCircle(50, 50, 10, p);
                break;
            case "Pencarian":
                garis(); c.drawCircle(43, 43, 24, p); c.drawLine(61, 61, 82, 82, p);
                break;
            case "Baterai":
                garisTipis(); c.drawRoundRect(14, 34, 78, 66, 10, 10, p);
                isi(); c.drawRoundRect(82, 44, 88, 56, 3, 3, p);
                c.drawRoundRect(21, 41, 58, 59, 5, 5, p);
                break;
            case "Privasi & Keamanan":
                garis(); c.drawArc(33, 14, 67, 58, 180, 180, false, p);
                isi(); c.drawRoundRect(24, 40, 76, 82, 9, 9, p);
                p.setColor(warna); c.drawCircle(50, 58, 7, p);
                c.drawRoundRect(46, 58, 54, 72, 3, 3, p);
                break;
            case "Tentang": case "Mengenai":
                garis(); c.drawCircle(50, 50, 33, p);
                isi(); c.drawCircle(50, 33, 5, p);
                c.drawRoundRect(45, 46, 55, 70, 3, 3, p);
                break;
            case "Pembaruan Perangkat Lunak":
                garis(); c.drawArc(22, 22, 78, 78, 40, 300, false, p);
                isi(); h.moveTo(80, 18); h.lineTo(84, 42); h.lineTo(60, 36); h.close();
                c.drawPath(h, p);
                break;
            case "Penyimpanan":
                garis(); c.drawRoundRect(16, 28, 84, 72, 8, 8, p);
                c.drawLine(16, 50, 84, 50, p);
                isi(); c.drawCircle(28, 39, 4, p); c.drawCircle(28, 61, 4, p);
                break;
            case "Tanggal & Waktu":
                garis(); c.drawRoundRect(18, 22, 82, 82, 9, 9, p);
                c.drawLine(18, 40, 82, 40, p);
                isi(); c.drawCircle(34, 58, 5, p); c.drawCircle(50, 58, 5, p);
                c.drawCircle(66, 58, 5, p);
                break;
            case "Bahasa":
                garis(); c.drawCircle(50, 50, 33, p);
                c.drawLine(17, 50, 83, 50, p);
                c.drawOval(35, 17, 65, 83, p);
                break;
            case "Kamera":
                isi(); c.drawRoundRect(14, 32, 86, 78, 10, 10, p);
                c.drawRoundRect(36, 22, 64, 34, 5, 5, p);
                p.setColor(warna); c.drawCircle(50, 55, 14, p);
                isi(); c.drawCircle(50, 55, 7, p);
                break;
            case "Foto":
                isi();
                int[] warnaBunga = {0xFFFF9500, 0xFFFFCC00, 0xFF34C759, 0xFF00C7BE,
                        0xFF007AFF, 0xFFAF52DE, 0xFFFF2D55, 0xFFFF6482};
                for (int i = 0; i < 8; i++) {
                    c.save(); c.rotate(i * 45, 50, 50);
                    p.setColor(warnaBunga[i]);
                    c.drawOval(41, 14, 59, 46, p); c.restore();
                }
                break;
            case "Pesan":
                isi(); c.drawRoundRect(14, 20, 86, 68, 20, 20, p);
                h.moveTo(30, 64); h.lineTo(26, 84); h.lineTo(50, 68); h.close();
                c.drawPath(h, p);
                break;
            case "Telepon":
                isi(); h.moveTo(28, 16); h.lineTo(42, 16); h.lineTo(50, 36); h.lineTo(40, 46);
                h.cubicTo(46, 58, 58, 66, 68, 70); h.lineTo(76, 60); h.lineTo(86, 68);
                h.lineTo(84, 84); h.cubicTo(52, 84, 20, 52, 28, 16); h.close(); c.drawPath(h, p);
                break;
            case "Musik":
                isi(); c.drawCircle(36, 72, 11, p); c.drawCircle(72, 64, 11, p);
                c.drawRect(44, 24, 50, 72, p); c.drawRect(80, 16, 86, 64, p);
                h.moveTo(44, 24); h.lineTo(86, 16); h.lineTo(86, 30); h.lineTo(44, 38);
                h.close(); c.drawPath(h, p);
                break;
            case "Cuaca":
                isi(); c.drawCircle(38, 38, 15, p);
                c.drawCircle(42, 66, 16, p); c.drawCircle(64, 66, 18, p);
                c.drawRoundRect(26, 62, 82, 82, 10, 10, p);
                break;
            case "Catatan":
                isi(); c.drawRoundRect(24, 14, 76, 86, 8, 8, p);
                p.setColor(warna);
                for (int i = 0; i < 3; i++)
                    c.drawRoundRect(34, 36 + i * 15, 66, 41 + i * 15, 2, 2, p);
                break;
            case "Pengingat":
                isi();
                int[] warnaTitik = {0xFFFF9500, 0xFF007AFF, 0xFF34C759};
                for (int i = 0; i < 3; i++) {
                    p.setColor(warnaTitik[i]); c.drawCircle(26, 30 + i * 20, 8, p);
                    isi(); c.drawRoundRect(42, 26 + i * 20, 80, 34 + i * 20, 4, 4, p);
                }
                break;
            case "Jam":
                isi(); c.drawCircle(50, 50, 34, p);
                garis(); p.setColor(warna);
                c.drawLine(50, 50, 50, 30, p); c.drawLine(50, 50, 64, 58, p);
                break;
            case "Kalkulator":
                isi();
                for (int i = 0; i < 3; i++)
                    for (int j = 0; j < 3; j++)
                        c.drawCircle(30 + j * 20, 30 + i * 20, 7, p);
                c.drawRoundRect(22, 76, 58, 88, 6, 6, p);
                c.drawCircle(76, 82, 7, p);
                break;
            case "Senter":
                isi(); h.moveTo(36, 14); h.lineTo(64, 14); h.lineTo(58, 36); h.lineTo(42, 36);
                h.close(); c.drawPath(h, p);
                c.drawRoundRect(42, 36, 58, 86, 6, 6, p);
                break;
            case "Akun":
                isi(); c.drawCircle(50, 36, 16, p);
                h.moveTo(18, 86); h.cubicTo(22, 62, 78, 62, 82, 86); h.close();
                c.drawPath(h, p);
                break;
            case "Apple Intelligence & Siri":
                int[] warnaAI = {0xFF64D2FF, 0xFFBF5AF2, 0xFFFF6482,
                        0xFFFF9F0A, 0xFFFFD60A, 0xFF30D158};
                garisTipis();
                for (int i = 0; i < 6; i++) {
                    p.setColor(warnaAI[i]);
                    c.drawArc(22, 22, 78, 78, i * 60, 55, false, p);
                }
                break;
            case "VPN":
                garis(); c.drawCircle(50, 50, 32, p);
                c.drawLine(18, 50, 82, 50, p);
                c.drawOval(36, 18, 64, 82, p);
                break;
            case "Hotspot Pribadi":
                garis(); c.drawArc(16, 26, 84, 94, 225, 90, false, p);
                c.drawArc(30, 42, 70, 82, 225, 90, false, p);
                isi(); c.drawCircle(50, 72, 6, p);
                h.moveTo(50, 14); h.lineTo(58, 30); h.lineTo(42, 30);
                h.close(); c.drawPath(h, p);
                break;
            case "Darurat SOS":
                isi(); c.drawCircle(50, 50, 30, p);
                p.setColor(warna); c.drawCircle(50, 50, 20, p);
                isi(); c.drawCircle(50, 50, 10, p);
                break;
            case "Face ID & Kode Sandi":
                garis();
                c.drawArc(18, 18, 48, 48, 180, 90, false, p);
                c.drawArc(52, 18, 82, 48, 270, 90, false, p);
                c.drawArc(52, 52, 82, 82, 0, 90, false, p);
                c.drawArc(18, 52, 48, 82, 90, 90, false, p);
                isi(); c.drawCircle(38, 42, 5, p); c.drawCircle(62, 42, 5, p);
                garisTipis(); c.drawLine(50, 46, 50, 58, p);
                c.drawArc(36, 52, 64, 74, 20, 140, false, p);
                break;
            case "Kata Sandi":
                garis(); c.drawCircle(38, 50, 20, p);
                c.drawLine(54, 50, 84, 50, p);
                c.drawLine(72, 50, 72, 66, p);
                c.drawLine(84, 50, 84, 62, p);
                break;
            case "Dompet & Apple Pay":
                isi(); c.drawRoundRect(14, 26, 86, 76, 12, 12, p);
                p.setColor(warna);
                c.drawRoundRect(14, 38, 86, 48, 0, 0, p);
                isi(); c.drawCircle(72, 62, 5, p);
                break;
            case "Safari":
                isi(); c.drawCircle(50, 50, 34, p);
                p.setColor(0xFFFF3B30);
                h.moveTo(50, 50); h.lineTo(70, 30); h.lineTo(58, 58);
                h.close(); c.drawPath(h, p);
                p.setColor(0xFF8E8E93);
                h.reset(); h.moveTo(50, 50); h.lineTo(30, 70); h.lineTo(42, 42);
                h.close(); c.drawPath(h, p);
                break;
            case "Kalender":
                isi(); c.drawRoundRect(16, 20, 84, 84, 10, 10, p);
                p.setColor(0xFFFF3B30);
                c.drawRoundRect(16, 20, 84, 40, 10, 10, p);
                isi(); c.drawCircle(34, 58, 5, p); c.drawCircle(50, 58, 5, p);
                c.drawCircle(66, 58, 5, p);
                break;
            case "Kesehatan":
                isi(); h.moveTo(50, 82);
                h.cubicTo(14, 58, 20, 24, 38, 24);
                h.cubicTo(46, 24, 50, 30, 50, 34);
                h.cubicTo(50, 30, 54, 24, 62, 24);
                h.cubicTo(80, 24, 86, 58, 50, 82);
                h.close(); c.drawPath(h, p);
                break;
            case "Kebugaran":
                garis(); p.setStrokeWidth(10);
                p.setColor(0xFFFF2D55);
                c.drawArc(18, 18, 82, 82, -90, 270, false, p);
                p.setColor(0xFFA6FF00);
                c.drawArc(30, 30, 70, 70, -90, 220, false, p);
                p.setColor(0xFF64D2FF);
                c.drawArc(41, 41, 59, 59, -90, 180, false, p);
                break;
            case "Peta":
                isi(); h.moveTo(18, 26); h.lineTo(40, 18); h.lineTo(62, 26);
                h.lineTo(84, 18); h.lineTo(84, 74); h.lineTo(62, 82);
                h.lineTo(40, 74); h.lineTo(18, 82); h.close(); c.drawPath(h, p);
                p.setColor(0xFF34C759);
                h.reset(); h.moveTo(40, 18); h.lineTo(62, 26);
                h.lineTo(62, 82); h.lineTo(40, 74); h.close(); c.drawPath(h, p);
                break;
            case "Mail":
                isi(); c.drawRoundRect(14, 28, 86, 74, 10, 10, p);
                garisTipis(); p.setColor(warna);
                h.moveTo(18, 34); h.lineTo(50, 56); h.lineTo(82, 34);
                c.drawPath(h, p);
                break;
            case "Kontak":
                isi(); c.drawCircle(50, 36, 15, p);
                h.moveTo(20, 84); h.cubicTo(24, 62, 76, 62, 80, 84);
                h.close(); c.drawPath(h, p);
                break;
            case "Pintasan":
                isi(); c.drawRoundRect(20, 20, 58, 58, 14, 14, p);
                p.setColor(0xFF64D2FF);
                c.drawRoundRect(42, 42, 80, 80, 14, 14, p);
                break;
            case "Terjemahkan":
                isi(); c.drawRoundRect(14, 20, 58, 64, 12, 12, p);
                p.setColor(0xFF64D2FF);
                c.drawRoundRect(42, 36, 86, 80, 12, 12, p);
                break;
            case "StandBy":
                garis(); c.drawRoundRect(16, 30, 84, 70, 10, 10, p);
                isi(); c.drawCircle(50, 50, 8, p);
                break;
            case "Game Center":
                isi();
                int[] warnaBola = {0xFFFFCC00, 0xFF64D2FF,
                        0xFFFF6482, 0xFFBF5AF2};
                float[][] bola = {{36, 36}, {64, 30}, {70, 62}, {40, 70}};
                for (int i = 0; i < 4; i++) {
                    p.setColor(warnaBola[i]);
                    c.drawCircle(bola[i][0], bola[i][1], 15, p);
                }
                break;
            case "iCloud":
                isi(); c.drawCircle(38, 62, 17, p);
                c.drawCircle(62, 56, 21, p);
                c.drawRoundRect(22, 58, 82, 80, 11, 11, p);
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
