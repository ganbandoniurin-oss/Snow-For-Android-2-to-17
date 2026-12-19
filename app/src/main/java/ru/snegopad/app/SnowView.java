package ru.snegopad.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Build;
import android.view.View;
import java.util.ArrayList;
import java.util.Random;

public class SnowView extends View {
    private static class Flake { float x, y, radius, speed, drift, phase; }
    private final ArrayList<Flake> flakes = new ArrayList<Flake>();
    private final Paint paint = new Paint(3);
    private final Random random = new Random();
    private final Runnable frame = new Runnable() { @Override public void run() { invalidate(); postDelayed(this, 25); } };
    public SnowView(Context context) {
        super(context);
        if (Build.VERSION.SDK_INT >= 11) setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        paint.setColor(Color.WHITE); paint.setAlpha(220);
        for (int i = 0; i < 115; i++) {
            Flake f = new Flake(); f.x = random.nextFloat() * 1000; f.y = random.nextFloat() * 1800;
            f.radius = 1.5f + random.nextFloat() * 3.5f; f.speed = 1.2f + random.nextFloat() * 3.2f;
            f.drift = (random.nextFloat() - .5f) * 1.5f; f.phase = random.nextFloat() * 6.28f; flakes.add(f);
        }
        post(frame);
    }
    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas); float width = getWidth(), height = getHeight();
        for (Flake f : flakes) {
            f.x += f.drift + (float) Math.sin(f.phase) * .25f; f.y += f.speed; f.phase += .025f;
            if (f.y > height + 8) { f.y = -8; f.x = random.nextFloat() * width; }
            if (f.x < 0) f.x = width; if (f.x > width) f.x = 0;
            canvas.drawCircle(f.x, f.y, f.radius, paint);
        }
    }
    @Override protected void onDetachedFromWindow() { removeCallbacks(frame); super.onDetachedFromWindow(); }
}