package com.suspect2xx.aboutcards;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;

import de.robv.android.xposed.XSharedPreferences;

public final class ConfigStore {

    public static final String PACKAGE_NAME = "com.suspect2xx.aboutcards";
    public static final String PREFS_NAME = "about_cards_prefs";

    public static final String KEY_ANDROID_VERSION = "android_version";
    public static final String KEY_OS_TITLE = "os_title";
    public static final String KEY_OS_VERSION = "os_version";
    public static final String KEY_STATUS_TEXT = "status_text";
    public static final String KEY_THEME_ID = "theme_id";
    public static final String KEY_DEVICE_NAME = "device_name";
    public static final String KEY_STORAGE_TEXT = "storage_text";
    public static final String KEY_PROCESSOR = "processor";
    public static final String KEY_BATTERY = "battery";
    public static final String KEY_RAM_BASE = "ram_base";
    public static final String KEY_RAM_SWAP = "ram_swap";
    public static final String KEY_CAMERAS = "cameras";
    public static final String KEY_DISPLAY = "display";
    public static final String KEY_MODEL_LINE = "model_line";
    public static final String KEY_SHOW_EXTRA_ROWS = "show_extra_rows";
    public static final String KEY_SHOW_STOCK_BUTTON = "show_stock_button";
    public static final String KEY_SHOW_SWAP_PILL = "show_swap_pill";
    public static final String KEY_BANNER_IMAGE_B64 = "banner_image_b64";

    public String androidVersion = "";
    public String osTitle = "";
    public String osVersion = "";
    public String statusText = "";
    public String themeId = "emerald";
    public String deviceName = "";
    public String storageText = "";
    public String processor = "";
    public String battery = "";
    public String ramBase = "";
    public String ramSwap = "";
    public String cameras = "";
    public String display = "";
    public String modelLine = "";
    public boolean showExtraRows = true;
    public boolean showStockButton = true;
    public boolean showSwapPill = true;
    public String bannerImageBase64 = "";

    public static ConfigStore loadFromXposed() {
        ConfigStore store = new ConfigStore();
        try {
            XSharedPreferences prefs = new XSharedPreferences(PACKAGE_NAME, PREFS_NAME);
            prefs.reload();
            store.androidVersion = prefs.getString(KEY_ANDROID_VERSION, "");
            store.osTitle = prefs.getString(KEY_OS_TITLE, "");
            store.osVersion = prefs.getString(KEY_OS_VERSION, "");
            store.statusText = prefs.getString(KEY_STATUS_TEXT, "");
            store.themeId = prefs.getString(KEY_THEME_ID, "emerald");
            store.deviceName = prefs.getString(KEY_DEVICE_NAME, "");
            store.storageText = prefs.getString(KEY_STORAGE_TEXT, "");
            store.processor = prefs.getString(KEY_PROCESSOR, "");
            store.battery = prefs.getString(KEY_BATTERY, "");
            store.ramBase = prefs.getString(KEY_RAM_BASE, "");
            store.ramSwap = prefs.getString(KEY_RAM_SWAP, "");
            store.cameras = prefs.getString(KEY_CAMERAS, "");
            store.display = prefs.getString(KEY_DISPLAY, "");
            store.modelLine = prefs.getString(KEY_MODEL_LINE, "");
            store.showExtraRows = prefs.getBoolean(KEY_SHOW_EXTRA_ROWS, true);
            store.showStockButton = prefs.getBoolean(KEY_SHOW_STOCK_BUTTON, true);
            store.showSwapPill = prefs.getBoolean(KEY_SHOW_SWAP_PILL, true);
            store.bannerImageBase64 = prefs.getString(KEY_BANNER_IMAGE_B64, "");
        } catch (Throwable ignored) {
        }
        return store;
    }

    @SuppressLint("WorldReadableFiles")
    @SuppressWarnings("deprecation")
    public static SharedPreferences openWritablePrefs(Context context) {
        try {
            return context.getSharedPreferences(PREFS_NAME, Context.MODE_WORLD_READABLE);
        } catch (SecurityException ignored) {
            return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        }
    }

    public static ConfigStore loadFromContext(Context context) {
        ConfigStore store = new ConfigStore();
        SharedPreferences prefs = openWritablePrefs(context);
        store.androidVersion = prefs.getString(KEY_ANDROID_VERSION, "");
        store.osTitle = prefs.getString(KEY_OS_TITLE, "");
        store.osVersion = prefs.getString(KEY_OS_VERSION, "");
        store.statusText = prefs.getString(KEY_STATUS_TEXT, "");
        store.themeId = prefs.getString(KEY_THEME_ID, "emerald");
        store.deviceName = prefs.getString(KEY_DEVICE_NAME, "");
        store.storageText = prefs.getString(KEY_STORAGE_TEXT, "");
        store.processor = prefs.getString(KEY_PROCESSOR, "");
        store.battery = prefs.getString(KEY_BATTERY, "");
        store.ramBase = prefs.getString(KEY_RAM_BASE, "");
        store.ramSwap = prefs.getString(KEY_RAM_SWAP, "");
        store.cameras = prefs.getString(KEY_CAMERAS, "");
        store.display = prefs.getString(KEY_DISPLAY, "");
        store.modelLine = prefs.getString(KEY_MODEL_LINE, "");
        store.showExtraRows = prefs.getBoolean(KEY_SHOW_EXTRA_ROWS, true);
        store.showStockButton = prefs.getBoolean(KEY_SHOW_STOCK_BUTTON, true);
        store.showSwapPill = prefs.getBoolean(KEY_SHOW_SWAP_PILL, true);
        store.bannerImageBase64 = prefs.getString(KEY_BANNER_IMAGE_B64, "");
        return store;
    }

    public void saveToContext(Context context) {
        SharedPreferences.Editor editor = openWritablePrefs(context).edit();
        editor.putString(KEY_ANDROID_VERSION, androidVersion);
        editor.putString(KEY_OS_TITLE, osTitle);
        editor.putString(KEY_OS_VERSION, osVersion);
        editor.putString(KEY_STATUS_TEXT, statusText);
        editor.putString(KEY_THEME_ID, themeId);
        editor.putString(KEY_DEVICE_NAME, deviceName);
        editor.putString(KEY_STORAGE_TEXT, storageText);
        editor.putString(KEY_PROCESSOR, processor);
        editor.putString(KEY_BATTERY, battery);
        editor.putString(KEY_RAM_BASE, ramBase);
        editor.putString(KEY_RAM_SWAP, ramSwap);
        editor.putString(KEY_CAMERAS, cameras);
        editor.putString(KEY_DISPLAY, display);
        editor.putString(KEY_MODEL_LINE, modelLine);
        editor.putBoolean(KEY_SHOW_EXTRA_ROWS, showExtraRows);
        editor.putBoolean(KEY_SHOW_STOCK_BUTTON, showStockButton);
        editor.putBoolean(KEY_SHOW_SWAP_PILL, showSwapPill);
        editor.putString(KEY_BANNER_IMAGE_B64, bannerImageBase64 != null ? bannerImageBase64 : "");
        editor.apply();
    }

    public static void resetDefaults(Context context) {
        SharedPreferences.Editor editor = openWritablePrefs(context).edit();
        editor.clear();
        editor.apply();
    }
}
