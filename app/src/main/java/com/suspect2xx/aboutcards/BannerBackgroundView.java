package com.suspect2xx.aboutcards;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.Base64;
import android.view.View;

public final class BannerBackgroundView extends View {

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Path clipPath = new Path();
    private final Path shape = new Path();
    private final RectF bounds = new RectF();
    private final Rect srcRect = new Rect();
    private final float cornerRadiusPx;
    private final Palette palette;
    private final Bitmap customBitmap;

    private static final class Palette {
        final int baseDark;
        final int baseMid;
        final int glowBright;
        final int glowSoft;
        final int foldDark;
        final int foldMid;
        final int foldRim;
        final int accent;

        Palette(int baseDark, int baseMid, int glowBright, int glowSoft,
                int foldDark, int foldMid, int foldRim, int accent) {
            this.baseDark = baseDark;
            this.baseMid = baseMid;
            this.glowBright = glowBright;
            this.glowSoft = glowSoft;
            this.foldDark = foldDark;
            this.foldMid = foldMid;
            this.foldRim = foldRim;
            this.accent = accent;
        }
    }

    public BannerBackgroundView(Context context, String themeId, float cornerRadiusPx) {
        this(context, themeId, cornerRadiusPx, null);
    }

    public BannerBackgroundView(Context context, String themeId, float cornerRadiusPx, String imageBase64) {
        super(context);
        this.cornerRadiusPx = cornerRadiusPx;
        this.palette = paletteFor(themeId);
        this.customBitmap = decodeBase64(imageBase64);
    }

    private static Bitmap decodeBase64(String b64) {
        if (b64 == null || b64.trim().isEmpty()) {
            return null;
        }
        try {
            byte[] bytes = Base64.decode(b64, Base64.DEFAULT);
            return BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static int accentFor(String themeId) {
        return paletteFor(themeId).accent;
    }

    private static Palette paletteFor(String themeId) {
        if ("ocean".equals(themeId)) {
            return new Palette(
                    Color.parseColor("#031326"),
                    Color.parseColor("#0C4E8A"),
                    Color.parseColor("#7CE0FF"),
                    Color.parseColor("#2A9DFF"),
                    Color.parseColor("#020D1A"),
                    Color.parseColor("#0A365F"),
                    Color.parseColor("#AEEBFF"),
                    Color.parseColor("#4DA6FF")
            );
        }
        if ("sunset".equals(themeId)) {
            return new Palette(
                    Color.parseColor("#220A05"),
                    Color.parseColor("#9A3412"),
                    Color.parseColor("#FFD29B"),
                    Color.parseColor("#F97316"),
                    Color.parseColor("#180603"),
                    Color.parseColor("#5C1E0B"),
                    Color.parseColor("#FFE2BF"),
                    Color.parseColor("#FF8A4C")
            );
        }
        if ("amethyst".equals(themeId)) {
            return new Palette(
                    Color.parseColor("#120822"),
                    Color.parseColor("#5B21B6"),
                    Color.parseColor("#DFC7FF"),
                    Color.parseColor("#8B5CF6"),
                    Color.parseColor("#0B0414"),
                    Color.parseColor("#351566"),
                    Color.parseColor("#EBDFFF"),
                    Color.parseColor("#B48CFF")
            );
        }
        if ("graphite".equals(themeId)) {
            return new Palette(
                    Color.parseColor("#0B0D10"),
                    Color.parseColor("#2C3440"),
                    Color.parseColor("#B4C0CF"),
                    Color.parseColor("#5D6978"),
                    Color.parseColor("#07080A"),
                    Color.parseColor("#1B2028"),
                    Color.parseColor("#CFD8E3"),
                    Color.parseColor("#7F8C9D")
            );
        }
        // Default: silky realme UI 7.0 emerald glass
        return new Palette(
                Color.parseColor("#041911"),
                Color.parseColor("#0E6E4E"),
                Color.parseColor("#9DF5C7"),
                Color.parseColor("#36B882"),
                Color.parseColor("#020F0A"),
                Color.parseColor("#073D2B"),
                Color.parseColor("#B8FCE0"),
                Color.parseColor("#39C966")
        );
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float w = getWidth();
        float h = getHeight();
        if (w <= 0f || h <= 0f) return;

        bounds.set(0f, 0f, w, h);
        clipPath.reset();
        clipPath.addRoundRect(bounds, cornerRadiusPx, cornerRadiusPx, Path.Direction.CW);
        canvas.save();
        canvas.clipPath(clipPath);

        if (customBitmap != null && !customBitmap.isRecycled()) {
            drawCenterCrop(canvas, customBitmap, w, h);
            // Soft top + bottom scrim so white text stays razor-sharp over any photo
            paint.setShader(new LinearGradient(
                    0f, 0f, 0f, h,
                    new int[]{Color.argb(120, 0, 0, 0), Color.argb(72, 0, 0, 0), Color.argb(165, 0, 0, 0)},
                    new float[]{0f, 0.5f, 1f},
                    Shader.TileMode.CLAMP
            ));
            canvas.drawRect(bounds, paint);
            paint.setShader(null);
        } else {
            drawProceduralGlass(canvas, w, h);
        }

        // Crisp subtle border rim
        paint.setShader(new LinearGradient(
                0f, 0f, 0f, h,
                new int[]{Color.argb(72, 255, 255, 255), Color.argb(22, 255, 255, 255)},
                new float[]{0f, 1f},
                Shader.TileMode.CLAMP
        ));
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Math.max(1.2f, w * 0.0028f));
        canvas.drawRoundRect(bounds, cornerRadiusPx, cornerRadiusPx, paint);
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(null);

        canvas.restore();
    }

    private void drawCenterCrop(Canvas canvas, Bitmap bmp, float viewW, float viewH) {
        int bw = bmp.getWidth();
        int bh = bmp.getHeight();
        if (bw <= 0 || bh <= 0) return;

        float scale = Math.max(viewW / bw, viewH / bh);
        float cropW = viewW / scale;
        float cropH = viewH / scale;
        int left = Math.max(0, Math.round((bw - cropW) / 2f));
        int top = Math.max(0, Math.round((bh - cropH) / 2f));
        int right = Math.min(bw, Math.round(left + cropW));
        int bottom = Math.min(bh, Math.round(top + cropH));

        srcRect.set(left, top, right, bottom);
        paint.setShader(null);
        canvas.drawBitmap(bmp, srcRect, bounds, paint);
    }

    private void drawProceduralGlass(Canvas canvas, float w, float h) {
        paint.setShader(new LinearGradient(
                0f, 0f, w, h,
                new int[]{palette.baseDark, palette.baseMid, palette.baseDark},
                new float[]{0f, 0.55f, 1f},
                Shader.TileMode.CLAMP
        ));
        canvas.drawRect(bounds, paint);

        paint.setShader(new RadialGradient(
                w * 0.78f, h * 0.30f, w * 0.85f,
                new int[]{palette.glowBright, palette.glowSoft, Color.TRANSPARENT},
                new float[]{0f, 0.36f, 1f},
                Shader.TileMode.CLAMP
        ));
        canvas.drawRect(bounds, paint);

        shape.reset();
        shape.moveTo(-w * 0.12f, h * 0.52f);
        shape.cubicTo(w * 0.18f, h * 0.08f, w * 0.62f, -h * 0.06f, w * 1.12f, h * 0.24f);
        shape.lineTo(w * 1.12f, h * 0.68f);
        shape.cubicTo(w * 0.66f, h * 0.56f, w * 0.26f, h * 0.70f, -w * 0.12f, h * 0.88f);
        shape.close();
        paint.setShader(new LinearGradient(
                0f, h * 0.15f, w, h * 0.65f,
                new int[]{
                        Color.argb(40, 255, 255, 255),
                        Color.argb(95, Color.red(palette.glowBright), Color.green(palette.glowBright), Color.blue(palette.glowBright)),
                        Color.argb(18, 0, 0, 0)
                },
                new float[]{0f, 0.48f, 1f},
                Shader.TileMode.CLAMP
        ));
        canvas.drawPath(shape, paint);

        shape.reset();
        shape.moveTo(w * 0.26f, -h * 0.12f);
        shape.cubicTo(w * 0.02f, h * 0.32f, w * 0.30f, h * 0.60f, w * 0.90f, h * 0.64f);
        shape.lineTo(w * 1.18f, h * 0.67f);
        shape.lineTo(w * 1.18f, h * 1.18f);
        shape.lineTo(-w * 0.12f, h * 1.18f);
        shape.lineTo(-w * 0.12f, -h * 0.12f);
        shape.close();
        paint.setShader(new LinearGradient(
                w * 0.12f, h * 0.10f, w * 0.88f, h * 0.98f,
                new int[]{
                        Color.argb(238, Color.red(palette.foldDark), Color.green(palette.foldDark), Color.blue(palette.foldDark)),
                        Color.argb(150, Color.red(palette.foldMid), Color.green(palette.foldMid), Color.blue(palette.foldMid)),
                        Color.argb(228, Color.red(palette.foldDark), Color.green(palette.foldDark), Color.blue(palette.foldDark))
                },
                new float[]{0f, 0.52f, 1f},
                Shader.TileMode.CLAMP
        ));
        canvas.drawPath(shape, paint);

        shape.reset();
        shape.moveTo(w * 0.26f, -h * 0.12f);
        shape.cubicTo(w * 0.02f, h * 0.32f, w * 0.30f, h * 0.60f, w * 0.90f, h * 0.64f);
        shape.lineTo(w * 1.18f, h * 0.67f);
        paint.setShader(new LinearGradient(
                w * 0.10f, 0f, w, h * 0.68f,
                new int[]{
                        Color.argb(0, 255, 255, 255),
                        Color.argb(150, Color.red(palette.foldRim), Color.green(palette.foldRim), Color.blue(palette.foldRim)),
                        Color.argb(40, 255, 255, 255)
                },
                new float[]{0f, 0.55f, 1f},
                Shader.TileMode.CLAMP
        ));
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Math.max(1.5f, h * 0.008f));
        canvas.drawPath(shape, paint);
        paint.setStyle(Paint.Style.FILL);

        shape.reset();
        shape.moveTo(-w * 0.10f, h * 0.95f);
        shape.cubicTo(w * 0.16f, h * 0.56f, w * 0.54f, h * 0.66f, w * 0.80f, h * 1.14f);
        shape.lineTo(-w * 0.10f, h * 1.14f);
        shape.close();
        paint.setShader(new LinearGradient(
                0f, h * 0.60f, w * 0.72f, h,
                new int[]{
                        Color.argb(215, Color.red(palette.glowBright), Color.green(palette.glowBright), Color.blue(palette.glowBright)),
                        Color.argb(145, Color.red(palette.glowSoft), Color.green(palette.glowSoft), Color.blue(palette.glowSoft)),
                        Color.argb(0, 0, 0, 0)
                },
                new float[]{0f, 0.45f, 1f},
                Shader.TileMode.CLAMP
        ));
        canvas.drawPath(shape, paint);

        paint.setShader(new LinearGradient(
                0f, h * 0.62f, 0f, h,
                new int[]{Color.TRANSPARENT, Color.argb(150, 0, 0, 0)},
                new float[]{0f, 1f},
                Shader.TileMode.CLAMP
        ));
        canvas.drawRect(bounds, paint);
    }
}
