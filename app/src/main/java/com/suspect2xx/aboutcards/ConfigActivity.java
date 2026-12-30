package com.suspect2xx.aboutcards;

import android.app.Activity;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Base64;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.animation.DecelerateInterpolator;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

public final class ConfigActivity extends Activity {

    private static final int REQ_PICK_IMAGE = 1042;

    private static final String[] THEME_IDS = {"emerald", "ocean", "sunset", "amethyst", "graphite"};
    private static final String[] THEME_LABELS = {"Изумруд", "Океан", "Закат", "Аметист", "Графит"};

    private static final String[] NAV_ICONS = {"◉", "◐", "▤", "⚙"};
    private static final String[] NAV_LABELS = {"Обзор", "Баннер", "Спеки", "Опции"};

    private ThemePalette p;

    private FrameLayout pageContainer;
    private View[] pages = new View[4];
    private View[] navPills = new View[4];
    private TextView[] navIcons = new TextView[4];
    private TextView[] navTexts = new TextView[4];

    private FrameLayout miniBannerHolder;
    private TextView bannerImageStatus;
    private View removeImageBtn;
    private LinearLayout[] themeCards = new LinearLayout[THEME_IDS.length];
    private TextView[] themeChecks = new TextView[THEME_IDS.length];

    private EditText etAndroidVer;
    private EditText etOsTitle;
    private EditText etOsVersion;
    private EditText etStatus;
    private EditText etDeviceName;
    private EditText etStorage;
    private EditText etProcessor;
    private EditText etBattery;
    private EditText etRamBase;
    private EditText etRamSwap;
    private EditText etCameras;
    private EditText etDisplay;
    private EditText etModel;

    private boolean showExtraRows = true;
    private boolean showStockButton = true;
    private boolean showSwapPill = true;
    private String selectedTheme = "emerald";
    private String bannerImageBase64 = "";

    private SwitchView swExtra;
    private SwitchView swStock;
    private SwitchView swSwap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        p = ThemePalette.of(this);
        applySystemBars(getWindow(), p);

        ConfigStore cfg = ConfigStore.loadFromContext(this);
        selectedTheme = (cfg.themeId != null && !cfg.themeId.isEmpty()) ? cfg.themeId : "emerald";
        showExtraRows = cfg.showExtraRows;
        showStockButton = cfg.showStockButton;
        showSwapPill = cfg.showSwapPill;
        bannerImageBase64 = cfg.bannerImageBase64 != null ? cfg.bannerImageBase64 : "";

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(p.pageBg);

        root.addView(buildTopBar());

        pageContainer = new FrameLayout(this);
        root.addView(pageContainer, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        pages[0] = buildOverviewPage();
        pages[1] = buildBannerPage(cfg);
        pages[2] = buildSpecsPage(cfg);
        pages[3] = buildOptionsPage();

        for (int i = 0; i < pages.length; i++) {
            pages[i].setVisibility(i == 0 ? View.VISIBLE : View.GONE);
            pageContainer.addView(pages[i], new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        }

        root.addView(buildBottomNav());

        setContentView(root);
        selectTab(0, false);
        refreshMiniBanner();
        refreshImageStatus();
    }

    @SuppressWarnings("deprecation")
    public static void applySystemBars(Window w, ThemePalette p) {
        if (w == null) return;
        w.setStatusBarColor(p.pageBg);
        w.setNavigationBarColor(p.navBg);
        View decor = w.getDecorView();
        if (decor != null) {
            int flags = decor.getSystemUiVisibility();
            if (!p.isDark) {
                flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            } else {
                flags &= ~(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
            }
            decor.setSystemUiVisibility(flags);
        }
    }

    private View buildTopBar() {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(20), dp(18), dp(16), dp(12));

        LinearLayout titleCol = new LinearLayout(this);
        titleCol.setOrientation(LinearLayout.VERTICAL);
        titleCol.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView title = new TextView(this);
        title.setText("AboutDevice Cards");
        title.setTextColor(p.textPrimary);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 23);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        titleCol.addView(title);

        TextView sub = new TextView(this);
        sub.setText("1.0 • " + (p.isDark ? "Тёмная тема" : "Светлая тема"));
        sub.setTextColor(p.textSecondary);
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        titleCol.addView(sub);

        bar.addView(titleCol);

        TextView savePill = new TextView(this);
        savePill.setText("Сохранить");
        savePill.setTextColor(p.isDark ? Color.parseColor("#0A1F13") : Color.WHITE);
        savePill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        savePill.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        savePill.setPadding(dp(16), dp(9), dp(16), dp(9));
        savePill.setBackground(createRipple(dp(20), p.statusFg, Color.argb(45, 0, 0, 0)));
        savePill.setOnClickListener(v -> {
            saveCurrent();
            Toast.makeText(this, "Сохранено! Нажмите «Применить», чтобы перезапустить Настройки.", Toast.LENGTH_SHORT).show();
        });
        bar.addView(savePill);

        return bar;
    }

    private View buildOverviewPage() {
        ScrollView scroll = makePageScroll();
        LinearLayout col = makePageColumn();

        LinearLayout statusCard = new LinearLayout(this);
        statusCard.setOrientation(LinearLayout.HORIZONTAL);
        statusCard.setGravity(Gravity.CENTER_VERTICAL);
        statusCard.setPadding(dp(18), dp(16), dp(18), dp(16));
        GradientDrawable sbg = new GradientDrawable();
        sbg.setColor(p.statusBg);
        sbg.setCornerRadius(dp(24));
        statusCard.setBackground(sbg);
        LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sLp.bottomMargin = dp(14);
        statusCard.setLayoutParams(sLp);

        TextView badge = new TextView(this);
        badge.setText("✓");
        badge.setTextColor(p.isDark ? Color.parseColor("#0A1F13") : Color.WHITE);
        badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        badge.setTypeface(Typeface.DEFAULT_BOLD);
        badge.setGravity(Gravity.CENTER);
        GradientDrawable badgeBg = new GradientDrawable();
        badgeBg.setShape(GradientDrawable.OVAL);
        badgeBg.setColor(p.statusFg);
        badge.setBackground(badgeBg);
        LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(dp(38), dp(38));
        bLp.rightMargin = dp(14);
        statusCard.addView(badge, bLp);

        LinearLayout stCol = new LinearLayout(this);
        stCol.setOrientation(LinearLayout.VERTICAL);
        TextView stTitle = new TextView(this);
        stTitle.setText("Модуль готов к работе");
        stTitle.setTextColor(p.statusFg);
        stTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        stTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        stCol.addView(stTitle);

        TextView stDesc = new TextView(this);
        String hwLabel = DeviceSpecs.isHonor8X() ? "Honor 8X (Kirin 710)" : Build.MODEL;
        stDesc.setText(hwLabel + " • Android " + Build.VERSION.RELEASE + " • Scope: Настройки");
        stDesc.setTextColor(p.statusText);
        stDesc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        stCol.addView(stDesc);
        statusCard.addView(stCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        col.addView(statusCard);

        LinearLayout previewWrap = makeCard();
        previewWrap.setPadding(dp(14), dp(14), dp(14), dp(14));

        LinearLayout previewHeader = new LinearLayout(this);
        previewHeader.setOrientation(LinearLayout.HORIZONTAL);
        previewHeader.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams phLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        phLp.bottomMargin = dp(10);
        previewHeader.setLayoutParams(phLp);

        TextView pTitle = new TextView(this);
        pTitle.setText("Живой предпросмотр");
        pTitle.setTextColor(p.textPrimary);
        pTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        pTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        previewHeader.addView(pTitle, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView openFull = new TextView(this);
        openFull.setText("На весь экран ›");
        openFull.setTextColor(p.statusFg);
        openFull.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        openFull.setPadding(dp(8), dp(4), dp(4), dp(4));
        openFull.setOnClickListener(v -> {
            saveCurrent();
            startActivity(new Intent(this, PreviewActivity.class));
        });
        previewHeader.addView(openFull);
        previewWrap.addView(previewHeader);

        miniBannerHolder = new FrameLayout(this);
        miniBannerHolder.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(150)));
        previewWrap.addView(miniBannerHolder);
        col.addView(previewWrap);

        LinearLayout actionsCard = makeCard();
        actionsCard.setPadding(dp(6), dp(6), dp(6), dp(6));

        addActionRow(actionsCard, "↻", "Применить и перезапустить Настройки",
                "Сохраняет конфиг и выполняет force-stop com.android.settings", true, v -> {
                    saveCurrent();
                    restartSettingsApp();
                });

        addActionRow(actionsCard, "▤", "Открыть «О телефоне»",
                "Сразу перейти к экрану карточек в настройках", true, v -> {
                    saveCurrent();
                    try {
                        Intent i = new Intent("android.settings.DEVICE_INFO_SETTINGS");
                        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(i);
                    } catch (Throwable ignored) {
                        Toast.makeText(this, "Не удалось открыть Настройки", Toast.LENGTH_SHORT).show();
                    }
                });

        addActionRow(actionsCard, "◈", "Полноэкранный предпросмотр",
                "Оценить все карточки в текущей теме системы", false, v -> {
                    saveCurrent();
                    startActivity(new Intent(this, PreviewActivity.class));
                });

        col.addView(actionsCard);

        LinearLayout infoCard = makeCard();
        infoCard.setPadding(dp(18), dp(14), dp(18), dp(14));
        addInfoKV(infoCard, "Автор", "suspect2xx", true);
        addInfoKV(infoCard, "Версия", "1.0", true);
        addInfoKV(infoCard, "Пакет", ConfigStore.PACKAGE_NAME, true);
        addInfoKV(infoCard, "Scope", "com.android.settings", true);
        TextView gh = addInfoKVReturn(infoCard, "GitHub", "github.com/suspect2xx/AboutDeviceCards", false);
        gh.setTextColor(p.statusFg);
        gh.setOnClickListener(v -> {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/suspect2xx/AboutDeviceCards")));
            } catch (Throwable ignored) {
            }
        });
        col.addView(infoCard);

        scroll.addView(col);
        return scroll;
    }

    private View buildBannerPage(ConfigStore cfg) {
        ScrollView scroll = makePageScroll();
        LinearLayout col = makePageColumn();

        LinearLayout imageCard = makeCard();
        imageCard.setPadding(dp(6), dp(14), dp(6), dp(6));
        addCardHeader(imageCard, "Фоновая картинка баннера", "Отображается под названием системы");

        bannerImageStatus = new TextView(this);
        bannerImageStatus.setTextColor(p.textSecondary);
        bannerImageStatus.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        bannerImageStatus.setPadding(dp(12), 0, dp(12), dp(8));
        imageCard.addView(bannerImageStatus);

        addActionRow(imageCard, "🖼", "Выбрать свою картинку",
                "Откроет галерею, обрежет и сохранит фон прямо в конфиг", true, v -> openImagePicker());

        removeImageBtn = addActionRowReturn(imageCard, "✕", "Убрать картинку",
                "Вернуть градиентную тему баннера", false, v -> {
                    bannerImageBase64 = "";
                    saveCurrent();
                    refreshImageStatus();
                    refreshMiniBanner();
                    Toast.makeText(this, "Фоновая картинка удалена", Toast.LENGTH_SHORT).show();
                });

        col.addView(imageCard);

        LinearLayout themeWrap = makeCard();
        addCardHeader(themeWrap, "Цвет градиента (если без картинки)", "Также задаёт акцент иконки телефона");

        LinearLayout grid = new LinearLayout(this);
        grid.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < THEME_IDS.length; i++) {
            final int idx = i;
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setGravity(Gravity.CENTER_HORIZONTAL);
            card.setPadding(dp(4), dp(4), dp(4), dp(8));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i > 0) lp.leftMargin = dp(6);
            card.setLayoutParams(lp);
            card.setClickable(true);
            card.setFocusable(true);

            FrameLayout swatch = new FrameLayout(this);
            swatch.addView(new BannerBackgroundView(this, THEME_IDS[i], dp(12)),
                    new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(48)));

            TextView check = new TextView(this);
            check.setText("✓");
            check.setTextColor(Color.WHITE);
            check.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            check.setTypeface(Typeface.DEFAULT_BOLD);
            check.setGravity(Gravity.CENTER);
            swatch.addView(check, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

            card.addView(swatch, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(48)));

            TextView lbl = new TextView(this);
            lbl.setText(THEME_LABELS[i]);
            lbl.setTextColor(p.textSecondary);
            lbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
            lbl.setGravity(Gravity.CENTER);
            lbl.setSingleLine(true);
            lbl.setAutoSizeTextTypeUniformWithConfiguration(7, 11, 1, TypedValue.COMPLEX_UNIT_SP);
            LinearLayout.LayoutParams lLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lLp.topMargin = dp(5);
            card.addView(lbl, lLp);

            card.setOnClickListener(v -> {
                selectedTheme = THEME_IDS[idx];
                refreshThemeCards();
                refreshMiniBanner();
            });

            themeCards[i] = card;
            themeChecks[i] = check;
            grid.addView(card);
        }
        themeWrap.addView(grid);
        col.addView(themeWrap);

        LinearLayout fieldsCard = makeCard();
        addCardHeader(fieldsCard, "Тексты баннера", "Оставьте пустым для значения по умолчанию");

        etAndroidVer = addOutlinedField(fieldsCard, "Цифра версии Android (вверху)", "Авто: " + Build.VERSION.RELEASE, cfg.androidVersion, false);
        etOsTitle = addOutlinedField(fieldsCard, "Название прошивки", "PixelExperience (или realme UI)", cfg.osTitle, false);
        etOsVersion = addOutlinedField(fieldsCard, "Версия / подпись", "Plus 11.0 (или 7.0)", cfg.osVersion, false);
        etStatus = addOutlinedField(fieldsCard, "Статус внизу", "Обновление не требуется", cfg.statusText, false);

        TextWatcher liveWatcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                refreshMiniBanner();
            }
        };
        etAndroidVer.addTextChangedListener(liveWatcher);
        etOsTitle.addTextChangedListener(liveWatcher);
        etOsVersion.addTextChangedListener(liveWatcher);
        etStatus.addTextChangedListener(liveWatcher);

        col.addView(fieldsCard);
        scroll.addView(col);
        refreshThemeCards();
        return scroll;
    }

    private View buildSpecsPage(ConfigStore cfg) {
        ScrollView scroll = makePageScroll();
        LinearLayout col = makePageColumn();

        LinearLayout card = makeCard();
        addCardHeader(card, "Переопределение характеристик", "Пустое поле = реальные данные Honor 8X");

        etDeviceName = addOutlinedField(card, "Имя устройства", "HONOR 8X", cfg.deviceName, false);
        etStorage = addOutlinedField(card, "Память", "Авто (StatFs /data)", cfg.storageText, false);
        etProcessor = addOutlinedField(card, "Процессор", "HiSilicon Kirin 710\nOcta-core", cfg.processor, true);
        etBattery = addOutlinedField(card, "Батарея", "3750 мА·ч (ТИП)", cfg.battery, false);
        etRamBase = addOutlinedField(card, "RAM (основная)", "Авто (например: 4,00 ГБ)", cfg.ramBase, false);
        etRamSwap = addOutlinedField(card, "RAM + (рамка swap / zRAM)", "Авто (скрыто если нет swap)", cfg.ramSwap, false);
        etCameras = addOutlinedField(card, "Камеры", "Фронтальная 16MP\nОсновная 20MP + 2MP", cfg.cameras, true);
        etDisplay = addOutlinedField(card, "Экран", "6.5\" IPS 1080×2340", cfg.display, false);
        etModel = addOutlinedField(card, "Модель / Android", "JSN-L21 • Android 11", cfg.modelLine, false);

        col.addView(card);
        scroll.addView(col);
        return scroll;
    }

    private View buildOptionsPage() {
        ScrollView scroll = makePageScroll();
        LinearLayout col = makePageColumn();

        LinearLayout toggleCard = makeCard();
        addCardHeader(toggleCard, "Поведение и отображение", "Включайте или скрывайте отдельные элементы");

        swSwap = addSwitchRow(toggleCard, "Рамка «+ swap» в RAM",
                "Показывать дополнительную память рядом с основной", showSwapPill, true, v -> showSwapPill = v);
        swExtra = addSwitchRow(toggleCard, "Строки «Экран» и «Модель»",
                "Добавить дополнительные строки в нижнюю карточку", showExtraRows, true, v -> showExtraRows = v);
        swStock = addSwitchRow(toggleCard, "Кнопка «Классический экран»",
                "Быстрый переход к стоковой вкладке Pixel Experience", showStockButton, false, v -> showStockButton = v);

        col.addView(toggleCard);

        LinearLayout maintCard = makeCard();
        maintCard.setPadding(dp(6), dp(14), dp(6), dp(6));
        addCardHeader(maintCard, "Обслуживание", null);

        addActionRow(maintCard, "↻", "Сохранить и перезапустить Настройки",
                "Применить изменения через root (force-stop)", true, v -> {
                    saveCurrent();
                    restartSettingsApp();
                });

        addActionRow(maintCard, "⌫", "Сбросить все поля",
                "Вернуть реальные характеристики Honor 8X по умолчанию", false, v -> {
                    ConfigStore.resetDefaults(this);
                    selectedTheme = "emerald";
                    bannerImageBase64 = "";
                    etAndroidVer.setText("");
                    etOsTitle.setText("");
                    etOsVersion.setText("");
                    etStatus.setText("");
                    etDeviceName.setText("");
                    etStorage.setText("");
                    etProcessor.setText("");
                    etBattery.setText("");
                    etRamBase.setText("");
                    etRamSwap.setText("");
                    etCameras.setText("");
                    etDisplay.setText("");
                    etModel.setText("");
                    showExtraRows = true;
                    showStockButton = true;
                    showSwapPill = true;
                    swExtra.setChecked(true);
                    swStock.setChecked(true);
                    swSwap.setChecked(true);
                    refreshThemeCards();
                    refreshImageStatus();
                    refreshMiniBanner();
                    Toast.makeText(this, "Сброшено к реальным спекам Honor 8X", Toast.LENGTH_SHORT).show();
                });

        col.addView(maintCard);
        scroll.addView(col);
        return scroll;
    }

    private View buildBottomNav() {
        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setBackgroundColor(p.navBg);
        nav.setPadding(dp(8), dp(8), dp(8), dp(10));

        for (int i = 0; i < NAV_LABELS.length; i++) {
            final int idx = i;
            LinearLayout item = new LinearLayout(this);
            item.setOrientation(LinearLayout.VERTICAL);
            item.setGravity(Gravity.CENTER_HORIZONTAL);
            item.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            item.setClickable(true);
            item.setFocusable(true);
            item.setPadding(dp(2), dp(2), dp(2), dp(2));

            FrameLayout pill = new FrameLayout(this);
            LinearLayout.LayoutParams pLp = new LinearLayout.LayoutParams(dp(56), dp(30));
            pLp.bottomMargin = dp(4);
            pill.setLayoutParams(pLp);

            TextView icon = new TextView(this);
            icon.setText(NAV_ICONS[i]);
            icon.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
            icon.setGravity(Gravity.CENTER);
            pill.addView(icon, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            item.addView(pill);

            TextView lbl = new TextView(this);
            lbl.setText(NAV_LABELS[i]);
            lbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            lbl.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            lbl.setGravity(Gravity.CENTER);
            item.addView(lbl);

            item.setOnClickListener(v -> selectTab(idx, true));

            navPills[i] = pill;
            navIcons[i] = icon;
            navTexts[i] = lbl;
            nav.addView(item);
        }
        return nav;
    }

    private void openImagePicker() {
        try {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("image/*");
            startActivityForResult(intent, REQ_PICK_IMAGE);
        } catch (Throwable t) {
            try {
                Intent fallback = new Intent(Intent.ACTION_PICK);
                fallback.setType("image/*");
                startActivityForResult(fallback, REQ_PICK_IMAGE);
            } catch (Throwable ignored) {
                Toast.makeText(this, "Не удалось открыть галерею", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_PICK_IMAGE && resultCode == RESULT_OK && data != null && data.getData() != null) {
            final Uri uri = data.getData();
            new Thread(() -> {
                String encoded = encodeBannerImage(uri);
                runOnUiThread(() -> {
                    if (encoded != null && !encoded.isEmpty()) {
                        bannerImageBase64 = encoded;
                        saveCurrent();
                        refreshImageStatus();
                        refreshMiniBanner();
                        Toast.makeText(this, "Картинка установлена! Нажмите «Применить» на вкладке Обзор.", Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(this, "Ошибка чтения картинки", Toast.LENGTH_SHORT).show();
                    }
                });
            }).start();
        }
    }

    private String encodeBannerImage(Uri uri) {
        try {
            Bitmap original;
            try (InputStream is = getContentResolver().openInputStream(uri)) {
                if (is == null) return null;
                original = BitmapFactory.decodeStream(is);
            }
            if (original == null) return null;

            int maxDim = 960;
            int w = original.getWidth();
            int h = original.getHeight();
            if (w > maxDim || h > maxDim) {
                float scale = (float) maxDim / Math.max(w, h);
                int nw = Math.max(1, Math.round(w * scale));
                int nh = Math.max(1, Math.round(h * scale));
                Bitmap scaled = Bitmap.createScaledBitmap(original, nw, nh, true);
                if (scaled != original) {
                    original.recycle();
                }
                original = scaled;
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            original.compress(Bitmap.CompressFormat.JPEG, 78, out);
            original.recycle();
            return Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private void refreshImageStatus() {
        boolean hasImg = bannerImageBase64 != null && !bannerImageBase64.isEmpty();
        if (bannerImageStatus != null) {
            if (hasImg) {
                int kb = Math.max(1, (bannerImageBase64.length() * 3) / 4096);
                bannerImageStatus.setText("Сейчас: установлена своя картинка (~" + kb + " КБ)");
                bannerImageStatus.setTextColor(p.statusFg);
            } else {
                bannerImageStatus.setText("Сейчас: используется градиентная тема");
                bannerImageStatus.setTextColor(p.textSecondary);
            }
        }
        if (removeImageBtn != null) {
            removeImageBtn.setAlpha(hasImg ? 1f : 0.42f);
            removeImageBtn.setEnabled(hasImg);
        }
    }

    private void selectTab(int index, boolean animate) {
        for (int i = 0; i < pages.length; i++) {
            boolean active = (i == index);
            if (active) {
                pages[i].setVisibility(View.VISIBLE);
                if (animate) {
                    pages[i].setAlpha(0f);
                    pages[i].setTranslationY(dp(8));
                    pages[i].animate().alpha(1f).translationY(0f)
                            .setDuration(220L)
                            .setInterpolator(new DecelerateInterpolator(2.0f))
                            .start();
                }
            } else {
                pages[i].setVisibility(View.GONE);
            }

            GradientDrawable pillBg = new GradientDrawable();
            pillBg.setCornerRadius(dp(15));
            pillBg.setColor(active ? p.statusBg : Color.TRANSPARENT);
            navPills[i].setBackground(pillBg);
            navIcons[i].setTextColor(active ? p.statusFg : p.textSecondary);
            navTexts[i].setTextColor(active ? p.textPrimary : p.textSecondary);
        }
    }

    private void refreshThemeCards() {
        int activeStroke = BannerBackgroundView.accentFor(selectedTheme);
        for (int i = 0; i < themeCards.length; i++) {
            boolean active = THEME_IDS[i].equals(selectedTheme);
            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(dp(14));
            bg.setColor(active ? p.surfaceAlt : Color.TRANSPARENT);
            bg.setStroke(active ? dp(2) : dp(1), active ? activeStroke : p.stroke);
            themeCards[i].setBackground(bg);
            themeChecks[i].setVisibility(active ? View.VISIBLE : View.INVISIBLE);
        }
    }

    private void refreshMiniBanner() {
        if (miniBannerHolder == null) return;
        miniBannerHolder.removeAllViews();

        String av = textOr(etAndroidVer, Build.VERSION.RELEASE != null ? Build.VERSION.RELEASE : "11");
        String title = textOr(etOsTitle, "PixelExperience");
        String ver = textOr(etOsVersion, "Plus 11.0");
        String st = textOr(etStatus, "Обновление не требуется");

        miniBannerHolder.addView(
                new BannerBackgroundView(this, selectedTheme, dp(20), bannerImageBase64),
                new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        );

        LinearLayout inner = new LinearLayout(this);
        inner.setOrientation(LinearLayout.VERTICAL);
        inner.setGravity(Gravity.CENTER_HORIZONTAL);
        inner.setPadding(dp(16), dp(14), dp(16), dp(12));

        TextView tAv = new TextView(this);
        tAv.setText(av);
        tAv.setTextColor(Color.argb(242, 255, 255, 255));
        tAv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        tAv.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        tAv.setShadowLayer(6f, 0f, 1f, Color.argb(120, 0, 0, 0));
        inner.addView(tAv);

        inner.addView(new View(this), new LinearLayout.LayoutParams(0, 0, 1f));

        TextView tTitle = new TextView(this);
        tTitle.setText(title);
        tTitle.setTextColor(Color.WHITE);
        tTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, title.length() > 13 ? 21 : 25);
        tTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        tTitle.setGravity(Gravity.CENTER);
        tTitle.setMaxLines(1);
        tTitle.setShadowLayer(10f, 0f, 2f, Color.argb(120, 0, 0, 0));
        inner.addView(tTitle);

        TextView tVer = new TextView(this);
        tVer.setText(ver);
        tVer.setTextColor(Color.argb(235, 255, 255, 255));
        tVer.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        tVer.setShadowLayer(6f, 0f, 1f, Color.argb(110, 0, 0, 0));
        inner.addView(tVer);

        inner.addView(new View(this), new LinearLayout.LayoutParams(0, 0, 1f));

        TextView tSt = new TextView(this);
        tSt.setText(st);
        tSt.setTextColor(Color.WHITE);
        tSt.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        tSt.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        tSt.setShadowLayer(6f, 0f, 1f, Color.argb(150, 0, 0, 0));
        inner.addView(tSt);

        miniBannerHolder.addView(inner, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    private String textOr(EditText et, String fallback) {
        if (et == null) return fallback;
        String s = et.getText().toString().trim();
        return s.isEmpty() ? fallback : s;
    }

    private void saveCurrent() {
        ConfigStore cfg = new ConfigStore();
        cfg.androidVersion = etAndroidVer.getText().toString();
        cfg.osTitle = etOsTitle.getText().toString();
        cfg.osVersion = etOsVersion.getText().toString();
        cfg.statusText = etStatus.getText().toString();
        cfg.themeId = selectedTheme;
        cfg.deviceName = etDeviceName.getText().toString();
        cfg.storageText = etStorage.getText().toString();
        cfg.processor = etProcessor.getText().toString();
        cfg.battery = etBattery.getText().toString();
        cfg.ramBase = etRamBase.getText().toString();
        cfg.ramSwap = etRamSwap.getText().toString();
        cfg.cameras = etCameras.getText().toString();
        cfg.display = etDisplay.getText().toString();
        cfg.modelLine = etModel.getText().toString();
        cfg.showSwapPill = showSwapPill;
        cfg.showExtraRows = showExtraRows;
        cfg.showStockButton = showStockButton;
        cfg.bannerImageBase64 = bannerImageBase64 != null ? bannerImageBase64 : "";
        cfg.saveToContext(this);
    }

    private void restartSettingsApp() {
        new Thread(() -> {
            boolean ok = false;
            try {
                Process proc = Runtime.getRuntime().exec(new String[]{"su", "-c", "am force-stop com.android.settings"});
                ok = proc.waitFor() == 0;
            } catch (Throwable ignored) {
            }
            final boolean success = ok;
            runOnUiThread(() -> Toast.makeText(
                    this,
                    success ? "Настройки перезапущены. Изменения применены!" : "Сохранено. Перезапустите «Настройки» вручную.",
                    Toast.LENGTH_SHORT
            ).show());
        }).start();
    }

    private ScrollView makePageScroll() {
        ScrollView scroll = new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_ALWAYS);
        return scroll;
    }

    private LinearLayout makePageColumn() {
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(dp(16), dp(4), dp(16), dp(24));
        return col;
    }

    private LinearLayout makeCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(16), dp(16), dp(14));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(p.surface);
        bg.setCornerRadius(dp(22));
        bg.setStroke(Math.max(1, dp(1) / 2), p.stroke);
        card.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(12);
        card.setLayoutParams(lp);
        return card;
    }

    private void addCardHeader(LinearLayout parent, String title, String subtitle) {
        int leftPad = parent.getPaddingLeft() == dp(6) ? dp(12) : 0;
        TextView tv = new TextView(this);
        tv.setText(title);
        tv.setTextColor(p.textPrimary);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        tv.setPadding(leftPad, 0, 0, 0);
        parent.addView(tv);

        if (subtitle != null) {
            TextView sub = new TextView(this);
            sub.setText(subtitle);
            sub.setTextColor(p.textSecondary);
            sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            sub.setPadding(leftPad, dp(2), 0, dp(10));
            parent.addView(sub);
        } else {
            parent.addView(new View(this), new LinearLayout.LayoutParams(0, dp(8)));
        }
    }

    private void addActionRow(LinearLayout parent, String glyph, String title, String subtitle,
                              boolean addDivider, View.OnClickListener listener) {
        addActionRowReturn(parent, glyph, title, subtitle, addDivider, listener);
    }

    private View addActionRowReturn(LinearLayout parent, String glyph, String title, String subtitle,
                                    boolean addDivider, View.OnClickListener listener) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(12), dp(13), dp(12), dp(13));
        row.setBackground(createRipple(dp(16), Color.TRANSPARENT, p.ripple));
        row.setClickable(true);
        row.setFocusable(true);
        row.setOnClickListener(listener);

        TextView icon = new TextView(this);
        icon.setText(glyph);
        icon.setTextColor(p.statusFg);
        icon.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        icon.setGravity(Gravity.CENTER);
        GradientDrawable ibg = new GradientDrawable();
        ibg.setCornerRadius(dp(12));
        ibg.setColor(p.surfaceAlt);
        icon.setBackground(ibg);
        LinearLayout.LayoutParams iLp = new LinearLayout.LayoutParams(dp(38), dp(38));
        iLp.rightMargin = dp(12);
        row.addView(icon, iLp);

        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView t = new TextView(this);
        t.setText(title);
        t.setTextColor(p.textPrimary);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        texts.addView(t);

        TextView s = new TextView(this);
        s.setText(subtitle);
        s.setTextColor(p.textSecondary);
        s.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        texts.addView(s);

        row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView arrow = new TextView(this);
        arrow.setText("›");
        arrow.setTextColor(p.textSecondary);
        arrow.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        row.addView(arrow);

        parent.addView(row);
        if (addDivider) {
            View div = new View(this);
            div.setBackgroundColor(p.divider);
            LinearLayout.LayoutParams dLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(1) / 2));
            dLp.leftMargin = dp(62);
            dLp.rightMargin = dp(12);
            parent.addView(div, dLp);
        }
        return row;
    }

    private void addInfoKV(LinearLayout parent, String key, String value, boolean addDivider) {
        addInfoKVReturn(parent, key, value, addDivider);
    }

    private TextView addInfoKVReturn(LinearLayout parent, String key, String value, boolean addDivider) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, dp(9), 0, dp(9));

        TextView k = new TextView(this);
        k.setText(key);
        k.setTextColor(p.textSecondary);
        k.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        row.addView(k, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView v = new TextView(this);
        v.setText(value);
        v.setTextColor(p.textPrimary);
        v.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        v.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        row.addView(v);

        parent.addView(row);
        if (addDivider) {
            View div = new View(this);
            div.setBackgroundColor(p.divider);
            parent.addView(div, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(1) / 2)));
        }
        return v;
    }

    private EditText addOutlinedField(LinearLayout parent, String label, String hint, String value, boolean multiLine) {
        LinearLayout labelRow = new LinearLayout(this);
        labelRow.setOrientation(LinearLayout.HORIZONTAL);
        labelRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView tv = new TextView(this);
        tv.setText(label);
        tv.setTextColor(p.textPrimary);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        labelRow.addView(tv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        final EditText et = new EditText(this);
        TextView clearBtn = new TextView(this);
        clearBtn.setText("Авто");
        clearBtn.setTextColor(p.textSecondary);
        clearBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        clearBtn.setPadding(dp(8), dp(2), dp(8), dp(2));
        clearBtn.setOnClickListener(v -> et.setText(""));
        labelRow.addView(clearBtn);
        parent.addView(labelRow);

        et.setHint(hint);
        et.setHintTextColor(p.textHint);
        et.setText(value);
        et.setTextColor(p.textPrimary);
        et.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        et.setSingleLine(!multiLine);
        if (multiLine) {
            et.setMinLines(2);
            et.setGravity(Gravity.TOP | Gravity.START);
        }
        et.setPadding(dp(14), dp(11), dp(14), dp(11));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(p.surfaceAlt);
        bg.setCornerRadius(dp(14));
        bg.setStroke(dp(1), p.stroke);
        et.setBackground(bg);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(5);
        lp.bottomMargin = dp(12);
        parent.addView(et, lp);
        return et;
    }

    private interface ToggleListener {
        void onChanged(boolean checked);
    }

    private SwitchView addSwitchRow(LinearLayout parent, String title, String subtitle,
                                    boolean checked, boolean addDivider, ToggleListener listener) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(12), 0, dp(12));

        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView t = new TextView(this);
        t.setText(title);
        t.setTextColor(p.textPrimary);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        texts.addView(t);

        TextView s = new TextView(this);
        s.setText(subtitle);
        s.setTextColor(p.textSecondary);
        s.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        texts.addView(s);
        row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        SwitchView sw = new SwitchView(this, p, checked);
        LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(dp(50), dp(30));
        sLp.leftMargin = dp(12);
        row.addView(sw, sLp);

        row.setClickable(true);
        row.setOnClickListener(v -> {
            boolean next = !sw.isChecked();
            sw.setChecked(next);
            listener.onChanged(next);
        });

        parent.addView(row);
        if (addDivider) {
            View div = new View(this);
            div.setBackgroundColor(p.divider);
            parent.addView(div, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(1) / 2)));
        }
        return sw;
    }

    private RippleDrawable createRipple(int radiusPx, int bgColor, int rippleColor) {
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(radiusPx);
        bg.setColor(bgColor);
        GradientDrawable mask = new GradientDrawable();
        mask.setCornerRadius(radiusPx);
        mask.setColor(Color.WHITE);
        return new RippleDrawable(ColorStateList.valueOf(rippleColor), bg, mask);
    }

    private int dp(int v) {
        return AboutCardsViewBuilder.dp(this, v);
    }

    private static final class SwitchView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final ThemePalette palette;
        private boolean checked;

        SwitchView(android.content.Context context, ThemePalette palette, boolean initial) {
            super(context);
            this.palette = palette;
            this.checked = initial;
        }

        boolean isChecked() {
            return checked;
        }

        void setChecked(boolean next) {
            this.checked = next;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth();
            float h = getHeight();
            float r = h / 2f;

            paint.setStyle(Paint.Style.FILL);
            paint.setColor(checked ? palette.statusFg : palette.switchOffTrack);
            canvas.drawRoundRect(0, 0, w, h, r, r, paint);

            float pad = h * 0.14f;
            float thumbR = checked ? (r - pad) : (r - pad * 1.4f);
            float cx = checked ? (w - r) : r;
            paint.setColor(checked
                    ? (palette.isDark ? Color.parseColor("#0A1F13") : Color.WHITE)
                    : palette.switchOffThumb);
            canvas.drawCircle(cx, r, thumbR, paint);
        }
    }
}
