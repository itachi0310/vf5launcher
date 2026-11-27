package com.vf5regenlauncher;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.util.ArrayList;

public class DrivingAssistant implements CanbusConnector.CanbusDataListener {
    private static final String TAG = "DrivingAssistant";
    private final Context context;
    
    private float currentSpeedKmH = 0;
    private int currentRegenMode = -1;
    private int currentGear = -1; // 1:R, 0:N, 2:D
    
    private boolean optionHighwayEnabled = false;
    private boolean optionSmartEnabled = false;
    private boolean optionSlowRegenEnabled = false;
    private boolean optionFastDecelEnabled = false;

    // State tracking
    private boolean isAboveHighwayThreshold = false;
    private int decelStepCount = 0;
    private float lastSpeedKmHForSmart = -1;
    private float lastSpeedKmHForOption3 = -1;
    private float lastSpeedKmHForFastDecel = -1;

    // Timer logic
    private final long startTime = System.currentTimeMillis();
    private long highwayHighStartTime = 0;
    private long smartDecelStartTime = 0;
    private long lastDecelTime = 0;
    private long lastChangeTime = 0;
    private static final long LOCK_DURATION = 2000; // Khóa 2.0s sau khi chuyển chế độ (thủ công hoặc tự động)

    // History for acceleration (window 500ms)
    private static class SpeedPoint {
        float speed;
        long time;
        SpeedPoint(float s, long t) { this.speed = s; this.time = t; }
    }
    private final ArrayList<SpeedPoint> speedHistory = new ArrayList<>();
    private final Handler handler = new Handler(Looper.getMainLooper());

    public DrivingAssistant(Context context) {
        this.context = context;
        loadSettings();
        startPeriodicCheck();
    }

    private void loadSettings() {
        SharedPreferences sp = context.getSharedPreferences("driving_prefs", Context.MODE_PRIVATE);
        // Mặc định các option luôn TẮT (false)
        optionHighwayEnabled = sp.getBoolean("highway_assist", false);
        optionSmartEnabled = sp.getBoolean("smart_assist", false);
        optionSlowRegenEnabled = sp.getBoolean("slow_regen_assist", false);
        optionFastDecelEnabled = sp.getBoolean("fast_decel_assist", false);

        // Khi Nguyên tắc 4 hoạt động ➔ Tắt Nguyên tắc 2
        if (optionFastDecelEnabled) {
            optionSmartEnabled = false;
        }
    }

    private void startPeriodicCheck() {
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                processLogic();
                handler.postDelayed(this, 100);
            }
        }, 100);
    }

    @Override
    public void onDataReceived(int moduleId, int code, int value) {
        if (moduleId == 0) {
            if (code == 101) {
                currentSpeedKmH = value;
                // Lưu lịch sử tốc độ để tính gia tốc
                speedHistory.add(new SpeedPoint(currentSpeedKmH / 3.6f, System.currentTimeMillis()));
                if (speedHistory.size() > 20) speedHistory.remove(0); // Giữ khoảng 2s dữ liệu
            } else if (code == 7 || code == 12) {
                currentGear = value;
                Log.d(TAG, "DrivingAssistant updated Gear: " + currentGear);
            }
        } else if (moduleId == 7 && code == 110) {
            if (currentRegenMode != value) {
                currentRegenMode = value;
                // Khi chế độ Regen thay đổi (đặc biệt khi người dùng bấm nút Mode thủ công),
                // khóa tự động chuyển trong 4.0s để tôn trọng thao tác người dùng & chờ dữ liệu CANBus ổn định
                lastChangeTime = System.currentTimeMillis();
                Log.d(TAG, "Regen mode changed to " + value + " -> Locking auto rules for " + LOCK_DURATION + "ms");
            }
        }
    }

    private float calculateAcceleration() {
        if (speedHistory.size() < 2) return 0;
        long now = System.currentTimeMillis();
        SpeedPoint latest = speedHistory.get(speedHistory.size() - 1);
        
        // Tìm điểm dữ liệu cách đây khoảng 500ms
        SpeedPoint reference = null;
        for (int i = speedHistory.size() - 1; i >= 0; i--) {
            reference = speedHistory.get(i);
            if (now - reference.time >= 500) break;
        }
        
        if (reference == null || reference == latest) return 0;
        float dt = (latest.time - reference.time) / 1000f;
        return (latest.speed - reference.speed) / dt;
    }

    private void processLogic() {
        loadSettings();
        long now = System.currentTimeMillis();
        
        // Không tự động thay đổi chế độ khi vừa start launcher (10s đầu) hoặc khi xe đang dừng (tốc độ <= 0)
        if (now - startTime < 10000) return;
        if (currentSpeedKmH <= 0) return;

        // Không làm gì nếu đang trong thời gian khóa (4.0s sau mỗi lần đổi Regen)
        if (now - lastChangeTime < LOCK_DURATION) return;
        
        // Khóa toàn bộ logic tự động nếu đang ở số R (Lùi)
        if (currentGear == 1) {
            return;
        }

        // --- NGUYÊN TẮC 3 (OPTION 3): HỖ TRỢ THẮNG ĐIỀU KIỆN (< 8 KM/H HOẶC TĂNG TỐC THỰC TẾ) ---
        if (optionSlowRegenEnabled) {
            float accel = calculateAcceleration();
            // Chỉ coi là đang tăng tốc nếu gia tốc > 0.05 VÀ tốc độ thực tế tăng > 0.2km/h (tránh bị delay sau khi vừa nhả ga)
            boolean isActivelyAccelerating = (accel > 0.05f) && (lastSpeedKmHForOption3 > 0 && currentSpeedKmH > lastSpeedKmHForOption3 + 0.2f);

            if (currentSpeedKmH < 8 || isActivelyAccelerating) {
                if (currentRegenMode == 2) {
                    executeRegenChange(1, "Nguyên tắc 3: Tốc độ < 8km/h hoặc đang tăng tốc (HIGH -> LOW)");
                }
            }
            lastSpeedKmHForOption3 = currentSpeedKmH;
        } else {
            lastSpeedKmHForOption3 = -1;
        }

        // --- PHÁT HIỆN TĂNG TỐC ➔ RESET CÁC BỘ ĐẾM VÀ TRẠNG THÁI OPTION ---
        float accel = calculateAcceleration();
        boolean isAccelerating = (accel > 0.05f) || (lastSpeedKmHForSmart > 0 && currentSpeedKmH > lastSpeedKmHForSmart + 0.2f);

        if (isAccelerating) {
            // Reset trạng thái & bộ đếm giảm tốc Option 2 (Smart)
            smartDecelStartTime = 0;
            lastDecelTime = 0;

            // Reset bộ đếm chờ Cao tốc Option 1 nếu tốc độ < 75km/h
            if (currentSpeedKmH < 75) {
                highwayHighStartTime = 0;
            }
        }

        // --- NGUYÊN TẮC 1 (OPTION 1): HỖ TRỢ CAO TỐC (>= 75 KM/H) ---
        if (optionHighwayEnabled) {
            if (currentSpeedKmH >= 75) {
                if (!isAboveHighwayThreshold) {
                    if (highwayHighStartTime == 0) highwayHighStartTime = now;
                    if (now - highwayHighStartTime >= 3000) {
                        if (currentRegenMode == 1) {
                            executeRegenChange(2, "Nguyên tắc 1: Cao tốc (>=75km/h giữ 3s)");
                        }
                        isAboveHighwayThreshold = true;
                        highwayHighStartTime = 0;
                    }
                }
            } else {
                if (isAboveHighwayThreshold) {
                    if (currentRegenMode == 2) {
                        executeRegenChange(1, "Nguyên tắc 1: Giảm dưới 75km/h (HIGH -> LOW)");
                    }
                    isAboveHighwayThreshold = false;
                }
                highwayHighStartTime = 0;
            }
        }

        // --- NGUYÊN TẮC 4 (OPTION 4): GIẢM TỐC THỰC TẾ > 2KM/H (LOW -> HIGH) ---
        if (optionFastDecelEnabled) {
            if (currentRegenMode == 1) {
                if (lastSpeedKmHForFastDecel > 0) {
                    float diff = lastSpeedKmHForFastDecel - currentSpeedKmH;
                    if (diff > 1.0f) {
                        decelStepCount++;
                    } else if (diff < -0.5f) {
                        decelStepCount = 0;
                    }

                    // Kích hoạt khi xe giảm tốc thực tế > 2km/h liên tiếp 2 mẫu (lọc nhiễu nhảy GPS)
                    if (diff > 2.0f && decelStepCount >= 2) {
                        executeRegenChange(2, "Nguyên tắc 4: Giảm tốc thực tế > 2km/h (LOW -> HIGH)");
                        decelStepCount = 0;
                    }
                }
            } else {
                decelStepCount = 0;
            }
            lastSpeedKmHForFastDecel = currentSpeedKmH;
        } else {
            lastSpeedKmHForFastDecel = -1;
            decelStepCount = 0;
        }

        // --- NGUYÊN TẮC 2 (OPTION 2: SMART): GIẢM TỐC LIÊN TỤC 3S (LOW -> HIGH) ---
        if (optionSmartEnabled) {
            if (currentRegenMode == 1) {
                if (lastSpeedKmHForSmart > 0) {
                    float diff = lastSpeedKmHForSmart - currentSpeedKmH;
                    
                    if (diff > 0.2f) { // Xe đang thực sự giảm tốc
                        if (smartDecelStartTime == 0) {
                            smartDecelStartTime = now;
                        }
                        lastDecelTime = now;
                    } else if (diff < -0.5f) { // Xe đang tăng tốc (nhấn ga)
                        smartDecelStartTime = 0;
                    } else { // Tốc độ giữ nguyên giữa các gói CANBus
                        if (now - lastDecelTime > 1000) { // Quá 1s không có thêm mẫu giảm tốc
                            smartDecelStartTime = 0;
                        }
                    }
                }

                if (smartDecelStartTime > 0 && (now - smartDecelStartTime >= 3000)) {
                    executeRegenChange(2, "Nguyên tắc 2: Giảm tốc liên tục 3s (LOW -> HIGH)");
                    smartDecelStartTime = 0;
                }
            } else {
                smartDecelStartTime = 0;
            }

            lastSpeedKmHForSmart = currentSpeedKmH;
        } else {
            // Reset trạng thái khi tắt Option 2
            lastSpeedKmHForSmart = -1;
            smartDecelStartTime = 0;
            lastDecelTime = 0;
        }
    }

    private void executeRegenChange(int mode, String reason) {
        if (currentRegenMode == mode) return;
        Log.d(TAG, "AUTO CHANGE: " + reason);
        lastChangeTime = System.currentTimeMillis();
        CanbusConnector.getInstance(context).sendCarCommand(34, mode);
    }
}
