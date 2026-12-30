package com.suspect2xx.aboutcards;

import android.app.ActivityManager;
import android.app.usage.StorageStatsManager;
import android.content.Context;
import android.os.Build;
import android.os.Environment;
import android.os.StatFs;
import android.os.storage.StorageManager;
import android.provider.Settings;
import android.util.DisplayMetrics;
import android.view.WindowManager;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.Locale;

public final class DeviceSpecs {

    public final String androidVersion;
    public final String osTitle;
    public final String osVersion;
    public final String statusText;
    public final String themeId;
    public final String deviceName;
    public final String storageText;
    public final float storageUsedRatio;
    public final String processor;
    public final String battery;
    public final String ramBase;
    public final String ramSwap;
    public final String cameras;
    public final String display;
    public final String modelLine;
    public final boolean showExtraRows;
    public final boolean showStockButton;
    public final boolean showSwapPill;
    public final String bannerImageBase64;

    public DeviceSpecs(
            String androidVersion,
            String osTitle,
            String osVersion,
            String statusText,
            String themeId,
            String deviceName,
            String storageText,
            float storageUsedRatio,
            String processor,
            String battery,
            String ramBase,
            String ramSwap,
            String cameras,
            String display,
            String modelLine,
            boolean showExtraRows,
            boolean showStockButton,
            boolean showSwapPill,
            String bannerImageBase64
    ) {
        this.androidVersion = androidVersion;
        this.osTitle = osTitle;
        this.osVersion = osVersion;
        this.statusText = statusText;
        this.themeId = themeId;
        this.deviceName = deviceName;
        this.storageText = storageText;
        this.storageUsedRatio = storageUsedRatio;
        this.processor = processor;
        this.battery = battery;
        this.ramBase = ramBase;
        this.ramSwap = ramSwap;
        this.cameras = cameras;
        this.display = display;
        this.modelLine = modelLine;
        this.showExtraRows = showExtraRows;
        this.showStockButton = showStockButton;
        this.showSwapPill = showSwapPill;
        this.bannerImageBase64 = bannerImageBase64 != null ? bannerImageBase64 : "";
    }

    public static DeviceSpecs resolve(Context context, ConfigStore config) {
        String androidVer = pick(config.androidVersion, Build.VERSION.RELEASE != null ? Build.VERSION.RELEASE : "11");
        String osTitle = pick(config.osTitle, "PixelExperience");
        String osVersion = pick(config.osVersion, "Plus 11.0");
        String statusText = pick(config.statusText, "Обновление не требуется");
        String themeId = pick(config.themeId, "emerald");

        String autoDevice = readDeviceName(context);
        String deviceName = pick(config.deviceName, autoDevice);

        long[] storage = readStorageBytes(context);
        long totalBytes = storage[0];
        long usedBytes = storage[1];
        float ratio = totalBytes > 0 ? Math.max(0.06f, Math.min(1.0f, (float) usedBytes / (float) totalBytes)) : 0.43f;
        String autoStorage = formatStorageGb(usedBytes) + " / " + formatStorageCapacityGb(totalBytes);
        String storageText = pick(config.storageText, autoStorage);

        String autoCpu = detectProcessor();
        String processor = pick(config.processor, autoCpu);

        String autoBattery = detectBattery(context);
        String battery = pick(config.battery, autoBattery);

        long[] mem = readMemoryBytes(context);
        String autoRam = formatRamGb(mem[0]);
        String ramBase = pick(config.ramBase, autoRam);
        String autoSwap = mem[1] > 64L * 1024L * 1024L ? formatRamGb(mem[1]) : "";
        String ramSwap = pick(config.ramSwap, autoSwap);

        String autoCameras = detectCameras();
        String cameras = pick(config.cameras, autoCameras);

        String autoDisplay = detectDisplay(context);
        String display = pick(config.display, autoDisplay);

        String autoModel = Build.MODEL + " • Android " + Build.VERSION.RELEASE;
        String modelLine = pick(config.modelLine, autoModel);

        return new DeviceSpecs(
                androidVer,
                osTitle,
                osVersion,
                statusText,
                themeId,
                deviceName,
                storageText,
                ratio,
                processor,
                battery,
                ramBase,
                ramSwap,
                cameras,
                display,
                modelLine,
                config.showExtraRows,
                config.showStockButton,
                config.showSwapPill,
                config.bannerImageBase64
        );
    }

    private static String pick(String overrideValue, String fallback) {
        if (overrideValue != null) {
            String trimmed = overrideValue.trim();
            if (!trimmed.isEmpty()) {
                return trimmed;
            }
        }
        return fallback;
    }

    public static boolean isHonor8X() {
        String model = (Build.MODEL != null ? Build.MODEL : "").toUpperCase(Locale.US);
        String device = (Build.DEVICE != null ? Build.DEVICE : "").toUpperCase(Locale.US);
        String product = (Build.PRODUCT != null ? Build.PRODUCT : "").toUpperCase(Locale.US);
        String hardware = (Build.HARDWARE != null ? Build.HARDWARE : "").toLowerCase(Locale.US);
        return model.contains("JSN-")
                || model.contains("HONOR 8X")
                || device.contains("JSN")
                || product.contains("JSN")
                || hardware.contains("kirin710");
    }

    private static String readDeviceName(Context context) {
        try {
            String globalName = Settings.Global.getString(context.getContentResolver(), "device_name");
            if (globalName != null && !globalName.trim().isEmpty()) {
                return globalName.trim();
            }
        } catch (Throwable ignored) {
        }
        if (isHonor8X()) {
            return "HONOR 8X";
        }
        String model = Build.MODEL != null ? Build.MODEL : "Android Device";
        return model;
    }

    private static long[] readStorageBytes(Context context) {
        try {
            StorageStatsManager ssm = (StorageStatsManager) context.getSystemService(Context.STORAGE_STATS_SERVICE);
            if (ssm != null) {
                long total = ssm.getTotalBytes(StorageManager.UUID_DEFAULT);
                long free = ssm.getFreeBytes(StorageManager.UUID_DEFAULT);
                if (total > 0L && free >= 0L && total >= free) {
                    return new long[]{total, total - free};
                }
            }
        } catch (Throwable ignored) {
        }

        try {
            StatFs stat = new StatFs(Environment.getDataDirectory().getPath());
            long dataTotal = stat.getTotalBytes();
            long dataAvail = stat.getAvailableBytes();
            long marketed = roundMarketedCapacityBytes(dataTotal);
            long used = Math.max(dataTotal - dataAvail, marketed - dataAvail);
            return new long[]{marketed, Math.max(0L, used)};
        } catch (Throwable ignored) {
            return new long[]{64_000_000_000L, 10_000_000_000L};
        }
    }

    private static long roundMarketedCapacityBytes(long rawBytes) {
        double gb = rawBytes / 1_000_000_000.0;
        if (gb <= 20) return 16_000_000_000L;
        if (gb <= 40) return 32_000_000_000L;
        if (gb <= 72) return 64_000_000_000L;
        if (gb <= 140) return 128_000_000_000L;
        if (gb <= 280) return 256_000_000_000L;
        if (gb <= 560) return 512_000_000_000L;
        return 1_000_000_000_000L;
    }

    private static String formatStorageGb(long bytes) {
        double gb = bytes / 1_000_000_000.0;
        if (gb >= 10.0) {
            return String.format(Locale.US, "%.0f ГБ", gb);
        }
        return String.format(Locale.US, "%.1f ГБ", gb);
    }

    private static String formatStorageCapacityGb(long bytes) {
        double gb = bytes / 1_000_000_000.0;
        if (gb <= 20) return "16 ГБ";
        if (gb <= 40) return "32 ГБ";
        if (gb <= 72) return "64 ГБ";
        if (gb <= 140) return "128 ГБ";
        if (gb <= 280) return "256 ГБ";
        if (gb <= 560) return "512 ГБ";
        return "1 ТБ";
    }

    private static long[] readMemoryBytes(Context context) {
        long totalRam = 0L;
        long swapTotal = 0L;
        try {
            ActivityManager am = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
            if (am != null) {
                ActivityManager.MemoryInfo info = new ActivityManager.MemoryInfo();
                am.getMemoryInfo(info);
                totalRam = info.totalMem;
            }
        } catch (Throwable ignored) {
        }
        try (BufferedReader br = new BufferedReader(new FileReader("/proc/meminfo"))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (totalRam == 0L && line.startsWith("MemTotal:")) {
                    totalRam = parseMeminfoKb(line) * 1024L;
                } else if (line.startsWith("SwapTotal:")) {
                    swapTotal = parseMeminfoKb(line) * 1024L;
                }
            }
        } catch (Throwable ignored) {
        }
        if (totalRam <= 0L) {
            totalRam = 4L * 1024L * 1024L * 1024L;
        }
        return new long[]{totalRam, swapTotal};
    }

    private static long parseMeminfoKb(String line) {
        String[] parts = line.trim().split("\\s+");
        if (parts.length >= 2) {
            try {
                return Long.parseLong(parts[1]);
            } catch (NumberFormatException ignored) {
            }
        }
        return 0L;
    }

    private static String formatRamGb(long bytes) {
        double gib = bytes / (1024.0 * 1024.0 * 1024.0);
        double rounded;
        if (gib >= 3.3 && gib <= 4.3) rounded = 4.0;
        else if (gib >= 5.2 && gib <= 6.3) rounded = 6.0;
        else if (gib >= 7.2 && gib <= 8.3) rounded = 8.0;
        else if (gib >= 10.8 && gib <= 12.4) rounded = 12.0;
        else if (gib >= 14.8 && gib <= 16.5) rounded = 16.0;
        else rounded = gib;
        return String.format(new Locale("ru", "RU"), "%.2f ГБ", rounded);
    }

    private static String detectProcessor() {
        if (isHonor8X()) {
            return "HiSilicon Kirin 710\nOcta-core";
        }
        try (BufferedReader br = new BufferedReader(new FileReader("/proc/cpuinfo"))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.startsWith("Hardware")) {
                    int idx = line.indexOf(':');
                    if (idx > 0) {
                        String hw = line.substring(idx + 1).trim();
                        if (!hw.isEmpty()) {
                            return hw + "\nOcta-core";
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        String hw = Build.HARDWARE != null && !Build.HARDWARE.isEmpty() ? Build.HARDWARE : Build.BOARD;
        return hw + "\nOcta-core";
    }

    private static String detectBattery(Context context) {
        if (isHonor8X()) {
            return "3750 мА·ч (ТИП)";
        }
        try {
            Class<?> ppClass = Class.forName("com.android.internal.os.PowerProfile");
            Object pp = ppClass.getConstructor(Context.class).newInstance(context);
            Object capObj = ppClass.getMethod("getBatteryCapacity").invoke(pp);
            if (capObj instanceof Number) {
                int cap = (int) Math.round(((Number) capObj).doubleValue());
                if (cap > 500) {
                    return cap + " мА·ч (ТИП)";
                }
            }
        } catch (Throwable ignored) {
        }
        return "3750 мА·ч (ТИП)";
    }

    private static String detectCameras() {
        if (isHonor8X()) {
            return "Фронтальная 16MP\nОсновная 20MP + 2MP";
        }
        return "Фронтальная 16MP\nОсновная 20MP + 2MP";
    }

    private static String detectDisplay(Context context) {
        if (isHonor8X()) {
            return "6.5\" IPS 1080×2340";
        }
        try {
            WindowManager wm = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
            if (wm != null) {
                DisplayMetrics dm = new DisplayMetrics();
                wm.getDefaultDisplay().getRealMetrics(dm);
                return dm.widthPixels + "×" + dm.heightPixels;
            }
        } catch (Throwable ignored) {
        }
        return "1080×2340";
    }
}
