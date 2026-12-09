package com.example.linedogpet;

import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Path;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Toast;

public class PetService extends Service {

    private WindowManager wm;
    private DogView dog;
    private WindowManager.LayoutParams params;

    @Override
    public void onCreate() {
        super.onCreate();

        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        dog = new DogView(this);

        params = new WindowManager.LayoutParams(
            180, 190,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        );

        params.gravity = Gravity.TOP | Gravity.START;
        params.x = 40;
        params.y = 200;

        wm.addView(dog, params);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int id) {
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        if (dog != null) {
            wm.removeView(dog);
            dog = null;
        }
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    class DogView extends View {

        Paint p = new Paint(3);
        float downX, downY, startX, startY;
        long lastClick = 0;

        DogView(Context c) {
            super(c);
        }

        @Override
        protected void onDraw(Canvas c) {
            super.onDraw(c);

            c.save();
            c.scale(1.1f, 1.1f);

            p.setColor(Color.WHITE);
            p.setStyle(Paint.Style.FILL);
            c.drawOval(30, 35, 130, 130, p);

            p.setColor(Color.rgb(65, 61, 58));
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(4);

            c.drawOval(30, 35, 130, 130, p);

            Path ears = new Path();
            ears.moveTo(48, 48);
            ears.quadTo(15, 5, 30, 10);
            ears.quadTo(55, 15, 60, 45);
            ears.moveTo(100, 45);
            ears.quadTo(120, 5, 140, 20);
            ears.quadTo(135, 45, 112, 55);

            c.drawPath(ears, p);

            p.setStyle(Paint.Style.FILL);
            c.drawCircle(60, 75, 3, p);
            c.drawCircle(100, 75, 3, p);

            p.setColor(Color.rgb(245, 160, 170));
            c.drawCircle(48, 90, 7, p);
            c.drawCircle(112, 90, 7, p);

            p.setColor(Color.WHITE);
            c.drawOval(48, 115, 112, 155, p);

            p.setColor(Color.rgb(65, 61, 58));
            p.setStyle(Paint.Style.STROKE);
            c.drawOval(48, 115, 112, 155, p);

            c.restore();

            postInvalidateDelayed(300);
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            switch (e.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    downX = e.getRawX();
                    downY = e.getRawY();
                    startX = params.x;
                    startY = params.y;
                    return true;

                case MotionEvent.ACTION_MOVE:
                    params.x = (int)(startX + e.getRawX() - downX);
                    params.y = (int)(startY + e.getRawY() - downY);
                    wm.updateViewLayout(this, params);
                    return true;

                case MotionEvent.ACTION_UP:
                    long now = System.currentTimeMillis();
                    if (now - lastClick < 400) {
                        stopSelf();
                    } else {
                        Toast.makeText(
                            PetService.this,
                            "汪！你好呀～",
                            Toast.LENGTH_SHORT
                        ).show();
                    }
                    lastClick = now;
                    return true;
            }
            return true;
        }
    }
}
