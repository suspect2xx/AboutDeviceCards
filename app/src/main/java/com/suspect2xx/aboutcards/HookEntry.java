package com.suspect2xx.aboutcards;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.Toast;

import java.lang.reflect.Method;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public final class HookEntry implements IXposedHookLoadPackage {

    private static final String TARGET_PKG = "com.android.settings";
    private static final String TARGET_FRAGMENT = "com.android.settings.deviceinfo.aboutphone.MyDeviceInfoFragment";
    private static final String INJECT_TAG = "suspect2xx_about_cards_root";

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) {
        if (!TARGET_PKG.equals(lpparam.packageName)) {
            return;
        }

        // Preferred hook: AndroidX Fragment.onViewCreated filtered by fragment class name
        try {
            Class<?> fragClass = XposedHelpers.findClassIfExists(
                    "androidx.fragment.app.Fragment", lpparam.classLoader);
            if (fragClass != null) {
                XposedHelpers.findAndHookMethod(
                        fragClass,
                        "onViewCreated",
                        View.class,
                        Bundle.class,
                        new XC_MethodHook() {
                            @Override
                            protected void afterHookedMethod(MethodHookParam param) {
                                String name = param.thisObject.getClass().getName();
                                if (TARGET_FRAGMENT.equals(name)) {
                                    injectIntoFragment(param.thisObject, (View) param.args[0]);
                                }
                            }
                        }
                );
                return;
            }
        } catch (Throwable t) {
            XposedBridge.log("AboutDeviceCards: Fragment hook failed: " + t.getMessage());
        }

        // Fallback: direct hook on MyDeviceInfoFragment
        try {
            Class<?> target = XposedHelpers.findClass(TARGET_FRAGMENT, lpparam.classLoader);
            XposedHelpers.findAndHookMethod(
                    target,
                    "onViewCreated",
                    View.class,
                    Bundle.class,
                    new XC_MethodHook() {
                        @Override
                        protected void afterHookedMethod(MethodHookParam param) {
                            injectIntoFragment(param.thisObject, (View) param.args[0]);
                        }
                    }
            );
        } catch (Throwable t) {
            XposedBridge.log("AboutDeviceCards: Direct hook failed: " + t.getMessage());
        }
    }

    private static void injectIntoFragment(Object fragment, View stockView) {
        if (stockView == null) return;
        final ViewGroup parent = (ViewGroup) stockView.getParent();
        if (parent == null) return;

        // Avoid double injection on view recreation
        if (parent.findViewWithTag(INJECT_TAG) != null) {
            return;
        }

        Context context = stockView.getContext();
        if (context == null) return;

        final ThemePalette palette = ThemePalette.of(context);
        final Activity activity = findActivity(fragment);
        if (activity != null) {
            try {
                Window w = activity.getWindow();
                if (w != null) {
                    w.setStatusBarColor(palette.pageBg);
                    w.setNavigationBarColor(palette.pageBg);
                    View decor = w.getDecorView();
                    if (decor != null) {
                        tintSettingsToolbar(decor, palette.pageBg);
                        applyLightBars(decor, !palette.isDark);
                    }
                }
            } catch (Throwable ignored) {
            }
        }

        try {
            ConfigStore config = ConfigStore.loadFromXposed();
            DeviceSpecs specs = DeviceSpecs.resolve(context, config);

            final ViewGroup.LayoutParams origLp = stockView.getLayoutParams();
            final int index = parent.indexOfChild(stockView);

            final FrameLayout container = new FrameLayout(context);
            container.setTag(INJECT_TAG);
            container.setBackgroundColor(palette.pageBg);

            parent.removeViewAt(index);
            container.addView(stockView, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

            final View[] cardsHolder = new View[1];
            View cardsView = AboutCardsViewBuilder.build(
                    context,
                    specs,
                    false,
                    new AboutCardsViewBuilder.Callbacks() {
                        @Override
                        public void onBannerClick() {
                            openConfig(context);
                        }

                        @Override
                        public void onBannerLongClick() {
                            toggleStock(stockView, cardsHolder[0]);
                        }

                        @Override
                        public void onStockButtonClick() {
                            toggleStock(stockView, cardsHolder[0]);
                        }

                        @Override
                        public void onBackClick() {
                            if (activity != null) {
                                activity.onBackPressed();
                            }
                        }
                    }
            );
            cardsHolder[0] = cardsView;

            container.addView(cardsView, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            stockView.setVisibility(View.GONE);

            parent.addView(container, index, origLp != null ? origLp : new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        } catch (Throwable t) {
            XposedBridge.log("AboutDeviceCards: inject failed: " + t.getMessage());
            stockView.setVisibility(View.VISIBLE);
        }
    }

    private static void toggleStock(View stockView, View cardsView) {
        if (stockView == null || cardsView == null) return;
        boolean showingCards = cardsView.getVisibility() == View.VISIBLE;
        if (showingCards) {
            cardsView.setVisibility(View.GONE);
            stockView.setVisibility(View.VISIBLE);
            Toast.makeText(stockView.getContext(),
                    "Показан стоковый экран. Переоткройте раздел для возврата карточек.",
                    Toast.LENGTH_SHORT).show();
        } else {
            stockView.setVisibility(View.GONE);
            cardsView.setVisibility(View.VISIBLE);
        }
    }

    private static void openConfig(Context context) {
        try {
            Intent intent = new Intent();
            intent.setClassName(ConfigStore.PACKAGE_NAME, ConfigStore.PACKAGE_NAME + ".ConfigActivity");
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (Throwable t) {
            Toast.makeText(context, "Откройте приложение AboutDevice Cards", Toast.LENGTH_SHORT).show();
        }
    }

    private static void tintSettingsToolbar(View root, int bgColor) {
        if (root == null) return;
        String cls = root.getClass().getName();
        if (cls.endsWith("Toolbar") || cls.endsWith("ActionBarContainer") || cls.endsWith("CollapsingToolbarLayout")) {
            root.setBackgroundColor(bgColor);
        }
        if (root instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) root;
            for (int i = 0; i < vg.getChildCount(); i++) {
                tintSettingsToolbar(vg.getChildAt(i), bgColor);
            }
        }
    }

    @SuppressWarnings("deprecation")
    private static void applyLightBars(View decor, boolean light) {
        int flags = decor.getSystemUiVisibility();
        if (light) {
            flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        } else {
            flags &= ~(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        }
        decor.setSystemUiVisibility(flags);
    }

    private static Activity findActivity(Object fragment) {
        try {
            Method m = fragment.getClass().getMethod("getActivity");
            Object res = m.invoke(fragment);
            if (res instanceof Activity) {
                return (Activity) res;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }
}
