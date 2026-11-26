package com.vf5regenlauncher;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Switch;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.vf5regenlauncher.util.CardThemeUtil;

public class SettingsActivity extends AppCompatActivity {
    private Switch swHighway, swStoplight, swSlowRegen, swFastDecel;
    private TextView tvCurrentMap, tvCardColor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        swHighway = findViewById(R.id.sw_highway_assist);
        swStoplight = findViewById(R.id.sw_stoplight_assist);
        swSlowRegen = findViewById(R.id.sw_slow_regen_assist);
        swFastDecel = findViewById(R.id.sw_fast_decel_assist);
        tvCurrentMap = findViewById(R.id.tv_current_map);
        tvCardColor = findViewById(R.id.tv_card_color);

        loadSettings();

        swHighway.setOnCheckedChangeListener((buttonView, isChecked) -> saveSetting("highway_assist", isChecked));
        
        if (swStoplight != null) {
            swStoplight.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isChecked && swFastDecel != null) {
                    swFastDecel.setChecked(false);
                    saveSetting("fast_decel_assist", false);
                }
                saveSetting("smart_assist", isChecked);
            });
        }

        if (swFastDecel != null) {
            swFastDecel.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isChecked && swStoplight != null) {
                    swStoplight.setChecked(false);
                    saveSetting("smart_assist", false);
                }
                saveSetting("fast_decel_assist", isChecked);
            });
        }

        swSlowRegen.setOnCheckedChangeListener((buttonView, isChecked) -> saveSetting("slow_regen_assist", isChecked));
        
        if (tvCurrentMap != null) tvCurrentMap.setOnClickListener(v -> showMapPicker());
        if (tvCardColor != null) tvCardColor.setOnClickListener(v -> showCardColorPicker());

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
    }

    private void showCardColorPicker() {
        new AlertDialog.Builder(this)
            .setTitle("Chọn màu nền khung hiển thị")
            .setItems(CardThemeUtil.COLOR_NAMES, (dialog, which) -> {
                String selectedHex = CardThemeUtil.COLOR_HEXES[which];
                SharedPreferences sp = getSharedPreferences("driving_prefs", Context.MODE_PRIVATE);
                sp.edit().putString(CardThemeUtil.PREF_CARD_COLOR_KEY, selectedHex).apply();

                if (tvCardColor != null) {
                    tvCardColor.setText("Hiện tại: " + CardThemeUtil.COLOR_NAMES[which]);
                }

                if (AndrewLauncherActivity.getInstance() != null) {
                    CardThemeUtil.applyThemeToLauncher(AndrewLauncherActivity.getInstance());
                }
            })
            .show();
    }

    private void showMapPicker() {
        String[] maps = {"Google Maps", "Vietmap Live", "Vietmap S2", "Navitel", "Waze"};
        String[] packages = {
            "com.google.android.apps.maps",
            "vn.vietmap.live",
            "vn.vietmap.s2",
            "com.navitel.navigation",
            "com.waze"
        };

        new AlertDialog.Builder(this)
            .setTitle("Chọn bản đồ mặc định")
            .setItems(maps, (dialog, which) -> {
                saveMapSetting(packages[which], maps[which]);
            })
            .show();
    }

    private void loadSettings() {
        SharedPreferences sp = getSharedPreferences("driving_prefs", Context.MODE_PRIVATE);
        // Mặc định tất cả các option luôn TẮT (false)
        swHighway.setChecked(sp.getBoolean("highway_assist", false));
        swStoplight.setChecked(sp.getBoolean("smart_assist", false));
        swSlowRegen.setChecked(sp.getBoolean("slow_regen_assist", false));
        if (swFastDecel != null) {
            swFastDecel.setChecked(sp.getBoolean("fast_decel_assist", false));
        }
        
        String mapName = sp.getString("default_map_name", "Chưa chọn");
        if (tvCurrentMap != null) tvCurrentMap.setText("Hiện tại: " + mapName);
        if (tvCardColor != null) tvCardColor.setText("Hiện tại: " + CardThemeUtil.getCardColorName(this));
    }

    private void saveSetting(String key, boolean value) {
        SharedPreferences sp = getSharedPreferences("driving_prefs", Context.MODE_PRIVATE);
        sp.edit().putBoolean(key, value).apply();
    }

    private void saveMapSetting(String pkg, String name) {
        SharedPreferences sp = getSharedPreferences("driving_prefs", Context.MODE_PRIVATE);
        sp.edit()
            .putString("default_map_package", pkg)
            .putString("default_map_name", name)
            .apply();
        if (tvCurrentMap != null) tvCurrentMap.setText("Hiện tại: " + name);
        
        // Cập nhật lại app embed ngay lập tức nếu launcher đang chạy
        if (AndrewLauncherActivity.getInstance() != null && AndrewLauncherActivity.getInstance().getAppEmbedManager() != null) {
            AndrewLauncherActivity.getInstance().getAppEmbedManager().launchApp(pkg);
        }
    }
}
