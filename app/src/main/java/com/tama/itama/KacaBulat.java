package com.tama.itama;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;

public class KacaBulat extends Drawable {
    private final boolean nyala;
    private final int warna;
    private final Paint cat = new Paint(Paint.ANTI_ALIAS_FLAG);
    private int alpha = 255;

    public KacaBulat(boolean nyala, int warna) {
        this.nyala = nyala;
        this.warna = warna;
    }

    @Override
    public void draw(Canvas canvas) {
        Rect b = getBounds();
        float cx = b.exactCenterX();
        float cy = b.exactCenterY();
        float r = Math.min(b.width(), b.height()) / 2f;

        // Bayangan lembut di bawah
        cat.setShader(null);
        cat.setStyle(Paint.Style.FILL);
        cat.setColor(Color.argb(45 * alpha / 255, 0, 0, 0));
        canvas.drawCircle(cx, cy + r * 0.07f, r * 0.97f, cat);

        // Badan kaca
        int atas = nyala ? terang(warna) : Color.argb(105, 255, 255, 255);
        int bawah = nyala ? warna : Color.argb(55, 255, 255, 255);
        cat.setShader(new LinearGradient(cx, cy - r, cx, cy + r,
                atas, bawah, Shader.TileMode.CLAMP));
        cat.setAlpha(alpha);
        canvas.drawCircle(cx, cy, r, cat);
        cat.setShader(null);

        // Kilau cahaya di kiri atas, ciri khas Liquid Glass
        cat.setShader(new RadialGradient(
                cx - r * 0.38f, cy - r * 0.48f, r * 0.85f,
                Color.argb(nyala ? 90 : 150, 255, 255, 255),
                Color.argb(0, 255, 255, 255),
                Shader.TileMode.CLAMP));
        cat.setAlpha(alpha);
        canvas.drawCircle(cx, cy, r, cat);
        cat.setShader(null);

        // Pantulan tepi atas
        cat.setStyle(Paint.Style.STROKE);
        cat.setStrokeCap(Paint.Cap.ROUND);
        cat.setStrokeWidth(r * 0.05f);
        cat.setColor(Color.argb(nyala ? 170 : 230, 255, 255, 255));
        cat.setAlpha(alpha);
        RectF tepi = new RectF(cx - r * 0.95f, cy - r * 0.95f,
                cx + r * 0.95f, cy + r * 0.95f);
        canvas.drawArc(tepi, 190f, 160f, false, cat);

        // Cahaya balik di tepi bawah
        cat.setStrokeWidth(r * 0.035f);
        cat.setColor(Color.argb(nyala ? 70 : 120, 255, 255, 255));
        cat.setAlpha(alpha);
        canvas.drawArc(tepi, 25f, 130f, false, cat);

        // Garis tepi tipis keliling
        cat.setStrokeWidth(r * 0.02f);
        cat.setColor(Color.argb(90, 255, 255, 255));
        cat.setAlpha(alpha);
        canvas.drawCircle(cx, cy, r * 0.99f, cat);
        cat.setStyle(Paint.Style.FILL);
    }

    private int terang(int c) {
        return Color.rgb(
                Math.min(255, Color.red(c) + 55),
                Math.min(255, Color.green(c) + 55),
                Math.min(255, Color.blue(c) + 55));
    }

    @Override
    public void setAlpha(int alpha) {
        this.alpha = alpha;
        invalidateSelf();
    }

    @Override
    public void setColorFilter(ColorFilter cf) {
        cat.setColorFilter(cf);
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
