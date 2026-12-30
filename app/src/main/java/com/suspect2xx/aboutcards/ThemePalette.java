package com.suspect2xx.aboutcards;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Color;

public final class ThemePalette {

    public final boolean isDark;
    public final int pageBg;
    public final int surface;
    public final int surfaceAlt;
    public final int navBg;
    public final int stroke;
    public final int divider;
    public final int textPrimary;
    public final int textSecondary;
    public final int textHint;
    public final int ripple;
    public final int statusBg;
    public final int statusFg;
    public final int statusText;
    public final int pillBg;
    public final int pillStroke;
    public final int pillText;
    public final int trackBg;
    public final int switchOffTrack;
    public final int switchOffThumb;

    private ThemePalette(boolean isDark) {
        this.isDark = isDark;
        if (isDark) {
            pageBg = Color.parseColor("#000000");
            surface = Color.parseColor("#16181B");
            surfaceAlt = Color.parseColor("#21252C");
            navBg = Color.parseColor("#14171B");
            stroke = Color.parseColor("#25282D");
            divider = Color.parseColor("#25282D");
            textPrimary = Color.parseColor("#F5F6F8");
            textSecondary = Color.parseColor("#8E9299");
            textHint = Color.parseColor("#5B616E");
            ripple = Color.argb(36, 255, 255, 255);
            statusBg = Color.parseColor("#163022");
            statusFg = Color.parseColor("#5CE092");
            statusText = Color.parseColor("#9DD8B5");
            pillBg = Color.parseColor("#1E2126");
            pillStroke = Color.parseColor("#5C616B");
            pillText = Color.parseColor("#A0A4AC");
            trackBg = Color.parseColor("#3A3D42");
            switchOffTrack = Color.parseColor("#2E333C");
            switchOffThumb = Color.parseColor("#9AA1AE");
        } else {
            pageBg = Color.parseColor("#F4F5F7");
            surface = Color.parseColor("#FFFFFF");
            surfaceAlt = Color.parseColor("#EEF0F4");
            navBg = Color.parseColor("#FFFFFF");
            stroke = Color.parseColor("#E5E8EE");
            divider = Color.parseColor("#E7EAEF");
            textPrimary = Color.parseColor("#14161A");
            textSecondary = Color.parseColor("#6D737E");
            textHint = Color.parseColor("#9AA0AB");
            ripple = Color.argb(24, 0, 0, 0);
            statusBg = Color.parseColor("#E3F7EC");
            statusFg = Color.parseColor("#148A4A");
            statusText = Color.parseColor("#2B6E47");
            pillBg = Color.parseColor("#F2F4F7");
            pillStroke = Color.parseColor("#C7CDD6");
            pillText = Color.parseColor("#5B616B");
            trackBg = Color.parseColor("#DFE3EA");
            switchOffTrack = Color.parseColor("#D8DCE3");
            switchOffThumb = Color.parseColor("#FFFFFF");
        }
    }

    public static boolean isSystemDark(Context context) {
        int uiMode = context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return uiMode == Configuration.UI_MODE_NIGHT_YES;
    }

    public static ThemePalette of(Context context) {
        return new ThemePalette(isSystemDark(context));
    }
}
