package com.vf5regenlauncher.util;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.TextView;

import com.vf5regenlauncher.R;

public class CardThemeUtil {
    public static final String PREF_CARD_COLOR_KEY = "card_bg_color_hex";
    
    // Mặc định: Màu Xám đá (Dark Slate)
    public static final String DEFAULT_COLOR_HEX = "#1E293B";

    public static final String[] COLOR_NAMES = {
        "Xám đá (Dark Slate - Mặc định)",
        "Trắng sáng NaviPlay (Glassmorphic Light)",
        "Xanh Tím Morcar (Morcar Blue-Violet)",
        "Xanh Navy Đêm (Deep Navy Blue)",
        "Đen huyền (Classic Black)"
    };

    public static final String[] COLOR_HEXES = {
        "#1E293B", // Xám đá
        "#F1F5F9", // Trắng sáng NaviPlay
        "#1C2550", // Xanh Tím Morcar
        "#131C38", // Xanh Navy Đêm
        "#111827"  // Đen huyền
    };

    public static final String[] STROKE_HEXES = {
        "#475569", // Slate Stroke
        "#CBD5E1", // Light Glass Stroke
        "#3B82F6", // Morcar Blue Stroke
        "#2563EB", // Navy Stroke
        "#374151"  // Black Stroke
    };

    public static String getCardColorHex(Context context) {
        SharedPreferences sp = context.getSharedPreferences("driving_prefs", Context.MODE_PRIVATE);
        return sp.getString(PREF_CARD_COLOR_KEY, DEFAULT_COLOR_HEX);
    }

    public static String getCardColorName(Context context) {
        String currentHex = getCardColorHex(context);
        for (int i = 0; i < COLOR_HEXES.length; i++) {
            if (COLOR_HEXES[i].equalsIgnoreCase(currentHex)) {
                return COLOR_NAMES[i];
            }
        }
        return COLOR_NAMES[0];
    }

    public static boolean isLightColor(String hexColor) {
        try {
            int color = Color.parseColor(hexColor);
            double luma = (0.299 * Color.red(color) + 0.587 * Color.green(color) + 0.114 * Color.blue(color)) / 255.0;
            return luma > 0.6;
        } catch (Throwable e) {
            return false;
        }
    }

    public static GradientDrawable createCardDrawable(Context context, String fillHex) {
        int fill = Color.parseColor(fillHex);
        
        String strokeHex = "#475569";
        for (int i = 0; i < COLOR_HEXES.length; i++) {
            if (COLOR_HEXES[i].equalsIgnoreCase(fillHex)) {
                strokeHex = STROKE_HEXES[i];
                break;
            }
        }
        int stroke = Color.parseColor(strokeHex);

        float density = context.getResources().getDisplayMetrics().density;
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.RECTANGLE);
        drawable.setColor(fill);
        drawable.setCornerRadius(16 * density);
        drawable.setStroke((int) (1.5f * density), stroke);
        return drawable;
    }

    public static void applyThemeToLauncher(Activity activity) {
        if (activity == null) return;
        String colorHex = getCardColorHex(activity);
        boolean isLight = isLightColor(colorHex);

        int[] cardIds = {
            R.id.layout_driving_dashboard,
            R.id.layout_charging_dashboard,
            R.id.layout_quickbar_card,
            R.id.container_main_app,
            R.id.container_weather_widget,
            R.id.container_music_widget
        };

        for (int id : cardIds) {
            View view = activity.findViewById(id);
            if (view != null) {
                view.setBackground(createCardDrawable(activity, colorHex));
            }
        }

        // Đổi màu chữ thích ứng với màu nền Sáng / Tối
        int primaryTextColor = isLight ? Color.parseColor("#0F172A") : Color.WHITE;
        int secondaryTextColor = isLight ? Color.parseColor("#475569") : Color.parseColor("#A0AABF");

        int[] primaryTextIds = {
            R.id.tv_launcher_speed,
            R.id.tv_music_title,
            R.id.tv_weather_temp,
            R.id.tv_weather_city,
            R.id.tc_weather_clock
        };

        int[] secondaryTextIds = {
            R.id.tv_music_artist,
            R.id.tv_weather_status,
            R.id.tc_weather_date
        };

        for (int id : primaryTextIds) {
            View view = activity.findViewById(id);
            if (view instanceof TextView) {
                ((TextView) view).setTextColor(primaryTextColor);
            }
        }

        for (int id : secondaryTextIds) {
            View view = activity.findViewById(id);
            if (view instanceof TextView) {
                ((TextView) view).setTextColor(secondaryTextColor);
            }
        }
    }
}
