package com.suspect2xx.aboutcards;

import android.animation.ValueAnimator;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

public final class EasterEggDialog {

    private static final String[] CAPTIONS = {
            "Honor 8X • JSN-L21",
            "HiSilicon Kirin 710",
            "Android " + Build.VERSION.RELEASE,
            "2018",
            "Pixel Experience"
    };

    private EasterEggDialog() {
    }

    public static void show(Context context, String themeId) {
        final ThemePalette palette = ThemePalette.of(context);
        final int accent = BannerBackgroundView.accentFor(themeId);

        final Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        final FrameLayout root = new FrameLayout(context);
        root.setBackgroundColor(palette.isDark
                ? Color.argb(248, 0, 0, 0)
                : Color.argb(248, 246, 247, 249));
        root.setAlpha(0f);

        // Tap background anywhere to close softly
        root.setOnClickListener(v -> dismissSmoothly(root, dialog));

        LinearLayout center = new LinearLayout(context);
        center.setOrientation(LinearLayout.VERTICAL);
        center.setGravity(Gravity.CENTER);
        center.setPadding(dp(context, 32), dp(context, 32), dp(context, 32), dp(context, 32));

        final MinimalDialView dial = new MinimalDialView(context, palette, accent);
        int dialSize = dp(context, 210);
        LinearLayout.LayoutParams dLp = new LinearLayout.LayoutParams(dialSize, dialSize);
        dLp.bottomMargin = dp(context, 32);
        center.addView(dial, dLp);

        final TextView title = new TextView(context);
        title.setText(Build.VERSION.RELEASE);
        title.setTextColor(palette.textPrimary);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 42);
        title.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
        title.setLetterSpacing(-0.02f);
        title.setGravity(Gravity.CENTER);
        center.addView(title);

        final TextView caption = new TextView(context);
        caption.setText(DeviceSpecs.isHonor8X() ? CAPTIONS[0] : (Build.MODEL + " • Android " + Build.VERSION.RELEASE));
        caption.setTextColor(palette.textSecondary);
        caption.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        caption.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        caption.setLetterSpacing(0.06f);
        caption.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cLp.topMargin = dp(context, 8);
        center.addView(caption, cLp);

        final int[] step = {0};
        dial.setOnStepListener(() -> {
            dial.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            step[0]++;
            final String next = CAPTIONS[step[0] % CAPTIONS.length];
            caption.animate().alpha(0f).setDuration(110L).withEndAction(() -> {
                caption.setText(next);
                caption.animate().alpha(1f).setDuration(190L).start();
            }).start();
        });

        root.addView(center, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        dialog.setContentView(root);
        Window w = dialog.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        }

        dialog.show();
        root.animate().alpha(1f).setDuration(240L).setInterpolator(new DecelerateInterpolator()).start();
    }

    private static void dismissSmoothly(View root, Dialog dialog) {
        root.animate().alpha(0f).setDuration(180L).withEndAction(() -> {
            if (dialog.isShowing()) {
                dialog.dismiss();
            }
        }).start();
    }

    private static int dp(Context ctx, int v) {
        return AboutCardsViewBuilder.dp(ctx, v);
    }

    private static final class MinimalDialView extends View {
        interface OnStepListener {
            void onStep();
        }

        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final ThemePalette palette;
        private final int accent;
        private float rotationDeg = -45f;
        private float targetDeg = -45f;
        private float scaleFactor = 1f;
        private ValueAnimator rotAnim;
        private OnStepListener listener;

        MinimalDialView(Context context, ThemePalette palette, int accent) {
            super(context);
            this.palette = palette;
            this.accent = accent;
            setClickable(true);
        }

        void setOnStepListener(OnStepListener listener) {
            this.listener = listener;
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                animateScale(0.95f, 110L);
                return true;
            } else if (event.getAction() == MotionEvent.ACTION_UP) {
                animateScale(1f, 200L);
                advanceDial();
                if (listener != null) listener.onStep();
                return true;
            } else if (event.getAction() == MotionEvent.ACTION_CANCEL) {
                animateScale(1f, 160L);
                return true;
            }
            return super.onTouchEvent(event);
        }

        private void animateScale(float to, long duration) {
            ValueAnimator a = ValueAnimator.ofFloat(scaleFactor, to);
            a.setDuration(duration);
            a.setInterpolator(new DecelerateInterpolator(2.0f));
            a.addUpdateListener(an -> {
                scaleFactor = (float) an.getAnimatedValue();
                invalidate();
            });
            a.start();
        }

        private void advanceDial() {
            if (rotAnim != null && rotAnim.isRunning()) {
                rotAnim.cancel();
            }
            float start = rotationDeg;
            targetDeg += 45f;
            rotAnim = ValueAnimator.ofFloat(start, targetDeg);
            rotAnim.setDuration(320L);
            rotAnim.setInterpolator(new DecelerateInterpolator(2.4f));
            rotAnim.addUpdateListener(an -> {
                rotationDeg = (float) an.getAnimatedValue();
                invalidate();
            });
            rotAnim.start();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth();
            float h = getHeight();
            float cx = w / 2f;
            float cy = h / 2f;
            float r = Math.min(w, h) * 0.44f * scaleFactor;

            // Hairline outer circle
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(2f, w * 0.008f));
            paint.setColor(palette.isDark ? Color.argb(52, 255, 255, 255) : Color.argb(45, 0, 0, 0));
            canvas.drawCircle(cx, cy, r, paint);

            // Subtle 12-hour watch tick marks
            paint.setStrokeCap(Paint.Cap.ROUND);
            for (int i = 0; i < 12; i++) {
                double rad = Math.toRadians(i * 30.0);
                boolean major = (i % 3 == 0);
                float inner = r * (major ? 0.84f : 0.90f);
                float outer = r * 0.94f;
                paint.setStrokeWidth(major ? Math.max(2.5f, w * 0.01f) : Math.max(1.5f, w * 0.006f));
                paint.setColor(palette.isDark
                        ? Color.argb(major ? 140 : 60, 255, 255, 255)
                        : Color.argb(major ? 120 : 50, 0, 0, 0));
                canvas.drawLine(
                        cx + (float) Math.cos(rad) * inner,
                        cy + (float) Math.sin(rad) * inner,
                        cx + (float) Math.cos(rad) * outer,
                        cy + (float) Math.sin(rad) * outer,
                        paint
                );
            }

            // Inner soft ring
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(1.5f, w * 0.005f));
            paint.setColor(palette.isDark ? Color.argb(26, 255, 255, 255) : Color.argb(22, 0, 0, 0));
            canvas.drawCircle(cx, cy, r * 0.56f, paint);

            // Minimal rotating accent needle
            double handRad = Math.toRadians(rotationDeg);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(4f, w * 0.018f));
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setColor(accent);
            canvas.drawLine(
                    cx,
                    cy,
                    cx + (float) Math.cos(handRad) * (r * 0.66f),
                    cy + (float) Math.sin(handRad) * (r * 0.66f),
                    paint
            );

            // Clean center dot
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(palette.textPrimary);
            canvas.drawCircle(cx, cy, Math.max(5f, w * 0.024f), paint);
        }
    }
}
