package com.suspect2xx.aboutcards;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.View;

public final class StorageBarView extends View {

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path clipPath = new Path();
    private final RectF trackRect = new RectF();
    private final RectF segRect = new RectF();
    private final float usedRatio;
    private final int trackColor;

    private static final int[] SEG_COLORS = {
            Color.parseColor("#2F6BFF"), // Apps / blue
            Color.parseColor("#6B95FF"), // Audio/misc light blue
            Color.parseColor("#F4B400"), // Photos / yellow
            Color.parseColor("#9C6BFF"), // Videos / violet
            Color.parseColor("#FF7043"), // Docs / coral
            Color.parseColor("#8A919C"), // System / cool gray
            Color.parseColor("#C7CDD6")  // Other / light gray
    };

    private static final float[] SEG_WEIGHTS = {0.34f, 0.14f, 0.06f, 0.07f, 0.06f, 0.19f, 0.14f};

    public StorageBarView(Context context, float usedRatio, int trackColor) {
        super(context);
        this.usedRatio = Math.max(0.08f, Math.min(1.0f, usedRatio));
        this.trackColor = trackColor;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float w = getWidth();
        float h = getHeight();
        if (w <= 0f || h <= 0f) return;

        float radius = h / 2f;
        trackRect.set(0f, 0f, w, h);

        clipPath.reset();
        clipPath.addRoundRect(trackRect, radius, radius, Path.Direction.CW);
        canvas.save();
        canvas.clipPath(clipPath);

        // Background track
        paint.setColor(trackColor);
        canvas.drawRect(trackRect, paint);

        // Clean classic segmented bar
        float filledWidth = w * usedRatio;
        float cursor = 0f;
        float gap = Math.max(1f, h * 0.1f);
        for (int i = 0; i < SEG_COLORS.length; i++) {
            float segW = filledWidth * SEG_WEIGHTS[i];
            if (segW <= 0.5f) continue;
            float right = (i == SEG_COLORS.length - 1) ? filledWidth : Math.min(filledWidth, cursor + segW - gap);
            if (right > cursor) {
                paint.setColor(SEG_COLORS[i]);
                segRect.set(cursor, 0f, right, h);
                canvas.drawRect(segRect, paint);
            }
            cursor += segW;
        }

        canvas.restore();
    }
}
