package com.suspect2xx.aboutcards;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public final class AboutCardsViewBuilder {

    public interface Callbacks {
        void onBannerClick();
        void onBannerLongClick();
        void onStockButtonClick();
        void onBackClick();
    }

    private AboutCardsViewBuilder() {
    }

    public static View build(Context context, DeviceSpecs specs, boolean showHeader, Callbacks callbacks) {
        return build(context, specs, showHeader, true, callbacks);
    }

    public static View build(Context context, DeviceSpecs specs, boolean showHeader, boolean animate, Callbacks callbacks) {
        ThemePalette p = ThemePalette.of(context);
        int accent = BannerBackgroundView.accentFor(specs.themeId);

        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(p.pageBg);
        root.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));

        if (showHeader) {
            LinearLayout header = new LinearLayout(context);
            header.setOrientation(LinearLayout.HORIZONTAL);
            header.setGravity(Gravity.CENTER_VERTICAL);
            header.setPadding(dp(context, 10), dp(context, 12), dp(context, 16), dp(context, 10));

            TextView backBtn = new TextView(context);
            backBtn.setText("←");
            backBtn.setTextColor(p.textPrimary);
            backBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
            backBtn.setGravity(Gravity.CENTER);
            backBtn.setBackground(createCircleRipple(p.ripple));
            LinearLayout.LayoutParams bbLp = new LinearLayout.LayoutParams(dp(context, 42), dp(context, 42));
            bbLp.rightMargin = dp(context, 6);
            backBtn.setLayoutParams(bbLp);
            backBtn.setOnClickListener(v -> {
                if (callbacks != null) callbacks.onBackClick();
            });
            header.addView(backBtn);

            TextView title = new TextView(context);
            title.setText("Об устройстве");
            title.setTextColor(p.textPrimary);
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
            title.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            header.addView(title);

            root.addView(header);
        }

        ScrollView scroll = new ScrollView(context);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_ALWAYS);
        scroll.setBackgroundColor(p.pageBg);

        LinearLayout content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(context, 16), dp(context, 8), dp(context, 16), dp(context, 32));

        FrameLayout banner = new FrameLayout(context);
        LinearLayout.LayoutParams bannerLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(context, 240)
        );
        bannerLp.bottomMargin = dp(context, 14);
        banner.setLayoutParams(bannerLp);
        banner.setClickable(true);
        banner.setFocusable(true);
        banner.setForeground(createRippleMask(dp(context, 26), Color.argb(38, 255, 255, 255)));
        banner.setOnClickListener(v -> {
            if (callbacks != null) callbacks.onBannerClick();
        });
        banner.setOnLongClickListener(v -> {
            if (callbacks != null) callbacks.onBannerLongClick();
            return true;
        });

        banner.addView(
                new BannerBackgroundView(context, specs.themeId, dp(context, 26), specs.bannerImageBase64),
                new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        );

        LinearLayout bannerText = new LinearLayout(context);
        bannerText.setOrientation(LinearLayout.VERTICAL);
        bannerText.setGravity(Gravity.CENTER_HORIZONTAL);
        bannerText.setPadding(dp(context, 22), dp(context, 26), dp(context, 22), dp(context, 18));

        TextView androidVer = new TextView(context);
        androidVer.setText(specs.androidVersion);
        androidVer.setTextColor(Color.argb(245, 255, 255, 255));
        androidVer.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        androidVer.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        androidVer.setLetterSpacing(0.06f);
        androidVer.setShadowLayer(8f, 0f, 1f, Color.argb(120, 0, 0, 0));
        androidVer.setGravity(Gravity.CENTER);
        androidVer.setPadding(dp(context, 14), dp(context, 4), dp(context, 14), dp(context, 4));
        androidVer.setOnClickListener(createEasterEggTapListener(context, specs.themeId));
        LinearLayout.LayoutParams avLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        avLp.bottomMargin = dp(context, 18);
        bannerText.addView(androidVer, avLp);

        TextView osTitle = new TextView(context);
        osTitle.setText(specs.osTitle);
        osTitle.setTextColor(Color.WHITE);
        osTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, specs.osTitle.length() > 13 ? 28 : 37);
        osTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        osTitle.setLetterSpacing(-0.025f);
        osTitle.setGravity(Gravity.CENTER);
        osTitle.setMaxLines(1);
        osTitle.setShadowLayer(12f, 0f, 3f, Color.argb(120, 0, 0, 0));
        bannerText.addView(osTitle);

        TextView osVer = new TextView(context);
        osVer.setText(specs.osVersion);
        osVer.setTextColor(Color.argb(236, 255, 255, 255));
        osVer.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        osVer.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        osVer.setLetterSpacing(0.03f);
        osVer.setShadowLayer(8f, 0f, 2f, Color.argb(110, 0, 0, 0));
        osVer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams ovLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ovLp.topMargin = dp(context, 6);
        bannerText.addView(osVer, ovLp);

        View spacer = new View(context);
        bannerText.addView(spacer, new LinearLayout.LayoutParams(0, 0, 1f));

        TextView status = new TextView(context);
        status.setText(specs.statusText);
        status.setTextColor(Color.WHITE);
        status.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16.5f);
        status.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        status.setGravity(Gravity.CENTER);
        status.setShadowLayer(10f, 0f, 2f, Color.argb(160, 0, 0, 0));
        bannerText.addView(status);

        banner.addView(bannerText, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        content.addView(banner);

        LinearLayout tileRow = new LinearLayout(context);
        tileRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams tileRowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tileRowLp.bottomMargin = dp(context, 14);
        tileRow.setLayoutParams(tileRowLp);

        LinearLayout deviceCard = createInteractiveCard(context, p, dp(context, 22));
        deviceCard.setOrientation(LinearLayout.VERTICAL);
        deviceCard.setPadding(dp(context, 18), dp(context, 18), dp(context, 18), dp(context, 18));
        LinearLayout.LayoutParams leftLp = new LinearLayout.LayoutParams(0, dp(context, 170), 1f);
        leftLp.rightMargin = dp(context, 7);
        deviceCard.setLayoutParams(leftLp);

        PhoneIconView icon = new PhoneIconView(context, accent);
        deviceCard.addView(icon, new LinearLayout.LayoutParams(dp(context, 28), dp(context, 34)));

        View leftSpacer = new View(context);
        deviceCard.addView(leftSpacer, new LinearLayout.LayoutParams(0, 0, 1f));

        TextView devLabel = new TextView(context);
        devLabel.setText("Имя\nустройства");
        devLabel.setTextColor(p.textSecondary);
        devLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        devLabel.setLineSpacing(dp(context, 2), 1.0f);
        LinearLayout.LayoutParams dlLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dlLp.bottomMargin = dp(context, 8);
        deviceCard.addView(devLabel, dlLp);

        TextView devVal = new TextView(context);
        devVal.setText(specs.deviceName);
        devVal.setTextColor(p.textPrimary);
        devVal.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        devVal.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        devVal.setMaxLines(1);
        devVal.setAutoSizeTextTypeUniformWithConfiguration(11, 16, 1, TypedValue.COMPLEX_UNIT_SP);
        deviceCard.addView(devVal, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        tileRow.addView(deviceCard);

        LinearLayout storageCard = createInteractiveCard(context, p, dp(context, 22));
        storageCard.setOrientation(LinearLayout.VERTICAL);
        storageCard.setPadding(dp(context, 18), dp(context, 24), dp(context, 18), dp(context, 18));
        LinearLayout.LayoutParams rightLp = new LinearLayout.LayoutParams(0, dp(context, 170), 1f);
        rightLp.leftMargin = dp(context, 7);
        storageCard.setLayoutParams(rightLp);

        StorageBarView storageBar = new StorageBarView(context, specs.storageUsedRatio, p.trackBg);
        LinearLayout.LayoutParams sbLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(context, 13));
        storageCard.addView(storageBar, sbLp);

        View rightSpacer = new View(context);
        storageCard.addView(rightSpacer, new LinearLayout.LayoutParams(0, 0, 1f));

        TextView storageLabel = new TextView(context);
        storageLabel.setText("Память");
        storageLabel.setTextColor(p.textSecondary);
        storageLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        LinearLayout.LayoutParams slLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slLp.bottomMargin = dp(context, 8);
        storageCard.addView(storageLabel, slLp);

        TextView storageVal = new TextView(context);
        storageVal.setText(specs.storageText);
        storageVal.setTextColor(p.textPrimary);
        storageVal.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        storageVal.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        storageVal.setMaxLines(1);
        storageVal.setAutoSizeTextTypeUniformWithConfiguration(10, 15, 1, TypedValue.COMPLEX_UNIT_SP);
        storageCard.addView(storageVal, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        tileRow.addView(storageCard);
        content.addView(tileRow);

        LinearLayout specsCard = createStaticCard(context, p, dp(context, 22));
        specsCard.setOrientation(LinearLayout.VERTICAL);
        specsCard.setPadding(dp(context, 18), dp(context, 4), dp(context, 18), dp(context, 4));

        addSpecRow(context, p, specsCard, "Процессор", specs.processor, true,
                createEasterEggTapListener(context, specs.themeId));
        addSpecRow(context, p, specsCard, "Батарея", specs.battery, true, null);
        addRamRow(context, p, specsCard, specs.ramBase, specs.showSwapPill ? specs.ramSwap : "", true);
        addSpecRow(context, p, specsCard, "Камеры", specs.cameras, specs.showExtraRows, null);
        if (specs.showExtraRows) {
            addSpecRow(context, p, specsCard, "Экран", specs.display, true, null);
            addSpecRow(context, p, specsCard, "Модель", specs.modelLine, false,
                    createEasterEggTapListener(context, specs.themeId));
        }

        content.addView(specsCard);

        if (specs.showStockButton) {
            LinearLayout stockRow = createInteractiveCard(context, p, dp(context, 18));
            stockRow.setOrientation(LinearLayout.HORIZONTAL);
            stockRow.setGravity(Gravity.CENTER_VERTICAL);
            stockRow.setPadding(dp(context, 18), dp(context, 16), dp(context, 18), dp(context, 16));
            LinearLayout.LayoutParams srLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            srLp.topMargin = dp(context, 14);
            stockRow.setLayoutParams(srLp);
            stockRow.setOnClickListener(v -> {
                if (callbacks != null) callbacks.onStockButtonClick();
            });

            TextView stockLabel = new TextView(context);
            stockLabel.setText("Классический экран (сток)");
            stockLabel.setTextColor(p.textPrimary);
            stockLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
            stockLabel.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            stockRow.addView(stockLabel, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView arrow = new TextView(context);
            arrow.setText("›");
            arrow.setTextColor(p.textSecondary);
            arrow.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
            stockRow.addView(arrow);

            content.addView(stockRow);
        }

        if (animate) {
            animateEnter(banner, 0L, dp(context, 14));
            animateEnter(tileRow, 60L, dp(context, 18));
            animateEnter(specsCard, 120L, dp(context, 22));
            if (specs.showStockButton && content.getChildCount() > 3) {
                animateEnter(content.getChildAt(3), 180L, dp(context, 22));
            }
        }

        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        return root;
    }

    private static void animateEnter(View view, long delayMs, int offsetPx) {
        view.setAlpha(0f);
        view.setTranslationY(offsetPx);
        view.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(delayMs)
                .setDuration(340L)
                .setInterpolator(new DecelerateInterpolator(2.2f))
                .start();
    }

    private static LinearLayout createStaticCard(Context context, ThemePalette p, int radiusPx) {
        LinearLayout card = new LinearLayout(context);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(p.surface);
        bg.setCornerRadius(radiusPx);
        bg.setStroke(Math.max(1, dp(context, 1) / 2), p.stroke);
        card.setBackground(bg);
        return card;
    }

    private static LinearLayout createInteractiveCard(Context context, ThemePalette p, int radiusPx) {
        LinearLayout card = new LinearLayout(context);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(p.surface);
        bg.setCornerRadius(radiusPx);
        bg.setStroke(Math.max(1, dp(context, 1) / 2), p.stroke);

        GradientDrawable mask = new GradientDrawable();
        mask.setColor(Color.WHITE);
        mask.setCornerRadius(radiusPx);

        RippleDrawable ripple = new RippleDrawable(ColorStateList.valueOf(p.ripple), bg, mask);
        card.setBackground(ripple);
        card.setClickable(true);
        card.setFocusable(true);
        return card;
    }

    private static Drawable createRippleMask(int radiusPx, int rippleColor) {
        GradientDrawable mask = new GradientDrawable();
        mask.setColor(Color.WHITE);
        mask.setCornerRadius(radiusPx);
        return new RippleDrawable(ColorStateList.valueOf(rippleColor), null, mask);
    }

    private static Drawable createCircleRipple(int rippleColor) {
        GradientDrawable mask = new GradientDrawable();
        mask.setShape(GradientDrawable.OVAL);
        mask.setColor(Color.WHITE);
        return new RippleDrawable(ColorStateList.valueOf(rippleColor), null, mask);
    }

    private static View.OnClickListener createEasterEggTapListener(Context context, String themeId) {
        final int[] count = {0};
        final long[] lastTap = {0L};
        return v -> {
            long now = SystemClock.uptimeMillis();
            if (now - lastTap[0] > 1600L) {
                count[0] = 0;
            }
            lastTap[0] = now;
            count[0]++;
            int left = 7 - count[0];
            if (left > 0 && left <= 3) {
                Toast.makeText(context, "Осталось " + left + " нажатия...", Toast.LENGTH_SHORT).show();
            } else if (left <= 0) {
                count[0] = 0;
                EasterEggDialog.show(context, themeId);
            }
        };
    }

    private static void addSpecRow(Context context, ThemePalette p, LinearLayout parent,
                                   String label, String value, boolean addDivider,
                                   View.OnClickListener onClick) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(context, 17), 0, dp(context, 17));
        if (onClick != null) {
            row.setClickable(true);
            row.setOnClickListener(onClick);
        }

        TextView left = new TextView(context);
        left.setText(label);
        left.setTextColor(p.textPrimary);
        left.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        left.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        LinearLayout.LayoutParams leftLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        leftLp.rightMargin = dp(context, 16);
        row.addView(left, leftLp);

        TextView right = new TextView(context);
        right.setText(value);
        right.setTextColor(p.textSecondary);
        right.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        right.setGravity(Gravity.END);
        right.setLineSpacing(dp(context, 2), 1.0f);
        row.addView(right, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        parent.addView(row);
        if (addDivider) {
            addDivider(context, p, parent);
        }
    }

    private static void addRamRow(Context context, ThemePalette p, LinearLayout parent,
                                  String ramBase, String ramSwap, boolean addDivider) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(context, 17), 0, dp(context, 17));

        TextView left = new TextView(context);
        left.setText("RAM");
        left.setTextColor(p.textPrimary);
        left.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        left.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        row.addView(left, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout rightGroup = new LinearLayout(context);
        rightGroup.setOrientation(LinearLayout.HORIZONTAL);
        rightGroup.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);

        boolean hasSwap = ramSwap != null && !ramSwap.isEmpty();
        TextView ramText = new TextView(context);
        ramText.setText(hasSwap ? (ramBase + " + ") : ramBase);
        ramText.setTextColor(p.textSecondary);
        ramText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        rightGroup.addView(ramText);

        if (hasSwap) {
            TextView pill = new TextView(context);
            pill.setText(ramSwap);
            pill.setTextColor(p.pillText);
            pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            pill.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            pill.setPadding(dp(context, 8), dp(context, 3), dp(context, 8), dp(context, 3));
            GradientDrawable pillBg = new GradientDrawable();
            pillBg.setColor(p.pillBg);
            pillBg.setCornerRadius(dp(context, 7));
            pillBg.setStroke(dp(context, 1), p.pillStroke);
            pill.setBackground(pillBg);
            rightGroup.addView(pill);

            TextView chevron = new TextView(context);
            chevron.setText("  ›");
            chevron.setTextColor(p.textSecondary);
            chevron.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19);
            rightGroup.addView(chevron);
        }

        row.addView(rightGroup, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        parent.addView(row);

        if (addDivider) {
            addDivider(context, p, parent);
        }
    }

    private static void addDivider(Context context, ThemePalette p, LinearLayout parent) {
        View div = new View(context);
        div.setBackgroundColor(p.divider);
        parent.addView(div, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(context, 1) / 2)));
    }

    public static int dp(Context context, int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, context.getResources().getDisplayMetrics()));
    }
}
