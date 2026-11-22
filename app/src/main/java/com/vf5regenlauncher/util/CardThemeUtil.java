package com.vf5regenlauncher.util;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.View;

import com.vf5regenlauncher.R;

public class CardThemeUtil {
    public static final String PREF_CARD_COLOR_KEY = "card_bg_color_hex";
    
    // Mặc định: Màu xanh da trời (Sky Blue)
    public static final String DEFAULT_COLOR_HEX = "#0F2D5C";

    public static final String[] COLOR_NAMES = {
        "Xanh da trời (Sky Blue - Mặc định)",
        "Xanh lam sẫm (Deep Blue)",
        "Xanh ngọc (Teal / Cyan)",
        "Xám đá (Dark Slate)",
        "Xanh lục bảo (Emerald Green)",
        "Tím thẫm (Dark Purple)",
        "Đỏ rượu (Burgundy)",
        "Đen huyền (Classic Black)"
    };

    public static final String[] COLOR_HEXES = {
        "#0F2D5C", // Sky Blue
        "#0F172A", // Deep Blue
        "#0D3B4C", // Teal/Cyan
        "#1E293B", // Dark Slate
        "#064E3B", // Emerald Green
        "#3B0764", // Dark Purple
        "#4C0519", // Burgundy
        "#111827"  // Classic Black
    };

    public static final String[] STROKE_HEXES = {
        "#1D4ED8", // Sky Blue Stroke
        "#2563EB", // Deep Blue Stroke
        "#0891B2", // Teal Stroke
        "#475569", // Slate Stroke
        "#059669", // Green Stroke
        "#7C3AED", // Purple Stroke
        "#E11D48", // Red Stroke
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

    public static GradientDrawable createCardDrawable(Context context, String fillHex) {
        int fill = Color.parseColor(fillHex);
        
        String strokeHex = "#2A354D";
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
    }
}
