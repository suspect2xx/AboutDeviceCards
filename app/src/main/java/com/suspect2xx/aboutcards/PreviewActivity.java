package com.suspect2xx.aboutcards;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

public final class PreviewActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ConfigActivity.applySystemBars(getWindow(), ThemePalette.of(this));

        ConfigStore cfg = ConfigStore.loadFromContext(this);
        DeviceSpecs specs = DeviceSpecs.resolve(this, cfg);

        View view = AboutCardsViewBuilder.build(
                this,
                specs,
                true,
                new AboutCardsViewBuilder.Callbacks() {
                    @Override
                    public void onBannerClick() {
                        finish();
                    }

                    @Override
                    public void onBannerLongClick() {
                        Toast.makeText(PreviewActivity.this,
                                "В настройках долгое нажатие переключает стоковый экран",
                                Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onStockButtonClick() {
                        Toast.makeText(PreviewActivity.this,
                                "В настройках здесь откроется стоковая вкладка PE",
                                Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onBackClick() {
                        finish();
                    }
                }
        );

        setContentView(view);
    }
}
