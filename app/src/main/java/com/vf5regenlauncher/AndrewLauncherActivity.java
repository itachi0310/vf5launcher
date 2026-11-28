package com.vf5regenlauncher;

import android.Manifest;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

//import com.syu.util.AppUtil;
//import com.syu.util.FytPackage;
import com.vf5regenlauncher.util.AppUtil;
import com.vf5regenlauncher.util.FytPackage;
import com.vf5regenlauncher.util.WindowUtil;

public class AndrewLauncherActivity extends AppCompatActivity {
    private static AndrewLauncherActivity instance;
    private DashboardController dashboardController;
    private BottomNavController bottomNavController;
    private TopBarController topBarController;
    private DrivingAssistant drivingAssistant;
    private CanbusConnector canbusConnector;
    private AppEmbedManager appEmbedManager;
    private MediaWidgetController mediaWidgetController;
    private WeatherWidgetController weatherWidgetController;

    public Handler handler = new Handler(Looper.getMainLooper());

    public static AndrewLauncherActivity getInstance() {
        return instance;
    }

    public static boolean isMainScreen = true;
    private QuickBarController quickBarController;

    public QuickBarController getQuickBarController() {
        return quickBarController;
    }

    public AppEmbedManager getAppEmbedManager() {
        return appEmbedManager;
    }

    private State mState = State.WORKSPACE;

    private State mOnResumeState = State.NONE;

    private View pipViews;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        instance = this;
        setContentView(R.layout.activity_andrew_launcher);

        checkOverlayPermission();
        checkWriteSettingsPermission();
        requestAppPermissions();

        canbusConnector = CanbusConnector.getInstance(this);
        
        dashboardController = new DashboardController(this);
        bottomNavController = new BottomNavController(this);
        topBarController = new TopBarController(this);
        drivingAssistant = new DrivingAssistant(this);
        appEmbedManager = new AppEmbedManager(this);
        mediaWidgetController = new MediaWidgetController(this);
        weatherWidgetController = new WeatherWidgetController(this);
        quickBarController = new QuickBarController(this);

        com.vf5regenlauncher.util.CardThemeUtil.applyThemeToLauncher(this);

        canbusConnector.addListener(dashboardController);
        canbusConnector.addListener(bottomNavController);
        canbusConnector.addListener(topBarController);
        canbusConnector.addListener(drivingAssistant);
        
        // Thêm listener cho chính Activity để bắt các phím vô lăng đặc biệt
        canbusConnector.addListener(canbusKeyHandler);
        
        canbusConnector.connect();

        WindowUtil.initDefaultApp();
        
        try {
            registerReceiver(pipDieReceiver, new IntentFilter("com.lsec.pipdie"));
        } catch (Throwable e) {
            Log.e("Launcher", "Failed to register pipDieReceiver", e);
        }
        
        // Buộc ép mở Map ngay khi khởi tạo xong (tránh việc Map không mở ở lần đầu)
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (appEmbedManager != null) {
                    appEmbedManager.updatePipRect();
                }
                WindowUtil.visible = false; // Reset state để openPip không bị filter
                WindowUtil.startMapPip(null, true);
            }
        }, 1500);
        
        // Kiểm tra nếu Activity được mở bởi phím Mode (Intent Radio)
//        handleSpecialIntents(getIntent());
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        handleSpecialIntents(intent);
    }

    private void handleSpecialIntents(Intent intent) {
        if (intent == null) return;
        
        String action = intent.getAction();
        if ("com.syu.radio".equals(action) || "com.syu.bt".equals(action)) {
            Log.d("SCAN_DATA", "Intercepted Mode Key -> Toggle Regen Mode");
            isMainScreen = true;
            if (dashboardController != null) {
                dashboardController.toggleRegenMode();
            }
            if (appEmbedManager != null) {
                appEmbedManager.updatePipRect();
            }
            WindowUtil.startMapPip(null, true);
        }
    }

    private final CanbusConnector.CanbusDataListener canbusKeyHandler = new CanbusConnector.CanbusDataListener() {
        @Override
        public void onDataReceived(int moduleId, int code, int value) {
            Log.d("VINFAST_RAW_CAN", "Module: " + moduleId + " | updateCode: <" + code + "> | Data: [" + value + "]");
            if (moduleId == 0) {
                // Thử nghiệm phím cuộc gọi qua code 7 hoặc 12 (nếu chúng là phím)
                // Hoặc bất kỳ mã nào nhảy khi bạn nhấn phím Cuộc gọi
                if ((code == 7 || code == 12) && value == 1) {
                    Log.d("SCAN_DATA", "Call Key Intercepted via Canbus Code: " + code);
//                    if (dashboardController != null) {
//                        dashboardController.toggleRegenMode();
//                    }
                }
            }
        }
    };

    private void requestAppPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            String[] permissions = {
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            };
            
            boolean allGranted = true;
            for (String p : permissions) {
                if (checkSelfPermission(p) != PackageManager.PERMISSION_GRANTED) {
                    allGranted = false;
                    break;
                }
            }
            
            if (!allGranted) {
                requestPermissions(permissions, 1);
            }
        }
    }

    private void checkOverlayPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (!Settings.canDrawOverlays(this)) {
                Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + getPackageName()));
                startActivity(intent);
            }
        }
    }

    private void checkWriteSettingsPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (!Settings.System.canWrite(this)) {
                Intent intent = new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS,
                        Uri.parse("package:" + getPackageName()));
                startActivity(intent);
            }
        }
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        if (event.getAction() == KeyEvent.ACTION_DOWN) {
            int keyCode = event.getKeyCode();
            Log.d("SCAN_DATA", "Key Pressed: " + keyCode);

            // 1. Xử lý phím Mode (Vô lăng) - Mã 176 hoặc 209
            if (keyCode == 176 || keyCode == 209) {
                isMainScreen = true;
                if (dashboardController != null) {
                    dashboardController.toggleRegenMode();
                }
                if (appEmbedManager != null) {
                    appEmbedManager.updatePipRect();
                }
                WindowUtil.startMapPip(null, true);
                return true;
            }

            // 2. Xử lý phím Menu hoặc Đa nhiệm (Menu=82, AppSwitch=187)
            if (keyCode == 82 || keyCode == 187 || keyCode == 221 || keyCode == 222) {
                openSystemAppList();
                return true;
            }

            // 3. Xử lý phím Back (Mã 4) - Chuyển lệnh Back tới cửa sổ PiP Map / Hệ thống
            if (keyCode == KeyEvent.KEYCODE_BACK) {
                sendBackKeyToPip();
                return true;
            }
        }
        return super.dispatchKeyEvent(event);
    }

    public void sendBackKeyToPip() {
        com.vf5regenlauncher.util.thread.ThreadManager.getLongPool().execute(new Runnable() {
            @Override
            public void run() {
                try {
                    Runtime.getRuntime().exec("input keyevent 4");
                } catch (Exception e) {
                    Log.e("Launcher", "Failed to send BACK key to PiP", e);
                }
            }
        });
    }

    public void openSystemAppList() {
        isMainScreen = false;
        if (appEmbedManager != null) {
            appEmbedManager.hidePip();
        }
        WindowUtil.removePip(null);
        Log.d("Launcher", "Opening System App List...");
        try {
            // Thử mở trực tiếp Activity Launcher của SYU (Cách này rất hiệu quả nếu Broadcast bị chặn)
            Intent syuLauncher = new Intent();
            syuLauncher.setComponent(new ComponentName("com.syu.canbus", "com.syu.canbus.LauncherActivity"));
            syuLauncher.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            try {
                startActivity(syuLauncher);
                return;
            } catch (Exception ignored) {}

            // Thử lệnh Broadcast mở giao diện chính của Canbus
            sendBroadcast(new Intent("com.syu.allapps"));
            sendBroadcast(new Intent("action.com.syu.canbus.LAUNCHER"));

            // Intent chuẩn Android
            Intent intent = new Intent(Intent.ACTION_ALL_APPS);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            if (intent.resolveActivity(getPackageManager()) != null) {
                startActivity(intent);
                return;
            }

            // Fallback
            startActivity(new Intent(this, AppListActivity.class));
        } catch (Exception e) {
            Log.e("Launcher", "Could not open app list", e);
        }
    }

    public boolean isAllAppsVisible() {
        return this.mState == State.APPS_CUSTOMIZE || this.mOnResumeState == State.APPS_CUSTOMIZE;
    }

    private final BroadcastReceiver pipDieReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent != null && "com.lsec.pipdie".equals(intent.getAction())) {
                Log.d("Launcher", "Received com.lsec.pipdie broadcast - restoring Map PiP");
                WindowUtil.visible = false;
                WindowUtil.isMapStarted = false;
                if (!isAllAppsVisible()) {
                    if (appEmbedManager != null) {
                        appEmbedManager.updatePipRect();
                    }
                    WindowUtil.startMapPip();
                }
            }
        }
    };

    @Override
    protected void onStart() {
        super.onStart();
        Log.d("Launcher", "onStart-----> reset/hide PiP");
        isMainScreen = true;
        WindowUtil.visible = false;
        WindowUtil.removePip(null);
    }

    @Override
    protected void onResume() {
        super.onResume();
        isMainScreen = !isAllAppsVisible();
        com.vf5regenlauncher.util.CardThemeUtil.applyThemeToLauncher(this);
        if (mediaWidgetController != null) {
            mediaWidgetController.register();
        }
        if (weatherWidgetController != null) {
            weatherWidgetController.register();
        }
        if (isMainScreen) {
            if (appEmbedManager != null) {
                appEmbedManager.updatePipRect();
            }
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    Log.d("Launcher", "onResume-----> startMapPip after 500ms");
                    if (isMainScreen) {
                        WindowUtil.startMapPip(null, true);
                    }
                }
            }, 500);
        } else {
            WindowUtil.removePip(pipViews);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        isMainScreen = false;
        if (mediaWidgetController != null) {
            mediaWidgetController.unregister();
        }
        if (weatherWidgetController != null) {
            weatherWidgetController.unregister();
        }

        if (AppUtil.topApp(this, FytPackage.fourcamera2Action) 
                || AppUtil.topApp(this, FytPackage.camera360) 
                || AppUtil.topApp(this, getPackageName())) {
            Log.d("Launcher", "Launcher paused - PiP preserved");
            return;
        }
        if (appEmbedManager != null) {
            appEmbedManager.hidePip();
        }
        WindowUtil.removePip(null);

        Log.d("Launcher", "Launcher paused - PiP preserved");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        try {
            unregisterReceiver(pipDieReceiver);
        } catch (Throwable e) {
            Log.e("Launcher", "Failed to unregister pipDieReceiver", e);
        }
        if (canbusConnector != null) {
            canbusConnector.removeListener(dashboardController);
            canbusConnector.removeListener(bottomNavController);
            canbusConnector.removeListener(topBarController);
            canbusConnector.removeListener(drivingAssistant);
        }
        if (instance == this) {
            instance = null;
        }
    }

    @Override
    public void onBackPressed() {
        sendBackKeyToPip();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 1) {
            boolean granted = false;
            for (int result : grantResults) {
                if (result == PackageManager.PERMISSION_GRANTED) {
                    granted = true;
                    break;
                }
            }
            if (granted && weatherWidgetController != null) {
                weatherWidgetController.register();
            }
        }
    }

    private enum State {
        NONE,
        WORKSPACE,
        APPS_CUSTOMIZE,
        APPS_CUSTOMIZE_SPRING_LOADED;

        /* JADX INFO: renamed from: values, reason: to resolve conflict with enum method */
        public static State[] valuesCustom() {
            State[] stateArrValuesCustom = values();
            int length = stateArrValuesCustom.length;
            State[] stateArr = new State[length];
            System.arraycopy(stateArrValuesCustom, 0, stateArr, 0, length);
            return stateArr;
        }
    }
}
