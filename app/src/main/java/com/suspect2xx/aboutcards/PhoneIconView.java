package com.suspect2xx.aboutcards;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

public final class PhoneIconView extends View {

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF body = new RectF();
    private final RectF glow = new RectF();
    private final int accentColor;

    public PhoneIconView(Context context, int accentColor) {
        super(context);
        this.accentColor = accentColor;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float w = getWidth();
        float h = getHeight();
        if (w <= 0f || h <= 0f) return;

        float stroke = Math.max(2f, w * 0.072f);
        float padX = w * 0.20f;
        float padY = h * 0.08f;

        // Soft tinted glass fill inside badge
        glow.set(padX, padY, w - padX, h - padY);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.argb(32, Color.red(accentColor), Color.green(accentColor), Color.blue(accentColor)));
        canvas.drawRoundRect(glow, w * 0.16f, w * 0.16f, paint);

        paint.setColor(accentColor);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(stroke);
        paint.setStrokeCap(Paint.Cap.ROUND);
        body.set(padX, padY, w - padX, h - padY);
        canvas.drawRoundRect(body, w * 0.16f, w * 0.16f, paint);

        // Top speaker notch
        canvas.drawLine(w * 0.40f, h * 0.18f, w * 0.60f, h * 0.18f, paint);
        // Bottom home pill
        canvas.drawLine(w * 0.42f, h * 0.82f, w * 0.58f, h * 0.82f, paint);
    }
}
