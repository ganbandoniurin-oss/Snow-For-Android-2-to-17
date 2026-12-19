package ru.snegopad.app;

import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.view.View;
import android.view.WindowManager;
import java.lang.reflect.Method;

public class SnowService extends Service {
    private WindowManager windowManager;
    private SnowView snowView;
    private final Handler handler = new Handler();
    private final Runnable gameChecker = new Runnable() {
        @Override public void run() {
            if (snowView != null) snowView.setVisibility(isForegroundGame() ? View.GONE : View.VISIBLE);
            handler.postDelayed(this, 1200);
        }
    };
    // Reflection keeps Android 2.x–4.x devices from loading unavailable UsageStats classes.
    private boolean isForegroundGame() {
        if (Build.VERSION.SDK_INT < 26) return false;
        try {
            Object manager = getSystemService("usagestats");
            if (manager == null) return false;
            long now = System.currentTimeMillis();
            Method query = manager.getClass().getMethod("queryEvents", long.class, long.class);
            Object events = query.invoke(manager, now - 10000L, now);
            Class<?> eventClass = Class.forName("android.app.usage.UsageEvents$Event");
            Object event = eventClass.newInstance();
            Method hasNext = events.getClass().getMethod("hasNextEvent");
            Method next = events.getClass().getMethod("getNextEvent", eventClass);
            Method getType = eventClass.getMethod("getEventType");
            Method getPackage = eventClass.getMethod("getPackageName");
            String foregroundPackage = null;
            while (((Boolean) hasNext.invoke(events)).booleanValue()) {
                next.invoke(events, event);
                int type = ((Integer) getType.invoke(event)).intValue();
                if (type == 1) foregroundPackage = (String) getPackage.invoke(event);
                else if (type == 2) foregroundPackage = null;
            }
            if (foregroundPackage == null) return false;
            android.content.pm.ApplicationInfo info = getPackageManager().getApplicationInfo(foregroundPackage, 0);
            return info.category == 0;
        } catch (Throwable ignored) { return false; }
    }
    @Override public void onCreate() {
        super.onCreate();
        windowManager = (WindowManager) getSystemService(Context.WINDOW_SERVICE);
        snowView = new SnowView(this);
        int windowType = Build.VERSION.SDK_INT >= 26 ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY : WindowManager.LayoutParams.TYPE_PHONE;
        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT,
                windowType, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT);
        try { windowManager.addView(snowView, params); handler.post(gameChecker); }
        catch (Throwable error) { stopSelf(); }
    }
    @Override public int onStartCommand(Intent intent, int flags, int startId) { return START_STICKY; }
    @Override public void onDestroy() {
        handler.removeCallbacks(gameChecker);
        if (snowView != null && windowManager != null) { try { windowManager.removeView(snowView); } catch (Throwable ignored) { } }
        super.onDestroy();
    }
    @Override public IBinder onBind(Intent intent) { return null; }
}