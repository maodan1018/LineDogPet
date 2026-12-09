package com.example.linedogpet;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.view.Gravity;
import android.graphics.Color;

public class MainActivity extends Activity {
    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(1);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(30, 30, 30, 30);

        TextView title = new TextView(this);
        title.setText("线条小狗桌面宠物");
        title.setTextSize(25);
        title.setTextColor(Color.BLACK);
        layout.addView(title);

        Button start = new Button(this);
        start.setText("开启桌面宠物");
        start.setOnClickListener(v -> {
            if (!Settings.canDrawOverlays(this)) {
                Intent i = new Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName())
                );
                startActivity(i);
            } else {
                startService(new Intent(this, PetService.class));
            }
        });
        layout.addView(start);

        Button stop = new Button(this);
        stop.setText("关闭桌面宠物");
        stop.setOnClickListener(v ->
            stopService(new Intent(this, PetService.class))
        );
        layout.addView(stop);

        setContentView(layout);
    }
}
