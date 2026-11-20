package com.vf5regenlauncher;

import android.app.AlertDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.media.AudioManager;
import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MediaWidgetController {
    private static final String TAG = "MediaWidgetController";
    
    private static final String PREF_MUSIC_PKG = "music_package_name";

    // Các Action gửi lệnh điều khiển nhạc ngược lại hệ thống ô tô ROM FYT
    public static final String NEXTMUSIC = "com.syu.music.next";
    public static final String PREVMUSIC = "com.syu.music.prev";
    public static final String PLAYPAUSEMUSIC = "com.syu.music.playpause";
    
    // Bluetooth AV Commands
    public static final String BT_NEXT = "com.syu.bt.byav.widgetNext";
    public static final String BT_PREV = "com.syu.bt.byav.widgetPrev";
    public static final String BT_PLAYPAUSE = "com.syu.bt.byav.widgetPlayPause";

    private final AndrewLauncherActivity activity;
    private TextView tvTitle;
    private TextView tvArtist;
    private ImageButton btnPrev;
    private ImageButton btnToggle;
    private ImageButton btnNext;
    private ImageView ivAlbum;

    private boolean isRegistered = false;
    private boolean isPlaying = false;

    public MediaWidgetController(AndrewLauncherActivity activity) {
        this.activity = activity;
        initViews();
        updateUIState();
    }

    private String getSelectedMusicPackage() {
        return activity.getSharedPreferences("launcher_prefs", Context.MODE_PRIVATE)
                .getString(PREF_MUSIC_PKG, null);
    }

    private void initViews() {
        tvTitle = activity.findViewById(R.id.tv_music_title);
        tvArtist = activity.findViewById(R.id.tv_music_artist);
        btnPrev = activity.findViewById(R.id.btn_music_prev);
        btnToggle = activity.findViewById(R.id.btn_music_toggle);
        btnNext = activity.findViewById(R.id.btn_music_next);
        ivAlbum = activity.findViewById(R.id.iv_music_album);
        
        View container = activity.findViewById(R.id.container_music_widget);
        if (container != null) {
            container.setOnClickListener(v -> {
                String pkg = getSelectedMusicPackage();
                if (pkg == null || pkg.isEmpty()) {
                    showAppPickerForMusic();
                } else {
                    openMusicApp();
                }
            });
            container.setOnLongClickListener(v -> {
                showAppPickerForMusic();
                return true;
            });
        }

        if (btnPrev != null) {
            btnPrev.setOnClickListener(v -> sendMediaCommandForSelectedApp(KeyEvent.KEYCODE_MEDIA_PREVIOUS, PREVMUSIC));
        }
        if (btnNext != null) {
            btnNext.setOnClickListener(v -> sendMediaCommandForSelectedApp(KeyEvent.KEYCODE_MEDIA_NEXT, NEXTMUSIC));
        }
        if (btnToggle != null) {
            btnToggle.setOnClickListener(v -> sendMediaCommandForSelectedApp(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE, PLAYPAUSEMUSIC));
        }
    }

    public void updateUIState() {
        String pkg = getSelectedMusicPackage();
        if (pkg == null || pkg.isEmpty()) {
            if (tvTitle != null) tvTitle.setText("Chưa chọn ứng dụng nhạc");
            if (tvArtist != null) tvArtist.setText("Nhấn giữ widget để chọn app");
            if (btnToggle != null) btnToggle.setImageResource(android.R.drawable.ic_media_play);
            if (btnPrev != null) btnPrev.setAlpha(0.4f);
            if (btnToggle != null) btnToggle.setAlpha(0.4f);
            if (btnNext != null) btnNext.setAlpha(0.4f);
        } else {
            if (btnPrev != null) btnPrev.setAlpha(1.0f);
            if (btnToggle != null) btnToggle.setAlpha(1.0f);
            if (btnNext != null) btnNext.setAlpha(1.0f);
            
            PackageManager pm = activity.getPackageManager();
            try {
                CharSequence appLabel = pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0));
                if (tvArtist != null && (tvArtist.getText() == null || tvArtist.getText().toString().equals("Nhấn giữ widget để chọn app"))) {
                    tvArtist.setText("Ứng dụng: " + appLabel);
                }
            } catch (Throwable ignored) {}
        }
    }

    private void openMusicApp() {
        String pkg = getSelectedMusicPackage();
        if (pkg == null || pkg.isEmpty()) {
            showAppPickerForMusic();
            return;
        }

        try {
            Intent intent = activity.getPackageManager().getLaunchIntentForPackage(pkg);
            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                activity.startActivity(intent);
            } else {
                Intent fallbackIntent = new Intent(Intent.ACTION_MAIN);
                fallbackIntent.setPackage(pkg);
                fallbackIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                activity.startActivity(fallbackIntent);
            }
        } catch (Throwable e) {
            Log.e(TAG, "Cannot launch music app: " + pkg, e);
            Toast.makeText(activity, "Không thể mở ứng dụng nhạc. Vui lòng chọn lại!", Toast.LENGTH_SHORT).show();
            showAppPickerForMusic();
        }
    }

    private void showAppPickerForMusic() {
        final PackageManager pm = activity.getPackageManager();
        Intent mainIntent = new Intent(Intent.ACTION_MAIN, null);
        mainIntent.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> pkgAppsList = pm.queryIntentActivities(mainIntent, 0);

        Collections.sort(pkgAppsList, (o1, o2) ->
                o1.loadLabel(pm).toString().compareToIgnoreCase(o2.loadLabel(pm).toString()));

        final List<String> appNames = new ArrayList<>();
        final List<String> packageNames = new ArrayList<>();

        String currentPkg = getSelectedMusicPackage();
        if (currentPkg != null && !currentPkg.isEmpty()) {
            appNames.add("❌ [Xóa chọn ứng dụng nhạc]");
            packageNames.add("");
        }

        for (ResolveInfo ri : pkgAppsList) {
            appNames.add(ri.loadLabel(pm).toString());
            packageNames.add(ri.activityInfo.packageName);
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setTitle("Chọn ứng dụng Trình phát nhạc");
        builder.setItems(appNames.toArray(new CharSequence[0]), (dialog, which) -> {
            String selectedPkg = packageNames.get(which);
            if (selectedPkg.isEmpty()) {
                activity.getSharedPreferences("launcher_prefs", Context.MODE_PRIVATE)
                        .edit()
                        .remove(PREF_MUSIC_PKG)
                        .apply();
                Toast.makeText(activity, "Đã xóa chọn ứng dụng nhạc", Toast.LENGTH_SHORT).show();
            } else {
                activity.getSharedPreferences("launcher_prefs", Context.MODE_PRIVATE)
                        .edit()
                        .putString(PREF_MUSIC_PKG, selectedPkg)
                        .apply();
                Toast.makeText(activity, "Đã chọn ứng dụng Nhạc: " + appNames.get(which), Toast.LENGTH_SHORT).show();
                openMusicApp();
            }
            updateUIState();
        });
        builder.show();
    }

    private void sendMediaCommandForSelectedApp(int keyCode, String syuAction) {
        String pkg = getSelectedMusicPackage();
        if (pkg == null || pkg.isEmpty()) {
            Toast.makeText(activity, "Vui lòng nhấn giữ widget để chọn ứng dụng nhạc", Toast.LENGTH_SHORT).show();
            showAppPickerForMusic();
            return;
        }

        try {
            long now = System.currentTimeMillis();
            // 1. Gửi Lệnh Media KeyEvent cho hệ thống/app đang phát
            AudioManager am = (AudioManager) activity.getSystemService(Context.AUDIO_SERVICE);
            if (am != null) {
                am.dispatchMediaKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_DOWN, keyCode, 0));
                am.dispatchMediaKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_UP, keyCode, 0));
            }

            // 2. Gửi Broadcast Media Button hướng trực tiếp tới Package đã chọn
            Intent mediaIntent = new Intent(Intent.ACTION_MEDIA_BUTTON);
            mediaIntent.setPackage(pkg);
            mediaIntent.putExtra(Intent.EXTRA_KEY_EVENT, new KeyEvent(now, now, KeyEvent.ACTION_DOWN, keyCode, 0));
            mediaIntent.addFlags(Intent.FLAG_INCLUDE_STOPPED_PACKAGES);
            activity.sendBroadcast(mediaIntent);

            // 3. Nếu package đã chọn thuộc hệ thống SYU/FYT Native -> Gửi thêm Broadcast SYU chuyên dụng
            if (pkg.contains("syu") || pkg.contains("fyt") || pkg.contains("bt")) {
                sendSyuMediaCommand(syuAction);
            }

            Log.d(TAG, "Sent media command (keyCode=" + keyCode + ") for app: " + pkg);
        } catch (Throwable e) {
            Log.e(TAG, "Failed to send media command for app: " + pkg, e);
        }
    }

    private void sendSyuMediaCommand(String action) {
        try {
            Intent intent = new Intent(action);
            intent.setPackage("com.syu.music");
            intent.addFlags(Intent.FLAG_INCLUDE_STOPPED_PACKAGES);
            try { activity.startService(intent); } catch (Throwable ignored) {}
            activity.sendBroadcast(intent);

            String btAction = null;
            if (action.equals(NEXTMUSIC)) btAction = BT_NEXT;
            else if (action.equals(PREVMUSIC)) btAction = BT_PREV;
            else if (action.equals(PLAYPAUSEMUSIC)) btAction = BT_PLAYPAUSE;

            if (btAction != null) {
                Intent btIntent = new Intent(btAction);
                btIntent.setPackage("com.syu.bt");
                btIntent.addFlags(Intent.FLAG_INCLUDE_STOPPED_PACKAGES);
                try { activity.startService(btIntent); } catch (Throwable ignored) {}
                activity.sendBroadcast(btIntent);
            }

            Intent generic = new Intent(action);
            generic.addFlags(Intent.FLAG_INCLUDE_STOPPED_PACKAGES);
            activity.sendBroadcast(generic);
        } catch (Throwable e) {
            Log.e(TAG, "Failed to send SYU media command", e);
        }
    }

    private final BroadcastReceiver mediaReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent == null) return;
            String pkg = getSelectedMusicPackage();
            if (pkg == null || pkg.isEmpty()) {
                updateUIState();
                return;
            }

            String action = intent.getAction();
            Log.d(TAG, "Received media intent action: " + action);

            if ("com.fyt.launcher.music".equals(action) || "action.fyt.music".equals(action) || 
                "com.syu.music.notifier".equals(action) || "com.vf5launcher.MUSIC_UPDATE_INTERNAL".equals(action)) {
                
                Bundle bundle = intent.getExtras();
                if (bundle != null) {
                    String title = bundle.getString("btav");
                    if (title == null || title.isEmpty()) title = bundle.getString("title");
                    if (title == null || title.isEmpty()) title = bundle.getString("music_name");
                    
                    String artist = bundle.getString("btav_art");
                    if (artist == null || artist.isEmpty()) artist = bundle.getString("play_artist");
                    if (artist == null || artist.isEmpty()) artist = bundle.getString("author_name");
                    
                    boolean state = bundle.getBoolean("play_state", false);
                    if (bundle.containsKey("state")) {
                        state = bundle.getBoolean("state", false);
                    }

                    isPlaying = state;
                    
                    if (tvTitle != null && title != null && !title.isEmpty()) {
                        tvTitle.setText(title);
                    }
                    if (tvArtist != null && artist != null && !artist.isEmpty()) {
                        tvArtist.setText(artist);
                    }
                    if (btnToggle != null) {
                        btnToggle.setImageResource(isPlaying ? android.R.drawable.ic_media_pause : android.R.drawable.ic_media_play);
                    }
                    Log.d(TAG, "Updated music info -> Title: " + title + ", Artist: " + artist + ", Playing: " + state);
                }
            }
        }
    };

    public void register() {
        updateUIState();
        if (!isRegistered) {
            IntentFilter filter = new IntentFilter();
            filter.addAction("com.fyt.launcher.music");
            filter.addAction("action.fyt.music");
            filter.addAction("com.syu.music.notifier");
            filter.addAction("com.vf5launcher.MUSIC_UPDATE_INTERNAL");
            try {
                activity.registerReceiver(mediaReceiver, filter);
                isRegistered = true;
                Log.d(TAG, "Registered mediaReceiver successfully");
            } catch (Throwable e) {
                Log.e(TAG, "Failed to register mediaReceiver", e);
            }
        }
    }

    public void unregister() {
        if (isRegistered) {
            try {
                activity.unregisterReceiver(mediaReceiver);
                isRegistered = false;
                Log.d(TAG, "Unregistered mediaReceiver successfully");
            } catch (Throwable e) {
                Log.e(TAG, "Failed to unregister mediaReceiver", e);
            }
        }
    }
}
