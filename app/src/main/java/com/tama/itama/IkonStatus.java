package com.tama.itama;

import android.graphics.*;
import android.graphics.drawable.Drawable;

/** Sinyal, Wi-Fi, persen dan baterai status bar, digambar di kanvas 236x40. */
class IkonStatus extends Drawable {
    private final boolean wifi;
    private final int persen;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

    IkonStatus(boolean wifi, int persen) {
        this.wifi = wifi;
        this.persen = Math.max(0, Math.min(100, persen));
    }

    @Override public void draw(Canvas c) {
        c.save();
        c.translate(getBounds().left, getBounds().top);
        c.scale(getBounds().width() / 236f, getBounds().height() / 40f);
        p.setColor(Color.WHITE);

        // Sinyal: 4 batang membulat, makin ke kanan makin tinggi
        p.setStyle(Paint.Style.FILL);
        float[] tinggi = {10, 16, 22, 28};
        for (int i = 0; i < 4; i++) {
            float x = i * 11;
            c.drawRoundRect(x, 34 - tinggi[i], x + 7, 34, 2.5f, 2.5f, p);
        }

        float x = 52;
        // Wi-Fi: tiga lengkung dan titik
        if (wifi) {
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(5);
            p.setStrokeCap(Paint.Cap.ROUND);
            c.drawArc(x, 2, x + 36, 38, 225, 90, false, p);
            c.drawArc(x + 7, 12, x + 29, 34, 225, 90, false, p);
            p.setStyle(Paint.Style.FILL);
            c.drawCircle(x + 18, 32, 3.5f, p);
            x += 46;
        }

        // Persen
        p.setStyle(Paint.Style.FILL);
        p.setTextSize(27);
        p.setTypeface(Typeface.DEFAULT_BOLD);
        String teks = persen + "%";
        c.drawText(teks, x, 31, p);
        x += p.measureText(teks) + 8;

        // Baterai: kulit, tonjolan, dan isi sesuai persen
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(2.5f);
        p.setAlpha(110);
        c.drawRoundRect(x, 8, x + 46, 32, 8, 8, p);
        p.setStyle(Paint.Style.FILL);
        c.drawRoundRect(x + 49, 15, x + 54, 25, 2.5f, 2.5f, p);
        p.setAlpha(255);
        float isi = 38f * persen / 100f;
        if (isi > 0) c.drawRoundRect(x + 4, 12, x + 4 + isi, 28, 4.5f, 4.5f, p);

        c.restore();
    }

    @Override public void setAlpha(int a) { p.setAlpha(a); }
    @Override public void setColorFilter(ColorFilter f) { p.setColorFilter(f); }
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}
