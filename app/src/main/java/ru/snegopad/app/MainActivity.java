package ru.snegopad.app;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER_HORIZONTAL);
        layout.setBackgroundColor(Color.rgb(10, 28, 57));
        layout.setPadding(16, 24, 16, 12);

        TextView title = new TextView(this);
        title.setText("❄ СНЕГОПАД");
        title.setTextSize(28);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);
        layout.addView(title, new LinearLayout.LayoutParams(-1, -2));

        TextView hint = new TextView(this);
        hint.setText("Снег идёт внутри приложения");
        hint.setTextSize(14);
        hint.setTextColor(Color.LTGRAY);
        hint.setGravity(Gravity.CENTER);
        hint.setPadding(0, 8, 0, 16);
        layout.addView(hint, new LinearLayout.LayoutParams(-1, -2));

        SnowView snow = new SnowView(this);
        layout.addView(snow, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(layout);
    }
}
