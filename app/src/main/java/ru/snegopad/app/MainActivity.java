package ru.snegopad.app;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private TextView status;
    private boolean overlayAllowed() {
        if (Build.VERSION.SDK_INT < 23) return true;
        try { return Settings.canDrawOverlays(this); }
        catch (Throwable ignored) { return false; }
    }
    private void refresh() {
        if (status != null) {
            String gameInfo = Build.VERSION.SDK_INT >= 26
                    ? "Автоскрытие снега в играх: предоставьте доступ к использованию приложений"
                    : "На Android ниже 8.0 игры автоматически не определяются — выключайте снег кнопкой ниже.";
            status.setText("Показ поверх приложений: " + (overlayAllowed() ? "разрешён" : "нужно разрешить") + "\n" + gameInfo);
        }
    }
    private void addButton(LinearLayout layout, String caption, View.OnClickListener listener) {
        Button button = new Button(this);
        button.setText(caption);
        layout.addView(button, new LinearLayout.LayoutParams(-1, -2));
        button.setOnClickListener(listener);
    }
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER_HORIZONTAL);
        layout.setPadding(22, 30, 22, 22);
        layout.setBackgroundColor(Color.rgb(10, 28, 57));
        TextView title = new TextView(this);
        title.setText("❄ СНЕГОПАД"); title.setTextSize(30); title.setTextColor(Color.WHITE);
        layout.addView(title);
        status = new TextView(this);
        status.setTextColor(Color.LTGRAY); status.setTextSize(15); status.setPadding(0, 22, 0, 22);
        layout.addView(status);
        addButton(layout, "Разрешить показ поверх приложений", new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (Build.VERSION.SDK_INT >= 23) {
                    try { startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName()))); }
                    catch (Throwable e) { Toast.makeText(MainActivity.this, "Откройте настройки разрешений приложения", Toast.LENGTH_LONG).show(); }
                } else refresh();
            }
        });
        addButton(layout, "Настройки доступа для автоскрытия в играх", new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (Build.VERSION.SDK_INT >= 21) {
                    try { startActivity(new Intent("android.settings.USAGE_ACCESS_SETTINGS")); }
                    catch (Throwable e) { Toast.makeText(MainActivity.this, "Эта настройка недоступна на этой версии Android", Toast.LENGTH_LONG).show(); }
                } else Toast.makeText(MainActivity.this, "Автоопределение игр недоступно на этой версии Android", Toast.LENGTH_LONG).show();
            }
        });
        addButton(layout, "Включить снег", new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (!overlayAllowed()) {
                    Toast.makeText(MainActivity.this, "Сначала разрешите показ поверх приложений", Toast.LENGTH_LONG).show();
                    if (Build.VERSION.SDK_INT >= 23) {
                        try { startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName()))); } catch (Throwable ignored) { }
                    }
                    return;
                }
                startService(new Intent(MainActivity.this, SnowService.class));
                Toast.makeText(MainActivity.this, "Снег включён ❄", Toast.LENGTH_SHORT).show();
            }
        });
        addButton(layout, "Выключить снег", new View.OnClickListener() {
            @Override public void onClick(View v) { stopService(new Intent(MainActivity.this, SnowService.class)); }
        });
        setContentView(layout); refresh();
    }
    @Override protected void onResume() { super.onResume(); refresh(); }
}