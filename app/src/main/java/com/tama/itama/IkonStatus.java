package com.tama.itama;

import android.graphics.*;
import android.graphics.drawable.Drawable;

/** Sinyal, Wi-Fi/5G, persen dan baterai status bar, kanvas 236x40. */
class IkonStatus extends Drawable {
    private final boolean wifi;
    private final int persen;
    private final int warna;
    private final boolean ngecas;
    private final boolean hematDaya;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

    IkonStatus(boolean wifi, int persen) {
        this(wifi, persen, Color.WHITE, false, false);
    }

    IkonStatus(boolean wifi, int persen, int warna) {
        this(wifi, persen, warna, false, false);
    }

    IkonStatus(boolean wifi, int persen, int warna,
               boolean ngecas, boolean hematDaya) {
        this.wifi = wifi;
        this.persen = Math.max(0, Math.min(100, persen));
        this.warna = warna;
        this.ngecas = ngecas;
        this.hematDaya = hematDaya;
    }

    @Override public void draw(Canvas c) {
        c.save();
        c.translate(getBounds().left, getBounds().top);
        c.scale(getBounds().width() / 236f, getBounds().height() / 40f);
        p.setColor(warna);

        // Sinyal: 4 batang membulat
        p.setStyle(Paint.Style.FILL);
        float[] tinggi = {10, 16, 22, 28};
        for (int i = 0; i < 4; i++) {
            float x = i * 11;
            c.drawRoundRect(x, 34 - tinggi[i], x + 7, 34, 2.5f, 2.5f, p);
        }

        float x = 52;
        if (wifi) {
            // Wi-Fi: dua lengkung dan titik
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(5);
            p.setStrokeCap(Paint.Cap.ROUND);
            c.drawArc(x, 2, x + 36, 38, 225, 90, false, p);
            c.drawArc(x + 7, 12, x + 29, 34, 225, 90, false, p);
            p.setStyle(Paint.Style.FILL);
            c.drawCircle(x + 18, 32, 3.5f, p);
            x += 46;
        } else {
            // Nggak Wi-Fi: tulisan 5G seperti iPhone
            p.setStyle(Paint.Style.FILL);
            p.setTextSize(24);
            p.setTypeface(Typeface.DEFAULT_BOLD);
            c.drawText("5G", x, 31, p);
            x += p.measureText("5G") + 10;
        }

        // Persen
        p.setStyle(Paint.Style.FILL);
        p.setTextSize(27);
        p.setTypeface(Typeface.DEFAULT_BOLD);
        String teks = persen + "%";
        c.drawText(teks, x, 31, p);
        x += p.measureText(teks) + 8;

        // Baterai
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(2.5f);
        p.setColor(warna);
        p.setAlpha(110);
        c.drawRoundRect(x, 8, x + 46, 32, 8, 8, p);
        p.setStyle(Paint.Style.FILL);
        c.drawRoundRect(x + 49, 15, x + 54, 25, 2.5f, 2.5f, p);
        p.setAlpha(255);

        // Isi baterai: hijau kalo ngecas, kuning hemat daya,
        // merah kalo mau habis, selain itu ikut warna status bar
        if (ngecas) p.setColor(0xFF30D158);
        else if (hematDaya) p.setColor(0xFFFFD60A);
        else if (persen <= 20) p.setColor(0xFFFF453A);
        else p.setColor(warna);
        float isi = 38f * persen / 100f;
        if (isi > 0) c.drawRoundRect(x + 4, 12, x + 4 + isi, 28, 4.5f, 4.5f, p);

        // Petir di tengah baterai pas ngecas
        if (ngecas) {
            p.setColor(warna == Color.WHITE ? Color.BLACK : Color.WHITE);
            Path petir = new Path();
            petir.moveTo(x + 26, 11);
            petir.lineTo(x + 17, 22);
            petir.lineTo(x + 22, 22);
            petir.lineTo(x + 20, 30);
            petir.lineTo(x + 30, 19);
            petir.lineTo(x + 25, 19);
            petir.close();
            c.drawPath(petir, p);
        }

        c.restore();
    }

    @Override public void setAlpha(int a) { p.setAlpha(a); }
    @Override public void setColorFilter(ColorFilter f) { p.setColorFilter(f); }
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}
